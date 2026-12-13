package com.mtgcompanion.app.data

import com.mtgcompanion.app.network.scryfall.ScryfallCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class RuleFilingTest {

    private fun holdsColour(c: String): Map<String, Any?> = mapOf("basic" to mapOf("type" to "", "text" to "", "colors" to listOf(c), "rarities" to emptyList<String>()))

    // Blue box: blue cards, in sections by card type. Red box: red cards. Nothing holds colourless lands.
    private val blue = StoragePlace("blue", "Blue box", PlaceKind.BOX.name, null, null, null, null, null, 1,
        holds = holdsColour("U"), sectionsBy = SplitLevel("TYPE"), sortBy = listOf("NAME"))
    private val red = StoragePlace("red", "Red box", PlaceKind.BOX.name, null, null, null, null, null, 2, holds = holdsColour("R"), sortBy = listOf("NAME"))

    private fun facts(name: String, colour: String?, type: String) =
        CardFacts(name, colors = listOfNotNull(colour), typeLine = type, set = "m21", colorIdentity = listOfNotNull(colour), rarity = "common")
    private val counterspell = ruleCardOfFacts(facts("Counterspell", "U", "Instant"))
    private val bolt = ruleCardOfFacts(facts("Lightning Bolt", "R", "Instant"))
    private val forest = ruleCardOfFacts(facts("Forest", null, "Basic Land — Forest"))

    private fun entry(id: String, quantity: Int, foil: Int = 0, places: List<CopyPlace>? = null, userTags: List<String> = emptyList()) =
        CollectionEntry(id, id, null, quantity = quantity, foilQuantity = foil, userTags = userTags, places = places)

    private fun library(entries: List<CollectionEntry>, places: List<StoragePlace> = listOf(blue, red)) =
        listOf(Collection(UNSORTED_COLLECTION_ID, UNSORTED_COLLECTION_NAME, entries, createdAt = 0, type = CollectionType.OWNED.name, storagePlaces = places))

    private fun linesOf(cols: List<Collection>, id: String) = cols[0].entries.first { it.scryfallId == id }.places.orEmpty()

    @Test
    fun eachCardGoesWhereTheRulesSayWithItsSectionAndTheRestWaits() {
        val cols = library(listOf(entry("cs", 2, foil = 1), entry("bolt", 1), entry("forest", 3)))
        val (out, summary) = fileByRules(cols, listOf(
            RuleFiling(UNSORTED_COLLECTION_ID, "cs", 2, 1, counterspell),
            RuleFiling(UNSORTED_COLLECTION_ID, "bolt", 1, 0, bolt),
            RuleFiling(UNSORTED_COLLECTION_ID, "forest", 3, 0, forest)
        ))
        assertEquals(mapOf("blue" to 3, "red" to 1), summary.placed)
        assertEquals(3, summary.unfit)
        assertEquals(listOf(false to 2, true to 1), linesOf(out, "cs").map { it.isFoil to it.qty }.sortedBy { it.first })
        assertTrue(linesOf(out, "cs").all { it.placeId == "blue" && it.section == "Instants" })
        assertEquals(listOf("red"), linesOf(out, "bolt").map { it.placeId })
        assertTrue(linesOf(out, "forest").isEmpty())
    }

    @Test
    fun onlyCopiesWithNoLocationAreFiledAndOneThatsFullStillTakesThem() {
        val small = blue.copy(capacity = 1)
        val cols = library(listOf(entry("cs", 3, places = listOf(CopyPlace("red", 1, null, null, null, null)))), listOf(small, red))
        val (out, summary) = fileByRules(cols, listOf(RuleFiling(UNSORTED_COLLECTION_ID, "cs", 3, 0, counterspell)))
        // One was in the red box already: it stays, and only the other two go to blue.
        assertEquals(mapOf("blue" to 2), summary.placed)
        assertEquals(listOf("red" to 1, "blue" to 2), linesOf(out, "cs").map { it.placeId to it.qty })
        assertEquals(listOf("blue"), summary.overSize)
    }

    @Test
    fun noLocationsOrNothingToFileChangesNothing() {
        val cols = library(listOf(entry("cs", 1)), emptyList())
        val (out, summary) = fileByRules(cols, listOf(RuleFiling(UNSORTED_COLLECTION_ID, "cs", 1, 0, counterspell)))
        assertSame(cols, out)
        assertEquals(1, summary.unfit)
        val none = library(listOf(entry("cs", 1)))
        assertSame(none, fileByRules(none, emptyList()).first)
    }

    @Test
    fun anImportLeavesToTheRulesTheValuesMatchedToThemAndBlankRows() {
        fun card(id: String) = ScryfallCard(id = id, name = id)
        val cards = listOf(
            // 4 copies: 2 said "Box A" (matched to the rules), 1 said "Binder" (matched to a location), 1 no location.
            ImportedCard(card("a"), 4, 0, locations = listOf(ImportedLocation("Box A", 2, false), ImportedLocation("Binder", 1, false))),
            // No location column at all.
            ImportedCard(card("b"), 1, 2)
        )
        val rule = { c: ImportedCard, _: Boolean -> RuleCard(CardFacts(c.card.name)) }
        val targets = mapOf("box a" to PlaceTarget.ByRule, "binder" to PlaceTarget.Existing("x"), "" to PlaceTarget.ByRule)
        assertEquals(
            listOf(Triple("a", 3, 0), Triple("b", 1, 2)),
            importFilings("c", cards, targets, rule).map { Triple(it.scryfallId, it.plain, it.foil) }
        )
        // Blank rows left with no location: only what was matched to the rules.
        assertEquals(listOf(Triple("a", 2, 0)), importFilings("c", cards, targets - "", rule).map { Triple(it.scryfallId, it.plain, it.foil) })
        assertTrue(importFilings("c", cards, emptyMap(), rule).isEmpty())
    }

    @Test
    fun copiesWithNoLocationLeaveOutLentOnesAndCardsWithoutData() {
        val cols = library(listOf(
            entry("cs", 2, places = listOf(CopyPlace("blue", 1, null, null, null, null))),
            entry("bolt", 1, userTags = listOf("lent to Sam")),
            entry("forest", 2)
        ))
        val filings = unplacedFilings(cols, emptyList()) { e -> if (e.scryfallId == "forest") null else counterspell }
        assertEquals(listOf(Triple("cs", 1, 0)), filings.map { Triple(it.scryfallId, it.plain, it.foil) })
    }

    @Test
    fun blankRowsGoByTheRulesOnceThereAreLocations() {
        val counts = listOf(LocationCount("Box A", 2), LocationCount("", 3))
        assertEquals(PlaceTarget.ByRule, suggestTargets(counts, listOf(blue))[""])
        assertEquals(PlaceTarget.None, suggestTargets(counts, emptyList())[""])
        assertNull(suggestTargets(emptyList(), listOf(blue))[""])
    }
}
