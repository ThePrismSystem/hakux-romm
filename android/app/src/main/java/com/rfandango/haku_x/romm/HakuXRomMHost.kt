package com.rfandango.haku_x.romm

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.rfandango.haku_x.R
import com.rfandango.haku_x.ui.theme.AppTheme
import io.github.theprismsystem.romm.RomMHost
import io.github.theprismsystem.romm.ui.StreamingStatsPreference
import java.io.File

/** What the RomM kit needs from hakuX. */
internal class HakuXRomMHost(private val context: Context) : RomMHost {
  private companion object {
    const val XBOX = "xbox"
  }

  override val tabsBySlug = mapOf(XBOX to XBOX)

  override val platformsJson = """["$XBOX"]"""

  /** The core reads up to 128 KiB at a time, and games stream from a few places of the disc. */
  override val engineTuningJson = """{"cache":{"block_size_mib":1.0,"foreground_slots":4,""" +
    """"background_workers":4,"read_ahead":{"maximum_blocks":128},""" +
    """"progressive":{"minimum_open_seconds":5.0,"minimum_read_calls":64}}}"""

  override val supportsSaveStates = false

  override val streamingStats = StreamingStatsPreference(context)

  override fun userDirectory(): File = context.getExternalFilesDir(null) ?: context.filesDir

  override fun requestLibraryRescan() = RomMLibrary.onLibraryChanged()

  override fun isSupportedFileName(name: String) = RomMGameRules.isSupportedFileName(name)

  override fun learnGame(path: String) = RomMLibrary.learnGame(path)

  override fun applyTheme(activity: AppCompatActivity) = activity.setTheme(materialTheme(activity))

  override fun materialTheme(context: Context) =
    if (AppTheme.isDark(context)) R.style.Theme_HakuX_RomM_Dark else R.style.Theme_HakuX_RomM
}
