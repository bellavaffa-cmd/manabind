package com.mtgcompanion.app.tester

/** One thing a tester build asks to be tried: what changed, and how to see it. */
data class TesterNote(val id: String, val title: String, val howToTry: String)

/**
 * What's new in this tester build — shown the first time it opens, each with "Works" and "Problem".
 * Rewritten for every build: it's the list of what to look at before the change goes to the real app.
 */
val TESTER_NOTES: List<TesterNote> = listOf(
    TesterNote(
        "remove-sections",
        "Storage: remove a box's sections",
        "1) Open a box that is split into sections (by set, colour…). Tap ⋯ › Remove sections, then confirm. The box should show one list of all its cards, with the same number of copies as before. " +
            "2) Put a card away into it: it should go in without a section. " +
            "3) Change place: Sections by should say None. Pick a level again and check new cards get sections again. " +
            "4) A box whose Sections by was already None but still showed set groups: it should now show one list even before you remove anything. " +
            "5) Binders don't offer Remove sections."
    ),
    TesterNote(
        "deck-menu-groups",
        "Decks: the deck menu in groups",
        "Open a deck › ⋯. The actions are now under Play, Cards, Your cards and Deck. Cards and Your cards start folded: tap the heading to open them. Check every action you use is still there and still works, and say whether it feels less cluttered."
    )
)
