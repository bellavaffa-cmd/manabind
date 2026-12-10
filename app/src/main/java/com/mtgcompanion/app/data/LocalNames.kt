package com.mtgcompanion.app.data

/*
 * The scanner's name lookup on the phone: the title the camera read, matched against every card name
 * in the card index (CardIndex.kt) instead of asking Scryfall's fuzzy search over the network, which
 * Scryfall asks apps to space at least half a second apart. Strict on purpose: the same rule as
 * confirmRead (ScanConfirm.kt) — the whole name, or a long one a letter or two off — and only when one
 * name is clearly closest. Anything less (a half-read title, a Universes Beyond card's flavour name,
 * two names equally near) returns null, and the scanner asks Scryfall as before.
 *
 * Pure, so it can be tested (LocalNamesTest.kt).
 */
class LocalNames(names: Iterable<String>) {

    private class Name(val full: String, val key: String)

    /** Each card's letters (either face's, for a double-faced card) to its full name. */
    private val exact = HashMap<String, String>()
    /** The same, by length, for the near matches. */
    private val byLength = HashMap<Int, MutableList<Name>>()

    init {
        for (full in names) {
            for (face in (listOf(full) + full.split(" // ")).distinct()) {
                val key = nameLetters(face)
                if (key.isEmpty()) continue
                // Two different cards spelled alike to the letter: neither can be told by its title.
                val had = exact[key]
                exact[key] = if (had == null || had == full) full else AMBIGUOUS
                byLength.getOrPut(key.length) { mutableListOf() } += Name(full, key)
            }
        }
    }

    /** Whether [title] is a card's whole name, letter for letter (either face's): one sharp read of it is enough. */
    fun isExact(title: String): Boolean = exact[nameLetters(title)]?.let { it != AMBIGUOUS } == true

    /** Whether [title] is a card's name to the phone at all — exactly or a letter or two off. */
    fun knows(title: String): Boolean = match(title) != null

    /** The card named [title], as read by the camera — or null when the phone can't say for sure. */
    fun match(title: String): String? {
        val read = nameLetters(title)
        if (read.isEmpty()) return null
        exact[read]?.let { return it.takeIf { n -> n != AMBIGUOUS } }
        // A letter or two misread across a full-length name (not a short one: one letter off in
        // three is a different word).
        if (read.length <= SHORT_NAME) return null
        var best: String? = null
        var bestDistance = Int.MAX_VALUE
        var tied = false
        for (len in read.length - 2..read.length + 2) {
            for (n in byLength[len].orEmpty()) {
                if (n.key.length <= SHORT_NAME) continue
                val limit = maxOf(1, n.key.length / 8)
                val d = boundedDistance(read, n.key, limit) ?: continue
                when {
                    d < bestDistance -> { best = n.full; bestDistance = d; tied = false }
                    d == bestDistance && n.full != best -> tied = true
                }
            }
        }
        return if (tied) null else best
    }

    private companion object {
        const val AMBIGUOUS = "\u0000"
    }
}

private fun nameLetters(s: String) = s.lowercase().filter { it.isLetterOrDigit() }

/** The edit distance between [a] and [b] when it's at most [limit], else null. */
internal fun boundedDistance(a: String, b: String, limit: Int): Int? {
    if (kotlin.math.abs(a.length - b.length) > limit) return null
    var previous = IntArray(b.length + 1) { it }
    for (i in 1..a.length) {
        val current = IntArray(b.length + 1)
        current[0] = i
        var rowMin = current[0]
        for (j in 1..b.length) {
            val cost = if (a[i - 1] == b[j - 1]) 0 else 1
            current[j] = minOf(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + cost)
            if (current[j] < rowMin) rowMin = current[j]
        }
        if (rowMin > limit) return null
        previous = current
    }
    return previous[b.length].takeIf { it <= limit }
}
