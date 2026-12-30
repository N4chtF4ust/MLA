package com.mla.ui.player

import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.drawable.ColorDrawable
import android.view.View
import android.view.WindowManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class PlayerWindowRestoreTest {

    @Test
    fun `resolveRestoredOrientation clears forced landscape locks and preserves non-landscape values`() {
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,
            resolveRestoredOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE)
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,
            resolveRestoredOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,
            resolveRestoredOrientation(ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE)
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,
            resolveRestoredOrientation(ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE)
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,
            resolveRestoredOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED)
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
            resolveRestoredOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
        )
    }

    @Test
    @Suppress("DEPRECATION")
    fun `restorePlayerWindowState keeps edge-to-edge enabled and restores window state`() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        val window = activity.window
        val originalBg = ColorDrawable(0xFF0A0C0F.toInt())
        window.setBackgroundDrawable(originalBg)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        val originalBehavior = controller.systemBarsBehavior
        val originalCutoutMode = window.attributes.layoutInDisplayCutoutMode

        val snapshot = PlayerWindowSnapshot(
            orientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE,
            cutoutMode = originalCutoutMode,
            systemBarsBehavior = originalBehavior,
            windowBackground = originalBg
        )

        // Simulate entering immersive landscape player mode
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.attributes = window.attributes.apply {
            screenBrightness = 0.8f
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        window.setBackgroundDrawable(ColorDrawable(android.graphics.Color.BLACK))
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        restorePlayerWindowState(activity, snapshot)

        assertEquals(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED, activity.requestedOrientation)
        assertEquals(0, window.attributes.flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        assertEquals(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE, window.attributes.screenBrightness, 0f)
        assertEquals(originalCutoutMode, window.attributes.layoutInDisplayCutoutMode)
        assertSame(originalBg, window.decorView.background)
        assertEquals(originalBehavior, controller.systemBarsBehavior)

        // Verify decorFitsSystemWindows remains false (edge-to-edge layout flags preserved on API 29)
        val vis = window.decorView.systemUiVisibility
        assertFalse(
            "Expected edge-to-edge LAYOUT_STABLE flag to remain set after exiting player",
            (vis and View.SYSTEM_UI_FLAG_LAYOUT_STABLE) == 0
        )
        assertFalse(
            "Expected edge-to-edge LAYOUT_HIDE_NAVIGATION flag to remain set after exiting player",
            (vis and View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION) == 0
        )
        assertFalse(
            "Expected edge-to-edge LAYOUT_FULLSCREEN flag to remain set after exiting player",
            (vis and View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN) == 0
        )
    }
}
