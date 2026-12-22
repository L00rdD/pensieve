package com.l0rdd.pensieve.presentation.state.memory

import com.l0rdd.pensieve.domain.entities.apps.AppId
import com.l0rdd.pensieve.domain.entities.projector.Wakefulness
import com.l0rdd.pensieve.domain.usecases.NoParam
import com.l0rdd.pensieve.domain.usecases.apps.CloseAppsBehind
import com.l0rdd.pensieve.domain.usecases.projector.ObserveWakefulness
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Keeps memory free on a projector with 2 GB: short of it, Android kills the process that drives
 * the light, and the picture is gone until a restart. The apps behind are closed
 *  - as the projector wakes up, the app in front spared;
 *  - as an app comes in front, all the others;
 *  - once the home screen ([homePackage]) or the screensaver has been in front for [idleMs], all
 *    of them, once until something else comes in front.
 * One closing at a time, in order; one that fails is forgotten, the next one closes as much.
 */
class Housekeeping(
    private val scope: CoroutineScope,
    private val observeWakefulness: ObserveWakefulness,
    private val closeAppsBehind: CloseAppsBehind,
    private val homePackage: String,
    private val idleMs: Long = IDLE_MS,
    private val notApps: Set<String> = NOT_APPS,
) {
    private var wakefulness: Wakefulness? = null
    private var inFront: String? = null
    private var idle: Job? = null
    private val closings = Channel<AppId?>(Channel.UNLIMITED)

    fun start() {
        scope.launch { for (spared in closings) runCatching { closeAppsBehind(spared) } }
        scope.launch { observeWakefulness(NoParam).collect(::wakefulnessOf) }
    }

    /** A window of [packageName] came in front. The system's own panels are no app: nothing new. */
    fun windowOf(packageName: String?) {
        if (packageName == null || packageName in notApps || packageName == inFront) return
        inFront = packageName
        if (packageName != homePackage) closings.trySend(AppId(packageName))
        watchIdle()
    }

    private fun wakefulnessOf(now: Wakefulness) {
        val wokeUp = wakefulness == Wakefulness.ASLEEP && now != Wakefulness.ASLEEP
        wakefulness = now
        if (wokeUp) closings.trySend(inFront?.takeUnless { it == homePackage }?.let(::AppId))
        watchIdle()
    }

    /** Counts [idleMs] from when nobody watches anything; anything else in front, the count stops. */
    private fun watchIdle() {
        val unwatched = wakefulness == Wakefulness.DREAMING || (wakefulness == Wakefulness.AWAKE && inFront == homePackage)
        if (!unwatched) {
            idle?.cancel()
            idle = null
        } else if (idle == null) {
            idle = scope.launch { delay(idleMs); closings.send(null) }
        }
    }

    private companion object {
        const val IDLE_MS = 10 * 60_000L
        val NOT_APPS = setOf("com.android.systemui")
    }
}
