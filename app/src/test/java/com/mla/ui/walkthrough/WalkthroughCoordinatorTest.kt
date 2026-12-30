package com.mla.ui.walkthrough

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class WalkthroughCoordinatorTest {

    private lateinit var coordinator: WalkthroughCoordinator

    @Before
    fun setup() {
        coordinator = WalkthroughCoordinator.instance
    }

    @Test
    fun testFreshInstallWalkthroughNotSkippable() {
        coordinator.start(isFreshInstall = true)
        assertTrue(coordinator.isActive)
        assertEquals(WalkthroughStep.STEP_1_PLUGINS_TILE, coordinator.currentStep.value)
        assertFalse("Fresh install walkthrough must not be skippable", coordinator.isSkippable.value)
    }

    @Test
    fun testAppUpdateWalkthroughIsSkippable() {
        coordinator.start(isFreshInstall = false)
        assertTrue(coordinator.isActive)
        assertEquals(WalkthroughStep.STEP_1_PLUGINS_TILE, coordinator.currentStep.value)
        assertTrue("App update walkthrough must be skippable", coordinator.isSkippable.value)
    }

    @Test
    fun testStepProgressionFromPluginsToRepository() {
        coordinator.start(isFreshInstall = true)
        assertEquals(WalkthroughStep.STEP_1_PLUGINS_TILE, coordinator.currentStep.value)

        coordinator.onTargetTapped(WalkthroughStep.STEP_1_PLUGINS_TILE)
        assertEquals(WalkthroughStep.STEP_2_INSTALL_REPO, coordinator.currentStep.value)
    }

    @Test
    fun testStepBackProgression() {
        coordinator.start(isFreshInstall = true)
        coordinator.onTargetTapped(WalkthroughStep.STEP_1_PLUGINS_TILE)
        assertEquals(WalkthroughStep.STEP_2_INSTALL_REPO, coordinator.currentStep.value)

        coordinator.stepBack()
        assertEquals(WalkthroughStep.STEP_1_PLUGINS_TILE, coordinator.currentStep.value)

        // Step back at the root keeps the walkthrough on the first target.
        coordinator.stepBack()
        assertEquals(WalkthroughStep.STEP_1_PLUGINS_TILE, coordinator.currentStep.value)
    }
}
