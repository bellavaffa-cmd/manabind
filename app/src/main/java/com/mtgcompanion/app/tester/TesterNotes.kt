package com.mtgcompanion.app.tester

/** One thing a tester build asks to be tried: what changed, and how to see it. */
data class TesterNote(val id: String, val title: String, val howToTry: String)

/**
 * What's new in this tester build — shown the first time it opens, each with "Works" and "Problem".
 * Rewritten for every build: it's the list of what to look at before the change goes to the real app.
 */
val TESTER_NOTES: List<TesterNote> = listOf(
    TesterNote(
        "version-strip",
        "Scanner: pick the right version under every scan",
        "1) Scan › add mode, with the last-scanned panel on (Settings › Scanner). Scan a card that has several printings (Sol Ring, Lightning Bolt, a basic land). Under the card, a strip of small pictures now appears: the version the scanner chose, outlined in gold, then the others it looks most like. " +
            "2) If the scanner chose the wrong one, tap the right picture: the row changes to it at once and the panel says Picked. Scan the same card again later: it should now come up as the one you picked. " +
            "3) When the card looks a lot like another card altogether, that card appears in the strip too, with its name in amber. Tap it if that's the one. " +
            "4) More, at the end of the strip, opens the full list of printings as the swap button does. " +
            "5) Try Fast mode too (scanner menu): the strip still appears, a moment later, with the newest printings. " +
            "6) Tell us if the strip ever shows the wrong card's versions, slows scanning down, or covers the card."
    )
)
