package com.mtgcompanion.app.tester

/** One thing a tester build asks to be tried: what changed, and how to see it. */
data class TesterNote(val id: String, val title: String, val howToTry: String)

/**
 * What's new in this tester build — shown the first time it opens, each with "Works" and "Problem".
 * Rewritten for every build: it's the list of what to look at before the change goes to the real app.
 */
val TESTER_NOTES: List<TesterNote> = listOf(
    TesterNote(
        "scan-open-crash",
        "Scanner: no longer crashes on opening",
        "Builds 57–59 crashed as soon as the scanner opened. Open the scanner from every place you use it (Add cards, a deck, a place, sort, put away) and check it opens; then go through the notes below."
    ),
    TesterNote(
        "scan-light",
        "Scanner: the light comes on by itself in the dark, and it warns about glare",
        "1) Scan in a dim room with the phone's light off: after about a second of dark, the light should come on by itself and the scanner say so. Cards should then read. " +
            "2) If the light then glares on a card (foils, sleeves), it should turn itself off again and tell you to tilt the card. Say if it flickers on and off. " +
            "3) Turn the light on or off yourself from the menu: from then on it should leave it as you set it until you close the scanner. " +
            "4) Scan under a lamp so glare sits on the card: a line should ask you to tilt it. Say if that line shows when there's no glare (e.g. white-bordered cards). " +
            "5) Normal, well-lit scanning should be unchanged: no light, no warnings."
    ),
    TesterNote(
        "scan-votes-frames",
        "Scanner: quicker on clear names, picks the sharpest frame, and the picture can overrule a misread title",
        "1) Scan › add mode, normal (not Fast) scanning: hold a card still with its name clear. It should go in after a single steady read — noticeably sooner than build 57. " +
            "2) Scan while moving a little or in dim light: the card's picture now comes from the sharpest moment, not the last one. Say whether the right printing comes up more often. " +
            "3) Scan a card whose title is hard to read (foil, glare, worn): if the picture and the set code agree it's another card, that card goes in instead of the misread one. Tell us any time this picks the wrong card. " +
            "4) Scan two different cards whose names start alike one after the other (e.g. Llanowar Elves then Llanowar Visionary, or two \"Sword of …\"): the second one should now go in — before, it was often skipped as the same card. " +
            "5) Holding the same card still should still not add it twice."
    ),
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
