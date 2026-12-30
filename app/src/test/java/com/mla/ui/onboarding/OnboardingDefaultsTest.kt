package com.mla.ui.onboarding

import com.mla.data.preferences.CardScaleMode
import com.mla.data.preferences.GlassStyle
import org.junit.Assert.assertEquals
import org.junit.Test

class OnboardingDefaultsTest {

    @Test
    fun `onboarding flow defines 4 steps and expected quality options`() {
        assertEquals(4, OnboardingDefaults.TOTAL_STEPS)
        assertEquals(listOf("Auto", "4K", "1080p", "720p"), OnboardingDefaults.QUALITY_OPTIONS)
    }

    @Test
    fun `normalizeQuality preserves supported options and falls back to Auto`() {
        assertEquals("Auto", OnboardingDefaults.normalizeQuality(null))
        assertEquals("Auto", OnboardingDefaults.normalizeQuality(""))
        assertEquals("Auto", OnboardingDefaults.normalizeQuality("480p"))
        assertEquals("4K", OnboardingDefaults.normalizeQuality("4K"))
        assertEquals("1080p", OnboardingDefaults.normalizeQuality(" 1080p "))
        assertEquals("720p", OnboardingDefaults.normalizeQuality("720p"))
    }

    @Test
    fun `glass style and card scale defaults match look and feel controls`() {
        assertEquals(GlassStyle.FROSTED, GlassStyle.fromId(null))
        assertEquals(GlassStyle.FROSTED, GlassStyle.fromId(GlassStyle.FROSTED.id))
        assertEquals(setOf(GlassStyle.LIQUID, GlassStyle.FROSTED), GlassStyle.entries.toSet())
        assertEquals(CardScaleMode.BALANCED, CardScaleMode.fromId(null))
    }
}
