package com.mtgcompanion.app.tester

/** One thing a tester build asks to be tried: what changed, and how to see it. */
data class TesterNote(val id: String, val title: String, val howToTry: String)

/**
 * What's new in this tester build — shown the first time it opens, each with "Works" and "Problem".
 * Rewritten for every build: it's the list of what to look at before the change goes to the real app.
 */
val TESTER_NOTES: List<TesterNote> = listOf(
    TesterNote(
        "import-into-place",
        "Import a list or CSV into a place",
        "1) Export a CSV from ManaBox (or Moxfield, Archidekt, Deckbox…), or write a short list like \"4 Lightning Bolt\". " +
            "2) Collection › Places › open a box, deck box, shelf, binder place or any other › the ••• menu › Import a list or CSV. Choose the file (or paste), then Import. " +
            "3) Every card goes into that place, as if you'd scanned it there: cards you own with no place are given it, cards in another place move here, and cards you don't own yet are added (to No binder, kept here). The summary at the end says how many of each. " +
            "4) Import the same file into the same place again: nothing doubles — it says they're already here. " +
            "5) In a box sorted by rule (colour, set…), imported cards land in the right sections; in a binder place they fill the next empty pockets."
    ),
    TesterNote(
        "deck-import-file",
        "Decks: import a CSV file",
        "Open a deck › Import list › Choose a file, and pick a .csv or .txt from ManaBox, Moxfield or Archidekt. The list fills in; Import adds the cards to the deck as a pasted list does. " +
            "Binders and cubes already took files — check a ManaBox CSV still imports into a binder (binder › ••• › Import) and a cube."
    )
)
