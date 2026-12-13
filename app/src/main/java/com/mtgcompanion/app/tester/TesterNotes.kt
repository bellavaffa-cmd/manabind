package com.mtgcompanion.app.tester

/** One thing a tester build asks to be tried: what changed, and how to see it. */
data class TesterNote(val id: String, val title: String, val howToTry: String)

/**
 * What's new in this tester build — shown the first time it opens, each with "Works" and "Problem".
 * Rewritten for every build: it's the list of what to look at before the change goes to the real app.
 */
val TESTER_NOTES: List<TesterNote> = listOf(
    TesterNote(
        "no-sections",
        "Locations have no sections any more",
        "Open a box that had sections (by colour, by type, named ones): its cards should be one list, in its sorting order, with the same cards and counts as before. " +
            "Change location no longer has Sections by or Sections, and the label's Show on it has no Sections. Put a card away or import a CSV: it should go in with no section. " +
            "Say if a card count changed, a card vanished from a box, or anything still mentions a section. (Split a full box isn't offered now, since it split on sections.)"
    ),
    TesterNote(
        "import-sort-by-rules",
        "Import: CSV cards sorted into your locations by their rules",
        "You need a few locations with rules (Change location › Holds and Sections by). " +
            "1) Collection › Import a CSV from another app with no location column: the import shows Sort into my locations, switched on. Import, and the summary should say how many went to each location and how many fit none. Open a location: the cards should be there, in the right section. " +
            "2) A CSV with a location column: each value now offers Sort by my rules, and Blank rows start on it. " +
            "3) Switch it off and import again: the cards come in with no location yet, as before. " +
            "4) Importing into one location (a location's ⋯ › Import) still puts everything there. " +
            "5) Say if a card lands somewhere its rules shouldn't send it, or a location goes over its size without a warning."
    ),
    TesterNote(
        "sort-unplaced-by-rules",
        "Storage: sort every card with no location by your rules",
        "Storage tab, under “N without a location”: Sort them by my rules. It looks your cards up (needs the internet), then shows how many go to each location and how many fit none; Sort does it. Cards that already have a location, cards lent out and cards in decks shouldn't move."
    ),
    TesterNote(
        "place-is-location",
        "Storage: “place” is now “location”",
        "Everywhere the app said place it now says location: No location yet, New location inside, Change location, Delete location, Value by location, the Advanced filter's Location, Search everywhere's Locations. Go through Storage, a card's Where it is, Put away, Check, Labels, Lend and the Cards tab's Group by, and tell us any screen that still says place, or where location reads oddly. Nothing else changed: your boxes, binders and where each card is stay as they were."
    ),
    TesterNote(
        "remove-sections",
        "Storage: remove a box's sections",
        "1) Open a box that is split into sections (by set, colour…). Tap ⋯ › Remove sections, then confirm. The box should show one list of all its cards, with the same number of copies as before. " +
            "2) Put a card away into it: it should go in without a section. " +
            "3) Change location: Sections by should say None. Pick a level again and check new cards get sections again. " +
            "4) A box whose Sections by was already None but still showed set groups: it should now show one list even before you remove anything. " +
            "5) Binders don't offer Remove sections."
    ),
    TesterNote(
        "deck-menu-groups",
        "Decks: the deck menu in groups",
        "Open a deck › ⋯. The actions are now under Play, Cards, Your cards and Deck. Cards and Your cards start folded: tap the heading to open them. Check every action you use is still there and still works, and say whether it feels less cluttered."
    )
)
