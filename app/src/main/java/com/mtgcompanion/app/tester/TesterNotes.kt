package com.mtgcompanion.app.tester

/** One thing a tester build asks to be tried: what changed, and how to see it. */
data class TesterNote(val id: String, val title: String, val howToTry: String)

/**
 * What's new in this tester build — shown the first time it opens, each with "Works" and "Problem".
 * Rewritten for every build: it's the list of what to look at before the change goes to the real app.
 */
val TESTER_NOTES: List<TesterNote> = listOf(
    TesterNote(
        "welcome-banner",
        "The welcome screen has artwork",
        "1) Settings › Getting started opens the welcome screen. In the dark theme a candle-lit game table now runs across the top and fades into the background; the progress dots and Skip sit over its top, \"Welcome to Manabind\" and the title start where it has faded. Check everything reads easily. " +
            "2) Step through all four steps (Next / Later / Back): the picture stays at the top of each. Scroll a long step: the picture scrolls away with the page. " +
            "3) Switch the accent colour (gold, sapphire, amethyst, ruby, emerald) in Settings and look again: the picture should suit each one. " +
            "4) Switch to the light theme: the welcome screen has no picture there, as before. " +
            "5) Turn the phone sideways or try a tablet if you have one: the picture fills the width without stretching."
    )
)
