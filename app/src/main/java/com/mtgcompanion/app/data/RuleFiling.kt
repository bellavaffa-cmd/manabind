package com.mtgcompanion.app.data

/*
 * Filing copies by the locations' rules, without scanning them: what an import does with the rows it
 * was told to "Sort by my rules", and what the Storage tab's "Sort them by my rules" does with every
 * copy that has no location yet. Each card goes where Put away's "the location whose rules fit" would
 * send it — the first location in rule order whose rules it fits (StorageRules.kt placeFor), and the
 * section and spot inside it (suggestSpot). A location that's full still takes it; the summary says
 * which ones went over their size. Copies no location fits stay with no location.
 *
 * Pure, so it can be tested. Mirrors the web app's src/collection/ruleFiling.ts rule for rule, with
 * the same tests (RuleFilingTest.kt ↔ tests/collection/ruleFiling.test.ts).
 */

/** Copies of one card in [collectionId] to file: [plain] and [foil] of them, judged as [card]. */
data class RuleFiling(val collectionId: String, val scryfallId: String, val plain: Int, val foil: Int, val card: RuleCard)

/** What filing did: copies given a location, by location id; copies no location fits; locations now over their size. */
data class FiledSummary(val placed: Map<String, Int>, val unfit: Int, val overSize: List<String>) {
    val placedCopies: Int get() = placed.values.sum()
}

/**
 * [collections] with [filings]' copies given the location their rules pick, each only up to the copies
 * of its entry with no location (plain and foil apart). [toUsd]: a price in the user's money in dollars,
 * for rules on price.
 */
fun fileByRules(
    collections: List<Collection>,
    filings: List<RuleFiling>,
    toUsd: (Double) -> Double = { it }
): Pair<List<Collection>, FiledSummary> {
    val places = placesOf(collections)
    if (places.isEmpty() || filings.isEmpty()) return collections to FiledSummary(emptyMap(), filings.sumOf { it.plain + it.foil }, emptyList())
    var out = collections
    val placed = LinkedHashMap<String, Int>()
    var unfit = 0
    for (f in filings) for ((foil, want) in listOf(false to f.plain, true to f.foil)) {
        if (want <= 0) continue
        val c = out.firstOrNull { it.id == f.collectionId }
        val entry = c?.entries?.firstOrNull { it.scryfallId == f.scryfallId }
        if (c == null || entry == null) { unfit += want; continue }
        val free = unplacedCopies(entry).let { if (foil) it.second else it.first }
        val n = minOf(want, free)
        if (n <= 0) continue
        val card = f.card.copy(facts = f.card.facts.copy(foil = foil))
        val best = bestPlaceByRule(places, card.facts, out, card, toUsd = toUsd)
        if (best == null) { unfit += n; continue }
        val (next, moved) = placeCopies(entry, best.first, n, foil)
        out = out.map { col -> if (col.id != c.id) col else col.copy(entries = col.entries.map { if (it.scryfallId == f.scryfallId) next else it }) }
        placed[best.second.id] = (placed[best.second.id] ?: 0) + moved
        unfit += n - moved
    }
    val over = placed.keys.mapNotNull { id -> places.firstOrNull { it.id == id } }.filter { p ->
        spaceOf(p, out)?.let { it.used > it.size } == true
    }.map { it.id }
    return out to FiledSummary(placed, unfit, over)
}

/**
 * The copies an import leaves to the rules: those of a location value matched to [PlaceTarget.ByRule],
 * and — when the blank value ("") is — every copy the file gave no location (no column, or a blank cell).
 */
fun importFilings(collectionId: String, cards: List<ImportedCard>, targets: Map<String, PlaceTarget>, ruleCard: (ImportedCard, Boolean) -> RuleCard): List<RuleFiling> {
    val blankByRule = targets[""] == PlaceTarget.ByRule
    return cards.mapNotNull { c ->
        var plain = 0
        var foil = 0
        var saidPlain = 0
        var saidFoil = 0
        for (l in c.locations) {
            val key = locationKey(l.value)
            if (key.isNotEmpty()) { if (l.foil) saidFoil += l.qty else saidPlain += l.qty }
            if (key.isNotEmpty() && targets[key] == PlaceTarget.ByRule) { if (l.foil) foil += l.qty else plain += l.qty }
        }
        if (blankByRule) {
            plain += maxOf(0, c.quantity - saidPlain)
            foil += maxOf(0, c.foilQuantity - saidFoil)
        }
        if (plain + foil == 0) null else RuleFiling(collectionId, c.card.id, plain, foil, ruleCard(c, false))
    }
}

/**
 * Every copy with no location yet, in binders the user owns, as filings — less copies out on loan, and
 * none of an entry tagged "lent …". [ruleCard] null: its data isn't here, so it's left as it is.
 */
fun unplacedFilings(collections: List<Collection>, decks: List<Deck>, ruleCard: (CollectionEntry) -> RuleCard?): List<RuleFiling> {
    val lent = lentByEntry(lentCopies(collections, decks))
    return collections.filter { it.kind != CollectionType.WISHLIST }.flatMap { c ->
        c.entries.mapNotNull { e ->
            if (lentTag(e) != null) return@mapNotNull null
            val (plain, foil) = unplacedCopies(e)
            val (lentPlain, lentFoil) = lentOf(lent, c.id, e)
            val p = maxOf(0, plain - lentPlain)
            val f = maxOf(0, foil - lentFoil)
            if (p + f == 0) return@mapNotNull null
            val card = ruleCard(e) ?: return@mapNotNull null
            RuleFiling(c.id, e.scryfallId, p, f, card)
        }
    }
}
