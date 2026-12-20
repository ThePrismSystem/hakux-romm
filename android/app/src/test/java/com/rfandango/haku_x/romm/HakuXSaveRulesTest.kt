package com.rfandango.haku_x.romm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class HakuXSaveRulesTest {
  @get:Rule
  val folder = TemporaryFolder()

  private fun write(path: String) = File(folder.root, path).apply { parentFile!!.mkdirs(); writeText(path) }

  @Test
  fun aSaveIsTheTitlesFolderOnDriveE() {
    write("UDATA/4d530004/TitleMeta.xbx")
    write("UDATA/4d530004/0123/save.bin")
    write("UDATA/4d53006e/0123/save.bin")
    write("TDATA/4d530004/dlc.bin")
    assertEquals(
      listOf("UDATA/4d530004/0123/save.bin", "UDATA/4d530004/TitleMeta.xbx"),
      HakuXSaveRules.members(folder.root, "4d530004").map { it.name },
    )
  }

  @Test
  fun foldersAreFoundInAnyCase() {
    write("udata/4D530004/a.bin")
    val members = HakuXSaveRules.members(folder.root, "4d530004")
    assertEquals(listOf("UDATA/4d530004/a.bin"), members.map { it.name })
    assertEquals("udata/4D530004/a.bin", members.single().file.readText())
  }

  @Test
  fun aTitleWithoutSavesHasNone() {
    assertTrue(HakuXSaveRules.members(folder.root, "4d530004").isEmpty())
  }

  @Test
  fun onlyTheTitlesOwnFilesAreAccepted() {
    assertTrue(HakuXSaveRules.accepts("4d530004", "UDATA/4d530004/0123/save.bin"))
    for (name in listOf(
      "UDATA/4d53006e/0123/save.bin", "TDATA/4d530004/a.bin", "UDATA/4d530004/../4d53006e/a.bin", "UDATA/4d530004/", "/UDATA/4d530004/a",
    )) assertFalse(name, HakuXSaveRules.accepts("4d530004", name))
  }
}
