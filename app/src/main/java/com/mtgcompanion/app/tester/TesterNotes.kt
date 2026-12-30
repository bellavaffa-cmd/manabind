package com.mtgcompanion.app.tester

/** One thing a tester build asks to be tried: what changed, and how to see it. */
data class TesterNote(val id: String, val title: String, val howToTry: String)

/**
 * What's new in this tester build — shown the first time it opens, each with "Works" and "Problem".
 * Rewritten for every build: it's the list of what to look at before the change goes to the real app.
 */
val TESTER_NOTES: List<TesterNote> = listOf(
    TesterNote(
        "simpler-home",
        "Home: less on it",
        "On a phone, Home now has your last deck, Start a game and your decks. Your numbers (decks, binders, value, match record) and Card of the day and news are one row each at the bottom: tap to open them, and they stay as you left them, also after closing the app. " +
            "Friends is only in the bottom bar now, and Rules is the book at the top of Play and Search. Say if you miss something, or if anything else should go. Tablets look as before."
    ),
    TesterNote(
        "simpler-collection",
        "Collection: your cards start right under the tabs",
        "Collection › Cards. One line sits over the cards: how many you have, and Needs attention. Tap the number of cards to open the totals and Breakdown. " +
            "Group by, Lent out, For sale, No location yet, Graded and Spares are now in Filters (the icon in the search box), with a Show N cards button at the end. " +
            "Pick a few and close it: each shows as a chip you can take off, and Clear all takes them all off."
    ),
    TesterNote(
        "attention-spread-thin",
        "Needs attention: spread thin is in there",
        "Cards your decks use more copies of than you own used to be a line on Cards. It's now one of the things under Needs attention: tap See them. " +
            "Needs attention shows on Cards and Storage, no longer on Binders and Wishlist. The line for cards in no binder is on Binders only. Say if either is harder to find."
    ),
    TesterNote(
        "no-sections",
        "Locations have no sections any more",
        "Open a box that had sections (by colour, by type, named ones): its cards should be one list, in its sorting order, with the same cards and counts as before. " +
            "Change location no longer has Sections by or Sections, and the label's Show on it has no Sections. Put a card away or import a CSV: it should go in with no section. " +
            "Say if a card count changed, a card vanished from a box, or anything still mentions a section. (Split a full box isn't offered now, since it split on sections.)"
    )
)
