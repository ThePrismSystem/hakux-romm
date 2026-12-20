package com.rfandango.haku_x.romm

import io.github.theprismsystem.romm.sync.SaveMember
import io.github.theprismsystem.romm.sync.SaveSets
import java.io.File

/**
 * A title's saves travel as its folder on the Xbox's E: drive (UDATA/<title ID>/...), the layout of
 * hakuX's own save exports (data/hdd/SaveArchive), so either can import the other's.
 */
internal object HakuXSaveRules {
  private const val AREA = "UDATA"

  private fun folder(saveKey: String) = "$AREA/$saveKey"

  /** A folder's child in any case, as the core matches names. */
  private fun child(dir: File, name: String) = dir.listFiles()?.firstOrNull { it.name.equals(name, ignoreCase = true) }

  fun members(driveE: File, saveKey: String): List<SaveMember> {
    val title = child(driveE, AREA)?.let { child(it, saveKey) } ?: return emptyList()
    return title.walkTopDown().filter { it.isFile }
      .map { SaveMember("${folder(saveKey)}/${it.relativeTo(title).invariantSeparatorsPath}", it) }
      .sortedBy { it.name }.toList()
  }

  fun accepts(saveKey: String, name: String): Boolean =
    SaveSets.isSafeRelative(name) && name.startsWith("${folder(saveKey)}/") && !name.endsWith('/')
}
