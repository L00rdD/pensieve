package com.l0rdd.pensieve.data.datasources

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Build
import com.l0rdd.pensieve.data.datasources.AccessibilityActionsDataSource.Action

/**
 * [AccessibilityActionsDataSource] on a bound accessibility service. The arrows and select came to
 * accessibility with Android 13: before, the service has none of them. Play/pause is the headset
 * hook key, which the media session in front takes as such.
 */
class ServiceAccessibilityActionsDataSource(private val service: AccessibilityService) : AccessibilityActionsDataSource {
    private val globalActions: Map<Action, Int> = buildMap {
        put(Action.HOME, AccessibilityService.GLOBAL_ACTION_HOME)
        put(Action.BACK, AccessibilityService.GLOBAL_ACTION_BACK)
        put(Action.PLAY_PAUSE, AccessibilityService.GLOBAL_ACTION_KEYCODE_HEADSETHOOK)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            put(Action.DPAD_UP, AccessibilityService.GLOBAL_ACTION_DPAD_UP)
            put(Action.DPAD_DOWN, AccessibilityService.GLOBAL_ACTION_DPAD_DOWN)
            put(Action.DPAD_LEFT, AccessibilityService.GLOBAL_ACTION_DPAD_LEFT)
            put(Action.DPAD_RIGHT, AccessibilityService.GLOBAL_ACTION_DPAD_RIGHT)
            put(Action.DPAD_CENTER, AccessibilityService.GLOBAL_ACTION_DPAD_CENTER)
        }
    }

    override fun perform(action: Action): Boolean = globalActions[action]?.let(service::performGlobalAction) ?: false

    override fun tap(x: Float, y: Float): Boolean {
        val metrics = service.resources.displayMetrics
        val path = Path().apply { moveTo(x * (metrics.widthPixels - 1), y * (metrics.heightPixels - 1)) }
        val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, TAP_MS)).build()
        return service.dispatchGesture(gesture, null, null)
    }

    private companion object {
        const val TAP_MS = 50L
    }
}
