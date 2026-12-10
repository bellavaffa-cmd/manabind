package com.mtgcompanion.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The scanner's name lookup on the phone: strict, and null whenever Scryfall should be asked instead. */
class LocalNamesTest {

    private val names = LocalNames(listOf(
        "Lightning Bolt", "Lightning Bolas", "Sol Ring", "Llanowar Elves", "Llanowar Visionary",
        "Delver of Secrets // Insectile Aberration", "Fire // Ice", "Bat-"
    ))

    @Test
    fun anExactTitleIsFoundWhateverTheCaseAndPunctuation() {
        assertEquals("Sol Ring", names.match("SOL RING"))
        assertEquals("Llanowar Elves", names.match("Llanowar Elves."))
    }

    @Test
    fun eitherFaceOfADoubleFacedCardFindsIt() {
        assertEquals("Delver of Secrets // Insectile Aberration", names.match("Delver of Secrets"))
        assertEquals("Fire // Ice", names.match("Fire"))
    }

    @Test
    fun aLetterMisreadInALongNameIsStillFound() {
        assertEquals("Llanowar Visionary", names.match("Llanowar Vislonary"))
    }

    @Test
    fun twoNamesEquallyNearAreLeftToScryfall() {
        // One letter from both "Lightning Bolt" and "Lightning Bolas".
        assertNull(names.match("Lightning Bola"))
    }

    @Test
    fun shortNamesMustReadExactly() {
        assertEquals("Bat-", names.match("Bat"))
        assertNull(names.match("Baa"))
    }

    @Test
    fun halfATitleIsLeftToScryfall() {
        assertNull(names.match("Llanowar"))
        assertNull(names.match(""))
    }

    @Test
    fun theDistanceStopsAtItsLimit() {
        assertEquals(1, boundedDistance("kitten", "sitten", 2))
        assertNull(boundedDistance("kitten", "sitting", 2))
    }
}
