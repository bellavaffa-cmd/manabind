package com.mtgcompanion.app.data

/*
 * The version strip under a scan (ScanCardPanel.kt): the printings the card in hand looks most like,
 * best first, with the one the scanner chose among them — and, when the picture says it could be
 * another card altogether, that card too. Tapping one swaps the row to it.
 *
 * The scanner already works these out for every card it matches by sight (CardRecognizer.recognize:
 * the nearest of the read name's printings, and the nearest over the whole index); this keeps them
 * instead of throwing them away. Pure, so it can be tested (ScanAlternativesTest.kt).
 */

/** One version offered in the strip. [otherCard]: not the name the scanner chose, but another card it looks like. */
data class ScanAlternative(
    val id: String,
    val name: String,
    val set: String,
    val number: String,
    val imageUrl: String?,
    val otherCard: Boolean = false
)

/** How many versions the strip offers, the chosen one included. */
const val STRIP_SIZE = 8

/** Another card is offered only if it looks at least this nearly as much like the card as the chosen name's best printing. */
const val OTHER_CARD_WITHIN = 0.10f

/** How many other cards the strip offers at most. */
const val OTHER_CARDS = 2

/**
 * Scryfall's picture of a printing, by its id: the small image on Scryfall's card image server,
 * front or back ([face] 1). No lookup needed, so the strip shows at once.
 */
fun scryfallSmallImage(id: String, face: Int = 0): String? {
    if (id.length < 2) return null
    return "https://cards.scryfall.io/small/${if (face == 1) "back" else "front"}/${id[0]}/${id[1]}/$id.jpg"
}

/**
 * The strip for a card the scanner showed as [shownId] named [shownName], from what the index made of
 * it: [named] (the nearest of that name's printings, best first) and [anywhere] (the nearest over the
 * whole index). The shown printing comes first, then the name's other printings by likeness, then up
 * to [OTHER_CARDS] other cards that look nearly as much like it. One entry per printing.
 */
fun scanAlternatives(
    shownId: String,
    shownName: String,
    shown: ScanAlternative?,
    named: List<IndexMatch>,
    anywhere: List<IndexMatch>
): List<ScanAlternative> {
    val out = LinkedHashMap<String, ScanAlternative>()
    if (shown != null) out[shownId] = shown
    else named.firstOrNull { it.entry.id == shownId }?.let { out[shownId] = alternativeOf(it.entry, false) }
    for (m in named) {
        if (out.size >= STRIP_SIZE) break
        if (m.entry.id !in out) out[m.entry.id] = alternativeOf(m.entry, otherCard = !sameCard(m.entry.name, shownName))
    }
    val bar = (named.firstOrNull()?.score ?: anywhere.firstOrNull()?.score ?: return out.values.toList()) - OTHER_CARD_WITHIN
    var others = 0
    val namesTaken = mutableSetOf<String>()
    for (m in anywhere) {
        if (others >= OTHER_CARDS || out.size >= STRIP_SIZE + OTHER_CARDS) break
        if (m.score < bar || sameCard(m.entry.name, shownName)) continue
        val key = m.entry.name.lowercase()
        if (key in namesTaken || m.entry.id in out) continue
        namesTaken += key
        out[m.entry.id] = alternativeOf(m.entry, otherCard = true)
        others++
    }
    return out.values.toList()
}

private fun alternativeOf(e: IndexEntry, otherCard: Boolean) =
    ScanAlternative(e.id, e.name, e.set, e.number, scryfallSmallImage(e.id, e.face), otherCard)
