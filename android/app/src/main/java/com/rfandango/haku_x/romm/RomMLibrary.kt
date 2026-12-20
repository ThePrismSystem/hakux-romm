package com.rfandango.haku_x.romm

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.fragment.app.FragmentActivity
import com.rfandango.haku_x.data.DiscInfo
import com.rfandango.haku_x.data.DiscInfoCache
import com.rfandango.haku_x.data.Game
import com.rfandango.haku_x.data.XboxDisc
import io.github.theprismsystem.romm.RomMCovers
import io.github.theprismsystem.romm.RomMFile
import io.github.theprismsystem.romm.RomMFileAddress
import io.github.theprismsystem.romm.RomMGameNames
import io.github.theprismsystem.romm.RomMManager
import io.github.theprismsystem.romm.RomMPaths
import io.github.theprismsystem.romm.sync.RomMSaveSync
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

/**
 * hakuX's side of the RomM library, in the app's main process. The games in RomM have addresses of
 * the kit's RomMFilesProvider, so the core's process opens them like the ones in a games folder.
 * Their discs aren't read for the library (that takes a connection): a game's is when it starts.
 */
object RomMLibrary {
  /** The library's icons are 48 dp. */
  private const val COVER_WIDTH = 160

  private val _changes = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

  /** Emits when the library should be listed again. */
  val changes: SharedFlow<Unit> = _changes

  private lateinit var discs: DiscInfoCache
  private val onDevice = ConcurrentHashMap<String, Pair<DiscId, String>>() // by address

  fun initialize(context: Context) {
    System.loadLibrary("romm-kit")
    discs = DiscInfoCache(context)
    RomMSaveSync.install(HakuXSaveAdapter)
    RomMManager.initialize(context, HakuXRomMHost(context))
    RomMManager.scope.launch {
      RomMManager.status.map { isSignedIn }.distinctUntilChanged().drop(1).collect { onLibraryChanged() }
    }
  }

  val isSignedIn: Boolean get() = RomMManager.isInitialized && RomMManager.prefs.hasCredentials

  fun isInRomM(uri: Uri) = RomMFileAddress.of(uri) != null

  internal fun onLibraryChanged() {
    _changes.tryEmit(Unit)
  }

  /** Gets the list from RomM again; changes emits when it's there. */
  fun refresh() {
    if (!isSignedIn) return
    RomMManager.scope.launch { if (RomMManager.ensureConnected()) RomMManager.refreshLibrary() }
  }

  /** What the kit knows a game by: its romm:// path, or for one on the device its address. */
  fun pathOf(uri: Uri): String = when (val address = RomMFileAddress.of(uri)) {
    is RomMFileAddress.Game -> RomMPaths.build(address.fileId, uri.lastPathSegment.orEmpty().substringAfterLast('/'))
    else -> uri.toString()
  }

  /** The address that opens a game, for a romm:// one that another app sent. */
  fun openable(context: Context, uri: Uri): Uri = RomMFileAddress.uriOf(context, uri.toString()) ?: uri

  private fun gameOf(file: RomMFile, title: String = RomMGameNames.baseName(file.filename)) = Game(
    title = title,
    uri = RomMFileAddress.uriOf(RomMManager.context, file),
    relativePath = file.filename,
    sizeBytes = file.sizeBytes,
    folder = RomMFileAddress.folderUri(RomMManager.context),
  )

  /** RomM's games for the library, given those found on the device and what their discs say. Blocking. */
  fun games(found: List<Game>, info: Map<Uri, DiscInfo>): List<Game> {
    val local = found.map { game ->
      val disc = info[game.uri]?.takeIf { it.titleId != 0L }?.let { DiscId(it.titleId, it.version) }
      if (disc != null) onDevice[game.uri.toString()] = disc to game.title
      LocalGame(game.relativePath.substringAfterLast('/'), disc)
    }
    if (!isSignedIn) return emptyList()
    RomMManager.gamePaths() // reads the stored list if that hasn't happened yet
    val catalog = RomMManager.catalog
    val known = catalog.mapNotNull { file -> knownDisc(file)?.let { file.fileId to it } }.toMap()
    RomMManager.onGamesScanned(catalog.mapTo(HashSet()) { it.path }, RomMGameRules.links(local, catalog, known))
    RomMManager.onScanStarted() // ends at once, because the library doesn't read these games
    val names = RomMGameNames.names(catalog)
    return RomMGameRules.remoteGames(local, catalog, known).map { gameOf(it, names.getValue(it.fileId)) }
  }

  private fun knownDisc(file: RomMFile): DiscId? =
    discs.cached(gameOf(file))?.takeIf { it.titleId != 0L }?.let { DiscId(it.titleId, it.version) }

  /** RomM's covers for the games without an icon from their disc, small. Blocking. */
  fun covers(games: List<Game>): Map<Uri, Bitmap> = games.mapNotNull { game ->
    val file = RomMManager.fileForPath(pathOf(game.uri)) ?: return@mapNotNull null
    val cover = RomMCovers.coverFile(file.romId) ?: return@mapNotNull null
    val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }.also { BitmapFactory.decodeFile(cover.path, it) }
    val options = BitmapFactory.Options().apply { inSampleSize = (size.outWidth / COVER_WIDTH).coerceAtLeast(1) }
    BitmapFactory.decodeFile(cover.path, options)?.let { game.uri to it }
  }.toMap()

  /** A game's disc and title, if its disc was read. */
  internal fun knownGame(path: String): Pair<DiscId, String>? {
    val file = RomMManager.fileForPath(path) ?: return onDevice[path]
    return knownDisc(file)?.let { it to (file.romName ?: RomMGameNames.baseName(file.filename)) }
  }

  /** Reads a game's disc if it wasn't read yet. Blocking. */
  internal fun learnGame(path: String) {
    if (knownGame(path) != null) return
    val file = RomMManager.fileForPath(path)
    if (file != null) {
      discs.read(gameOf(file))
      return
    }
    XboxDisc.open(RomMManager.context, Uri.parse(path)) {
      onDevice[path] = DiscId(it.titleId, it.version) to it.titleName.orEmpty()
    }
  }

  /** Whether the game's menu offers the saves in RomM. */
  fun canPickSaves(game: Game) = isSignedIn && RomMSaveSync.canPick(pathOf(game.uri))

  fun pickSaves(context: Context, game: Game) =
    RomMSaveSync.openPicker(pathOf(game.uri)) { (context as? FragmentActivity)?.supportFragmentManager }
}
