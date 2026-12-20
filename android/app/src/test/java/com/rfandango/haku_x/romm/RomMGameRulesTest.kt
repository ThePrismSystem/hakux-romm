package com.rfandango.haku_x.romm

import io.github.theprismsystem.romm.RomMFile
import io.github.theprismsystem.romm.RomMGameLink
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RomMGameRulesTest {
  private val halo = DiscId(0x4D530004, 5)
  private val fable = DiscId(0x4D53006E, 2)

  private fun file(id: Long, name: String) = RomMFile(fileId = id, romId = id + 100, filename = name, sizeBytes = 1)

  @Test
  fun takesTheImagesTheLibraryTakes() {
    for (name in listOf("Halo.iso", "Halo.xiso.iso", "Halo.XISO", "Halo.cso", "Halo.cci")) assertTrue(name, RomMGameRules.isSupportedFileName(name))
    for (name in listOf("Halo.zip", "Halo.7z", "iso")) assertFalse(name, RomMGameRules.isSupportedFileName(name))
  }

  @Test
  fun aGameInBothPlacesIsTheOneOnTheDevice() {
    val catalog = listOf(file(1, "Halo (USA).iso"), file(2, "Fable.xiso.iso"), file(3, "Jade Empire.iso"))
    val onDevice = listOf(LocalGame("Halo (USA).xiso.iso", null), LocalGame("fable-tlc.iso", fable))
    val discs = mapOf(2L to fable)
    assertEquals(listOf(3L), RomMGameRules.remoteGames(onDevice, catalog, discs).map { it.fileId })
  }

  @Test
  fun anotherDiscOfTheSameTitleStays() {
    val catalog = listOf(file(1, "Disc 2.iso"))
    val onDevice = listOf(LocalGame("Disc 1.iso", halo))
    assertEquals(1, RomMGameRules.remoteGames(onDevice, catalog, mapOf(1L to halo.copy(version = 6))).size)
  }

  @Test
  fun gamesOnTheDeviceAreLinkedByNameOrDisc() {
    val catalog = listOf(file(1, "Halo (USA).iso"), file(2, "Fable.xiso.iso"))
    val onDevice = listOf(LocalGame("Halo (USA).xiso.iso", halo), LocalGame("fable-tlc.iso", fable), LocalGame("Unread.iso", null))
    val links = RomMGameRules.links(onDevice, catalog, mapOf(2L to fable))
    assertEquals(
      mapOf("4d530004" to RomMGameLink(101, 1, "Halo (USA).iso"), "4d53006e" to RomMGameLink(102, 2, "Fable.xiso.iso")),
      links,
    )
  }
}
