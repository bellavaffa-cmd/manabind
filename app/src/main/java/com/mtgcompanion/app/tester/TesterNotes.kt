package com.mtgcompanion.app.tester

/** One thing a tester build asks to be tried: what changed, and how to see it. */
data class TesterNote(val id: String, val title: String, val howToTry: String)

/**
 * What's new in this tester build — shown the first time it opens, each with "Works" and "Problem".
 * Rewritten for every build: it's the list of what to look at before the change goes to the real app.
 */
val TESTER_NOTES: List<TesterNote> = listOf(
    TesterNote(
        "scan-on-phone",
        "Scanner: cards found on the phone, without waiting for the internet",
        "The scanner now looks a card's name up on the phone instead of asking Scryfall first, and picks the printing there too. " +
            "1) Scan › add mode: scan a pile of 15–20 different cards at your normal pace. Each card's row should appear sooner than before, and a pile shouldn't fall behind. The price and set name may appear a moment after the card itself — that's expected. " +
            "2) Turn on airplane mode and scan a few cards you've scanned before and a few you haven't: they should still be named, with their picture, set and number. Turn the internet back on: their prices fill in by themselves within a few seconds. " +
            "3) Check the right printing still comes up, and the version strip under the scan (build 56) still works; tap a version while offline and say what happens. " +
            "4) Sort, Put away and Check modes: they still work as before (they wait for the card's details, as they need its colour and type). " +
            "5) Cards with odd names — split cards (Fire // Ice), double-faced cards, Universes Beyond cards with another name printed large — should still be found. " +
            "6) Tell us if a card ever comes in as the wrong card that it didn't before, or if a row stays without a price."
    ),
    TesterNote(
        "version-strip",
        "Scanner: pick the right version under every scan",
        "Under each scan in add mode, a strip of the versions it looks most like; tap one to swap. More opens every printing. (From build 56 — check it still works alongside the change above.)"
    )
)
