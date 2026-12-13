package com.mtgcompanion.app.tester

/** One thing a tester build asks to be tried: what changed, and how to see it. */
data class TesterNote(val id: String, val title: String, val howToTry: String)

/**
 * What's new in this tester build — shown the first time it opens, each with "Works" and "Problem".
 * Rewritten for every build: it's the list of what to look at before the change goes to the real app.
 */
val TESTER_NOTES: List<TesterNote> = listOf(
    TesterNote(
        "owner-seat",
        "Life counter: sit at your own table with your profile",
        "For when your phone is the life counter. Signed in, open the life counter and swipe up on your seat's tile. " +
            "1) Tap \"This is me\", then pick a deck (or \"Sit here · no deck\"). Within a second or two your name and profile picture should go on the tile, and the panel should show \"Playing · you\", with \"Me · saving to <deck>\" under it. " +
            "2) Have a friend join another seat with the QR code as usual: both should show, and their remote should work as before. " +
            "3) Finish a game: it should be saved to the deck you picked (the deck's games list), the same as \"This is me\" did before. " +
            "4) Pick \"This is me\" on a different seat: you should move there and the old seat go back to a plain player. " +
            "5) \"Free seat\" or \"Not me\": your profile comes off the seat and games stop saving to your deck. " +
            "6) Signed out or in airplane mode, \"This is me\" should still work the old way (deck only, no profile). " +
            "7) Start a new game at the same table: you should still be in your seat."
    ),
    TesterNote(
        "scanner-391",
        "Scanner: unchanged from 3.9.1",
        "Nothing new in the scanner this build. If cards scanned with 3.9.1 sometimes didn't go in, or said \"Didn't recognize\", note which ones."
    )
)
