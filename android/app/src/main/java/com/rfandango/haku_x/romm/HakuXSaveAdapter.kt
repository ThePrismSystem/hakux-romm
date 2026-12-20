package com.rfandango.haku_x.romm

import com.rfandango.haku_x.data.hdd.HddStore
import com.rfandango.haku_x.data.hdd.XboxHdd
import io.github.theprismsystem.romm.RomMGameNames
import io.github.theprismsystem.romm.RomMManager
import io.github.theprismsystem.romm.sync.SaveAdapter
import io.github.theprismsystem.romm.sync.SaveMember
import io.github.theprismsystem.romm.sync.SaveTarget

/**
 * hakuX's saves for the RomM kit. Savestates stay on the device: a game's states share files
 * (SaveStateStore's blobs), and RomM keeps each state as one.
 */
internal object HakuXSaveAdapter : SaveAdapter {
  private const val DRIVE_E = 1

  override val emulator = "hakux"

  override fun target(path: String): SaveTarget? {
    val (disc, title) = RomMLibrary.knownGame(path) ?: return null
    val key = disc.saveKey
    val romId = RomMManager.romIdFor(path, key) ?: return null
    val nameInRomM = RomMManager.fileForPath(path)?.filename ?: RomMManager.linkFor(path, key)?.fileName.orEmpty()
    return SaveTarget(key, romId, title, RomMGameNames.baseName(nameInRomM).ifEmpty { key })
  }

  override fun saveRoot(target: SaveTarget) = XboxHdd.folder(HddStore(RomMManager.context).root, DRIVE_E)

  override fun saveMembers(target: SaveTarget): List<SaveMember> = HakuXSaveRules.members(saveRoot(target), target.key)

  override fun accepts(target: SaveTarget, entryName: String) = HakuXSaveRules.accepts(target.key, entryName)
}
