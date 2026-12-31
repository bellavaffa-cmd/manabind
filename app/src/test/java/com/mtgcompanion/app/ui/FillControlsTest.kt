package com.mtgcompanion.app.ui

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Filled controls come from ui/common/FillControls.kt: Material's own drew pale text on gold, and an off switch with no knob to see. */
class FillControlsTest {
    @Test
    fun noScreenUsesMaterialsOwnFilledControls() {
        val root = File("src/main/java/com/mtgcompanion/app")
        val files = root.walkTopDown().filter { it.extension == "kt" && it.name != "FillControls.kt" }.toList()
        assertTrue("sources not found", files.size > 100)
        val own = Regex("""androidx\.compose\.material3\.(Button|Badge|Switch)(\s|\(|$)""")
        val found = files.flatMap { f -> f.readLines().filter { own.containsMatchIn(it) }.map { "${f.name}: ${it.trim()}" } }
        assertEquals(emptyList<String>(), found)
    }
}
