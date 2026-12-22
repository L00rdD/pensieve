package com.l0rdd.pensieve.presentation

import android.accessibilityservice.AccessibilityService
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.l0rdd.pensieve.PensieveApplication
import com.l0rdd.pensieve.dependency_injector.injectHeartbeats
import com.l0rdd.pensieve.dependency_injector.injectHousekeeping
import com.l0rdd.pensieve.dependency_injector.injectOrders
import com.l0rdd.pensieve.dependency_injector.injectSettingsKey
import com.l0rdd.pensieve.domain.entities.system.SystemScreen
import com.l0rdd.pensieve.domain.usecases.system.OpenSystemScreen
import com.l0rdd.pensieve.presentation.state.heartbeat.Heartbeats
import com.l0rdd.pensieve.presentation.state.memory.Housekeeping
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * The part of Pensieve that lives in every app, Netflix included: an accessibility service, which
 * the system keeps bound as long as it is enabled and starts again should it die.
 *
 * It sees the remote's ⚙ key, which SystemUI only hands to the Google TV home (disabled here), and
 * opens the quick panel on it; while the panel is in front the key reaches it, and closes it. Every
 * other key goes through untouched.
 *
 * It also keeps the hub's heartbeat: on or asleep, and the app whose window came in front. The hub
 * knows the projector is on without a look over adb, and at once rather than at its next look.
 * And it takes the hub's orders, the keys, apps and taps it can do itself as an accessibility
 * service, so the remote works with adb off; each beat turns network debugging back on besides.
 * And it keeps memory free, closing the apps behind as the projector wakes, as an app comes in
 * front, and once nobody has watched anything for a while.
 *
 * Still named after the key it was born for: renamed, the component would no longer be the one
 * enabled in the projector's settings, and the service would stay off until enabled again by hand.
 */
class SettingsKeyService : AccessibilityService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var openSystemScreen: OpenSystemScreen
    private lateinit var heartbeats: Heartbeats
    private lateinit var housekeeping: Housekeeping

    override fun onServiceConnected() {
        val app = (application as PensieveApplication).scope
        openSystemScreen = injectSettingsKey(app)
        if (::heartbeats.isInitialized) return  // bound again: the beats and the orders already run
        heartbeats = injectHeartbeats(app, scope).also { it.start() }
        injectOrders(app, scope, this).start()
        housekeeping = injectHousekeeping(app, scope, packageName).also { it.start() }
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        // the JMGO remote's ⚙ sends KEYCODE_NOTIFICATION; a standard remote sends KEYCODE_SETTINGS
        if (event.keyCode != KeyEvent.KEYCODE_NOTIFICATION && event.keyCode != KeyEvent.KEYCODE_SETTINGS) return false
        if (event.action == KeyEvent.ACTION_UP) scope.launch { runCatching { openSystemScreen(SystemScreen.QUICK_PANEL) } }
        return true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || !::heartbeats.isInitialized) return
        heartbeats.windowOf(event.packageName?.toString())
        housekeeping.windowOf(event.packageName?.toString())
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
