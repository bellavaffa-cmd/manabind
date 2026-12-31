package com.mtgcompanion.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class UpdateNotesTest {
    @Test
    fun `the notes read as plain words, without the files list`() {
        assertEquals(
            "A simpler Home\nChanged\n• Home shows less. Tap Start a game or your decks.\n• See the site",
            plainNotes("## A simpler Home\r\n\r\n### Changed\r\n- **Home shows less.** Tap *Start a game* or your decks.\n- See [the site](https://manabind.com)\n\n### Which file to download\n\n- **app-release-arm64-v8a.apk**: most phones")
        )
        assertEquals("", plainNotes(""))
        assertEquals("2 * 3 * 4", plainNotes("2 * 3 * 4"))
    }
}
