package com.mtgcompanion.app.data

/*
 * The scanner and the light: the torch turned on by itself when the card stays too dark to read, and
 * a word when glare sits on the card. Decided here from what the camera sees a few times a second
 * (ScanViewModel.cardLook measures it); ScanScreen does what it says. Pure, so it can be tested
 * (ScanLightTest.kt).
 */

/** How the card in the guide is lit: its mean brightness (0–255) and the share of it blown out white. */
data class LightReading(val brightness: Float, val glare: Float)

/** Measures [px] (ARGB pixels of the guide), skipping pixels to look at about [samples] of them. */
fun lightOf(px: IntArray, samples: Int = 4000): LightReading {
    if (px.isEmpty()) return LightReading(128f, 0f)
    val step = maxOf(1, px.size / samples)
    var sum = 0L
    var blown = 0
    var n = 0
    var i = 0
    while (i < px.size) {
        val p = px[i]
        val r = (p shr 16) and 0xFF
        val g = (p shr 8) and 0xFF
        val b = p and 0xFF
        sum += (r * 299 + g * 587 + b * 114) / 1000
        if (r >= GLARE_LEVEL && g >= GLARE_LEVEL && b >= GLARE_LEVEL) blown++
        n++
        i += step
    }
    return LightReading(sum.toFloat() / n, blown.toFloat() / n)
}

/** A pixel this bright in every channel is glare: nothing printed on a card is that white. */
const val GLARE_LEVEL = 245

/**
 * What to do about the light, look by look. The torch comes on by itself once the card has been too
 * dark for a while; if it then puts glare on the card, it goes off again and stays off for a time.
 * Once the person turns the light on or off themselves, that's left alone for the rest of the scan.
 */
class AutoLight(
    private val darkBelow: Float = DARK_BELOW,
    private val darkForMs: Long = DARK_FOR_MS,
    private val glareAbove: Float = GLARE_ABOVE,
    private val glareForMs: Long = GLARE_FOR_MS,
    private val hintEveryMs: Long = HINT_EVERY_MS,
    private val restAfterGlareMs: Long = REST_AFTER_GLARE_MS
) {
    enum class Action { NONE, TORCH_ON, TORCH_OFF, GLARE_HINT, DARK_HINT }

    private var darkSince = -1L
    private var glareSince = -1L
    private var lastHint = Long.MIN_VALUE / 2
    private var autoOn = false
    private var restUntil = Long.MIN_VALUE / 2
    private var personChose = false

    /** The person turned the light on or off: from now on that's theirs to decide. */
    fun personToggled() {
        personChose = true
        autoOn = false
    }

    /** Whether the torch is on because this turned it on. */
    val torchIsAuto: Boolean get() = autoOn

    /**
     * One look at the card: [light] as measured, at [now] (ms), with the torch [torchOn] or not and
     * the phone having one at all ([hasTorch]).
     */
    fun onLook(light: LightReading, now: Long, torchOn: Boolean, hasTorch: Boolean): Action {
        // Glare first: a card under glare reads badly however bright it is.
        if (light.glare > glareAbove) {
            if (glareSince < 0) glareSince = now
        } else {
            glareSince = -1
        }
        if (glareSince >= 0 && now - glareSince >= glareForMs) {
            glareSince = now
            if (autoOn && torchOn) {
                autoOn = false
                restUntil = now + restAfterGlareMs
                return Action.TORCH_OFF
            }
            if (now - lastHint >= hintEveryMs) {
                lastHint = now
                return Action.GLARE_HINT
            }
            return Action.NONE
        }
        if (light.brightness < darkBelow && !torchOn) {
            if (darkSince < 0) darkSince = now
        } else {
            darkSince = -1
        }
        if (darkSince >= 0 && now - darkSince >= darkForMs) {
            darkSince = now
            if (hasTorch && !personChose && now >= restUntil) {
                autoOn = true
                return Action.TORCH_ON
            }
            if (now - lastHint >= hintEveryMs) {
                lastHint = now
                return Action.DARK_HINT
            }
        }
        return Action.NONE
    }

    companion object {
        /** Mean brightness under which the title reads poorly (measured on a 0–255 scale). */
        const val DARK_BELOW = 60f
        const val DARK_FOR_MS = 1200L
        /** Share of the guide blown white that means glare, not a white border. */
        const val GLARE_ABOVE = 0.04f
        const val GLARE_FOR_MS = 900L
        const val HINT_EVERY_MS = 6000L
        const val REST_AFTER_GLARE_MS = 20_000L
    }
}
