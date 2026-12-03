package com.nightdim.app

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import kotlin.math.roundToInt

/**
 * Draws one full-screen, see-through black layer on top of everything
 * (status bar, nav bar and notification shade included). Touches pass
 * straight through it. The system keeps this service alive and restarts it
 * after a reboot, so no foreground notification is needed.
 */
class DimAccessibilityService : AccessibilityService() {

    private var windowManager: WindowManager? = null
    private var overlay: View? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        refresh()
        DimTileService.requestRefresh(this)
    }

    // We never look at the screen content, so these do nothing.
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        removeOverlay()
        instance = null
        DimTileService.requestRefresh(this)
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        removeOverlay()
        instance = null
        super.onDestroy()
    }

    /** Re-reads the saved settings and shows, updates or hides the layer. */
    fun refresh() {
        if (Prefs.enabled(this)) showOrUpdateOverlay() else removeOverlay()
    }

    private fun showOrUpdateOverlay() {
        val manager = windowManager ?: return
        val alpha = (Prefs.dim(this) / 100f * 255f).roundToInt().coerceIn(0, 255)
        val color = Color.argb(alpha, 0, 0, 0)

        val existing = overlay
        if (existing != null) {
            existing.setBackgroundColor(color)
            return
        }

        val view = View(this)
        view.setBackgroundColor(color)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        // Also cover the camera cut-out area.
        if (Build.VERSION.SDK_INT >= 30) {
            params.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        } else if (Build.VERSION.SDK_INT >= 28) {
            params.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }

        try {
            manager.addView(view, params)
            overlay = view
        } catch (e: Exception) {
            Log.e(TAG, "Could not add dim overlay", e)
        }
    }

    private fun removeOverlay() {
        val view = overlay ?: return
        try {
            windowManager?.removeView(view)
        } catch (e: Exception) {
            Log.w(TAG, "Could not remove dim overlay", e)
        }
        overlay = null
    }

    companion object {
        private const val TAG = "NightDim"

        /** Non-null only while the accessibility service is switched on. */
        @Volatile
        var instance: DimAccessibilityService? = null
    }
}
