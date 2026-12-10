package com.mtgcompanion.app.data

import com.mtgcompanion.app.data.AutoLight.Action
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanLightTest {

    private val dark = LightReading(30f, 0f)
    private val fine = LightReading(130f, 0f)
    private val glary = LightReading(160f, 0.10f)

    @Test
    fun theTorchComesOnOnlyOnceTheCardHasStayedDark() {
        val light = AutoLight()
        assertEquals(Action.NONE, light.onLook(dark, 0, torchOn = false, hasTorch = true))
        assertEquals(Action.NONE, light.onLook(dark, 600, torchOn = false, hasTorch = true))
        assertEquals(Action.TORCH_ON, light.onLook(dark, 1300, torchOn = false, hasTorch = true))
        assertTrue(light.torchIsAuto)
    }

    @Test
    fun aMomentOfDarkIsNotEnough() {
        val light = AutoLight()
        light.onLook(dark, 0, false, true)
        light.onLook(fine, 700, false, true)
        assertEquals(Action.NONE, light.onLook(dark, 1300, false, true))
    }

    @Test
    fun withoutATorchItSaysSoInstead() {
        val light = AutoLight()
        light.onLook(dark, 0, false, hasTorch = false)
        assertEquals(Action.DARK_HINT, light.onLook(dark, 1300, false, hasTorch = false))
    }

    @Test
    fun theTorchGoesOffAgainWhenItCausesGlareAndRests() {
        val light = AutoLight()
        light.onLook(dark, 0, false, true)
        light.onLook(dark, 1300, false, true)
        light.onLook(glary, 1500, torchOn = true, hasTorch = true)
        assertEquals(Action.TORCH_OFF, light.onLook(glary, 2500, torchOn = true, hasTorch = true))
        // Dark again, but resting: no torch, a hint.
        light.onLook(dark, 3000, false, true)
        assertEquals(Action.DARK_HINT, light.onLook(dark, 4300, false, true))
    }

    @Test
    fun glareWithoutTheAutoTorchGetsAHintNowAndThen() {
        val light = AutoLight()
        light.onLook(glary, 0, false, true)
        assertEquals(Action.GLARE_HINT, light.onLook(glary, 1000, false, true))
        assertEquals(Action.NONE, light.onLook(glary, 2000, false, true))
    }

    @Test
    fun onceThePersonChoosesTheTorchIsTheirs() {
        val light = AutoLight()
        light.personToggled()
        light.onLook(dark, 0, false, true)
        assertEquals(Action.DARK_HINT, light.onLook(dark, 1300, false, true))
    }

    @Test
    fun blownWhitePixelsCountAsGlare() {
        val px = IntArray(100) { if (it < 10) 0xFFFFFFFF.toInt() else 0xFF404040.toInt() }
        val r = lightOf(px)
        assertEquals(0.10f, r.glare, 0.001f)
        assertTrue(r.brightness < 100f)
    }
}
