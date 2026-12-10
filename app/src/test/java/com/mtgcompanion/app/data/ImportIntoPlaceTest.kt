package com.mtgcompanion.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

/** Importing a list into a storage place: each copy put away there as if it had been scanned. */
class ImportIntoPlaceTest {

    private val sol = "sol-ring"
    private val bolt = "bolt"

    private fun card(id: String, name: String, plain: Int, foil: Int = 0) =
        PlaceImportCard(id, name, plain, foil, CollectionEntry(id, name, null, quantity = 0))

    private fun copiesIn(collections: List<Collection>, placeId: String, id: String, foil: Boolean = false) =
        collections.sumOf { c -> c.entries.filter { it.scryfallId == id }.sumOf { e -> placedCopies(e).filter { it.placeId == placeId && it.isFoil == foil }.sumOf { it.qty } } }

    private fun owned(collections: List<Collection>, id: String) =
        collections.sumOf { c -> c.entries.filter { it.scryfallId == id }.sumOf { it.quantity + it.foilQuantity } }

    private val box = StoragePlace("box", "Red box", PlaceKind.BOX.name)
    private val shelf = StoragePlace("shelf", "Shelf", PlaceKind.SHELF.name)

    @Test
    fun cardsNotOwnedAreAddedHere() {
        val pile = Collection(UNSORTED_COLLECTION_ID, UNSORTED_COLLECTION_NAME, storagePlaces = listOf(box))
        val (out, counts) = importIntoPlace(listOf(pile), "box", listOf(card(sol, "Sol Ring", 2, 1)))
        assertEquals(PlaceImportCounts(added = 3), counts)
        assertEquals(2, copiesIn(out, "box", sol))
        assertEquals(1, copiesIn(out, "box", sol, foil = true))
        assertEquals(3, owned(out, sol))
    }

    @Test
    fun copiesWithNoPlaceAreGivenThisOneAndOthersMoveHere() {
        val pile = Collection(
            UNSORTED_COLLECTION_ID, UNSORTED_COLLECTION_NAME,
            listOf(
                CollectionEntry(sol, "Sol Ring", null, quantity = 1),
                CollectionEntry(bolt, "Lightning Bolt", null, quantity = 1, places = listOf(CopyPlace("shelf", 1)))
            ),
            storagePlaces = listOf(box, shelf)
        )
        val (out, counts) = importIntoPlace(listOf(pile), "box", listOf(card(sol, "Sol Ring", 1), card(bolt, "Lightning Bolt", 2)))
        assertEquals(PlaceImportCounts(placed = 1, moved = 1, added = 1), counts)
        assertEquals(1, copiesIn(out, "box", sol))
        assertEquals(2, copiesIn(out, "box", bolt))
        assertEquals(0, copiesIn(out, "shelf", bolt))
        assertEquals(1, owned(out, sol))
        assertEquals(2, owned(out, bolt))
    }

    @Test
    fun importingTheSameListTwiceDoesNotDoubleIt() {
        val pile = Collection(UNSORTED_COLLECTION_ID, UNSORTED_COLLECTION_NAME, storagePlaces = listOf(box))
        val list = listOf(card(sol, "Sol Ring", 3))
        val (once, _) = importIntoPlace(listOf(pile), "box", list)
        val (twice, counts) = importIntoPlace(once, "box", list)
        assertEquals(PlaceImportCounts(alreadyHere = 3), counts)
        assertEquals(3, owned(twice, sol))
    }

    @Test
    fun oneMoreThanIsHereIsAdded() {
        val pile = Collection(UNSORTED_COLLECTION_ID, UNSORTED_COLLECTION_NAME, storagePlaces = listOf(box))
        val (once, _) = importIntoPlace(listOf(pile), "box", listOf(card(sol, "Sol Ring", 1)))
        val (twice, counts) = importIntoPlace(once, "box", listOf(card(sol, "Sol Ring", 2)))
        assertEquals(PlaceImportCounts(added = 1, alreadyHere = 1), counts)
        assertEquals(2, copiesIn(twice, "box", sol))
    }
}
