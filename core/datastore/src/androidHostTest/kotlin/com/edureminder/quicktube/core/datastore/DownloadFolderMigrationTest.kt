package com.edureminder.quicktube.core.datastore

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DownloadFolderMigrationTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun movesLegacyFolderWhenDestinationIsMissing() {
        val old = tmp.newFolder("QuickTube")
        File(old, "video.mp4").writeText("old media")
        val target = File(tmp.root, "DUO")
        assertTrue(migrateDownloadFolderContents(old, target))
        assertEquals("old media", File(target, "video.mp4").readText())
        assertFalse(old.exists())
    }

    @Test fun mergesWithoutOverwritingExistingFiles() {
        val old = tmp.newFolder("QuickTube")
        val target = tmp.newFolder("DUO")
        File(old, "clip.mp4").writeText("legacy")
        File(target, "clip.mp4").writeText("new")
        File(old, "nested").mkdir()
        File(File(old, "nested"), "photo.jpg").writeText("photo")
        assertTrue(migrateDownloadFolderContents(old, target))
        assertEquals("new", File(target, "clip.mp4").readText())
        assertEquals("legacy", File(target, "clip (1).mp4").readText())
        assertEquals("photo", File(File(target, "nested"), "photo.jpg").readText())
        assertFalse(old.exists())
    }

    @Test fun refusesWhenDestinationIsAFile() {
        val old = tmp.newFolder("QuickTube")
        File(old, "clip.mp4").writeText("legacy")
        val target = File(tmp.root, "DUO").apply { writeText("not a directory") }
        assertFalse(migrateDownloadFolderContents(old, target))
        assertEquals("legacy", File(old, "clip.mp4").readText())
    }
}
