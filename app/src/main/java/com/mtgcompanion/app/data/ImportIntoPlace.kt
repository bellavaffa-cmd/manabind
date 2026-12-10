package com.mtgcompanion.app.data

/*
 * Import a list into a storage place (a box, a binder place, a deck box, a shelf or any other): a
 * pasted list or a ManaBox-style CSV, put away into the place copy by copy as if each had been
 * scanned there with "Put cards away" (putAway in StoragePlaces.kt). A copy the user owns with no
 * place is given this one, a copy in another place moves here, and a card not owned is added to the
 * Unsorted pile, here. Copies the list names that are already here count towards it, so importing
 * the same list twice doesn't double the place.
 *
 * Pure, so it can be tested (ImportIntoPlaceTest.kt).
 */

/** What an import into a place did, copy by copy. */
data class PlaceImportCounts(val placed: Int = 0, val moved: Int = 0, val added: Int = 0, val alreadyHere: Int = 0) {
    val total: Int get() = placed + moved + added + alreadyHere
}

/** One card to put away: the card, its copies (plain and foil) and how a new entry for it looks. */
data class PlaceImportCard(
    val cardId: String,
    val name: String,
    val plain: Int,
    val foil: Int,
    val newEntry: CollectionEntry,
    val facts: CardFacts? = null
)

/**
 * [collections] with [cards] put away into [placeId], and what happened. [factsOf] gives the facts
 * of cards already in the collection, for a box sorted by rule (suggestSpot).
 */
fun importIntoPlace(
    collections: List<Collection>,
    placeId: String,
    cards: List<PlaceImportCard>,
    factsOf: (CollectionEntry) -> CardFacts? = { null }
): Pair<List<Collection>, PlaceImportCounts> {
    var out = collections
    var counts = PlaceImportCounts()
    for (card in cards) {
        for (foil in listOf(false, true)) {
            val wanted = if (foil) card.foil else card.plain
            if (wanted <= 0) continue
            val here = placeAndInside(placesOf(out), placeId)
            val already = out.filter { it.kind != CollectionType.WISHLIST }.sumOf { c ->
                c.entries.filter { it.scryfallId == card.cardId }.sumOf { e ->
                    placedCopies(e).filter { it.placeId in here && it.isFoil == foil }.sumOf { it.qty }
                }
            }
            val counted = minOf(already, wanted)
            counts = counts.copy(alreadyHere = counts.alreadyHere + counted)
            repeat(wanted - counted) {
                val place = placesOf(out).firstOrNull { it.id == placeId } ?: return out to counts
                val (spot, _) = suggestSpot(place, card.facts, out, factsOf)
                val outcome = putAway(out, card.cardId, card.name, spot, card.newEntry, foil)
                when (outcome.result) {
                    PutAwayResult.PLACED -> { out = outcome.collections; counts = counts.copy(placed = counts.placed + 1) }
                    PutAwayResult.MOVED -> { out = outcome.collections; counts = counts.copy(moved = counts.moved + 1) }
                    PutAwayResult.NEW -> { out = outcome.collections; counts = counts.copy(added = counts.added + 1) }
                    // Another printing or copy is here already; the list says there's one more, so add it.
                    PutAwayResult.HERE -> {
                        out = addedHere(out, card.cardId, spot, card.newEntry, foil).first
                        counts = counts.copy(added = counts.added + 1)
                    }
                }
            }
        }
    }
    return out to counts
}

/** The resolved import's cards, ready to put away into a place. */
fun placeImportCards(result: ImportResult): List<PlaceImportCard> = result.cards.map { c ->
    PlaceImportCard(
        cardId = c.card.id,
        name = c.card.name,
        plain = c.quantity,
        foil = c.foilQuantity,
        newEntry = c.toEntry().copy(quantity = 0, foilQuantity = 0),
        facts = cardFactsOf(c.card)
    )
}
