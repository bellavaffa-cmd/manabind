package com.mtgcompanion.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The title, the look and the small print voting on which card is held, and the same-card check. */
class CardVoteTest {

    @Test
    fun theLookAndTheSmallPrintOutvoteTheTitle() {
        assertEquals("Shock", cardVote("Shack", exactTitle = true, lookName = "Shock", printedName = "Shock"))
    }

    @Test
    fun theSmallPrintBackingTheTitleKeepsIt() {
        assertEquals("Opt", cardVote("Opt", exactTitle = false, lookName = "Ponder", printedName = "Opt"))
    }

    @Test
    fun aTitleReadLetterForLetterStandsAgainstTheLookAlone() {
        assertEquals("Opt", cardVote("Opt", exactTitle = true, lookName = "Ponder", printedName = null))
    }

    @Test
    fun aNearTitleGivesWayToTheLook() {
        assertEquals("Llanowar Visionary", cardVote("Llanowar Elves", exactTitle = false, lookName = "Llanowar Visionary", printedName = null))
    }

    @Test
    fun anotherCardSharingTheFirstLettersIsNotTheSameCard() {
        assertFalse(sameCardRead("Llanowar Visionary", "Llanowar Elves"))
        assertTrue(sameCardRead("Llanowar Elve", "Llanowar Elves"))
        assertTrue(sameCardRead("Llanowar Elvez", "Llanowar Elves"))
        assertTrue(sameCardRead("Insectile Aberration", "Delver of Secrets // Insectile Aberration"))
    }

    @Test
    fun anExactSharpTitleNeedsOneRead() {
        assertEquals(1, readsNeeded(3, exactName = true, nearName = false, sharpEnough = true))
        assertEquals(2, readsNeeded(3, exactName = true, nearName = false, sharpEnough = false))
        assertEquals(2, readsNeeded(3, exactName = false, nearName = true, sharpEnough = true))
        assertEquals(3, readsNeeded(3, exactName = false, nearName = false, sharpEnough = true))
    }
}
