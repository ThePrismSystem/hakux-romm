package com.rfandango.haku_x.romm

import io.github.theprismsystem.romm.RomMFile
import io.github.theprismsystem.romm.RomMGameLink
import io.github.theprismsystem.romm.RomMGameNames
import io.github.theprismsystem.romm.RomMPaths

/** A disc, by its certificate: the title ID and the version, which tells a title's discs apart. */
internal data class DiscId(val titleId: Long, val version: Long) {
  /** What the title's saves go by: its folder's name on the Xbox's hard disk. */
  val saveKey: String get() = "%08x".format(titleId)
}

/** A game on the device; disc is null while the image hasn't been read. */
internal data class LocalGame(val fileName: String, val disc: DiscId?)

/** How the games in RomM join the library. */
internal object RomMGameRules {
  private val EXTENSIONS = setOf("iso", "xiso", "cso", "cci")
  private const val XISO = ".xiso.iso"

  fun isSupportedFileName(name: String) = RomMPaths.hasExtension(name, EXTENSIONS)

  /** "Halo.xiso.iso" is the same game as "Halo.iso". */
  private fun plainName(name: String) = if (name.endsWith(XISO, ignoreCase = true)) name.dropLast(XISO.length) + ".iso" else name

  private fun plain(catalog: List<RomMFile>) = catalog.map { it.copy(filename = plainName(it.filename)) }

  /** The games that aren't among those on the device. discs: those read so far, by RomM's file ID. */
  fun remoteGames(onDevice: List<LocalGame>, catalog: List<RomMFile>, discs: Map<Long, DiscId>): List<RomMFile> {
    val there = onDevice.mapNotNullTo(HashSet()) { it.disc }
    val others = RomMGameNames.remoteGames(onDevice.map { plainName(it.fileName) }, plain(catalog)).mapTo(HashSet()) { it.fileId }
    return catalog.filter { it.fileId in others && discs[it.fileId] !in there }
  }

  /** The games on the device that RomM has as well, by the keys of their saves. */
  fun links(onDevice: List<LocalGame>, catalog: List<RomMFile>, discs: Map<Long, DiscId>): Map<String, RomMGameLink> {
    val byId = catalog.associateBy { it.fileId }
    val byName = RomMGameNames.links(onDevice.map { plainName(it.fileName) }, plain(catalog))
    val byDisc = catalog.sortedByDescending { it.fileId }.mapNotNull { f -> discs[f.fileId]?.let { it to f.fileId } }.toMap()
    return onDevice.mapNotNull { game ->
      val disc = game.disc ?: return@mapNotNull null
      val fileId = byName[RomMGameNames.baseName(plainName(game.fileName))]?.fileId ?: byDisc[disc] ?: return@mapNotNull null
      val file = byId.getValue(fileId)
      disc.saveKey to RomMGameLink(file.romId, file.fileId, file.filename)
    }.toMap()
  }
}
