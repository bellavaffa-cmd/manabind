package com.mtgcompanion.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The version strip under a scan: the chosen printing first, the name's other printings, then look-alike cards. */
class ScanAlternativesTest {

    private var row = 0
    private fun m(id: String, name: String, set: String, score: Float, group: Int = row) =
        IndexMatch(IndexEntry(row++, id, 0, name, set, "1", group), score)

    @Test
    fun theShownPrintingComesFirstThenTheOthersByLikeness() {
        val named = listOf(m("a", "Sol Ring", "cmr", 0.9f), m("b", "Sol Ring", "c21", 0.85f), m("c", "Sol Ring", "ltc", 0.8f))
        val strip = scanAlternatives("b", "Sol Ring", null, named, emptyList())
        assertEquals(listOf("b", "a", "c"), strip.map { it.id })
        assertTrue(strip.none { it.otherCard })
    }

    @Test
    fun aLookAlikeCardIsOfferedWhenItIsCloseEnough() {
        val named = listOf(m("a", "Llanowar Elves", "m19", 0.80f))
        val anywhere = listOf(
            m("x", "Elvish Mystic", "m14", 0.86f),
            m("a2", "Llanowar Elves", "m19", 0.80f),
            m("y", "Fyndhorn Elves", "ice", 0.60f)
        )
        val strip = scanAlternatives("a", "Llanowar Elves", null, named, anywhere)
        assertEquals(listOf("a", "x"), strip.map { it.id })
        assertTrue(strip[1].otherCard)
        assertFalse(strip[0].otherCard)
    }

    @Test
    fun noMoreThanTwoOtherCardsAndOnePerName() {
        val named = listOf(m("a", "Shock", "m19", 0.80f))
        val anywhere = listOf(
            m("x1", "Lightning Bolt", "m10", 0.85f), m("x2", "Lightning Bolt", "a25", 0.84f),
            m("y", "Burst Lightning", "zen", 0.83f), m("z", "Chain Lightning", "leg", 0.82f)
        )
        val strip = scanAlternatives("a", "Shock", null, named, anywhere)
        assertEquals(listOf("a", "x1", "y"), strip.map { it.id })
    }

    @Test
    fun theScryfallImageAddressIsBuiltFromTheId() {
        assertEquals("https://cards.scryfall.io/small/front/0/a/0afa0e33.jpg", scryfallSmallImage("0afa0e33"))
        assertEquals("https://cards.scryfall.io/small/back/0/a/0afa0e33.jpg", scryfallSmallImage("0afa0e33", 1))
    }
}
