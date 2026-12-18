package com.l0rdd.pensieve.presentation.state.heartbeat

import com.l0rdd.pensieve.domain.entities.apps.AppId
import com.l0rdd.pensieve.domain.entities.projector.Heartbeat
import com.l0rdd.pensieve.domain.entities.projector.Wakefulness
import com.l0rdd.pensieve.domain.usecases.NoParam
import com.l0rdd.pensieve.domain.usecases.projector.KeepDebuggingOn
import com.l0rdd.pensieve.domain.usecases.projector.ObserveWakefulness
import com.l0rdd.pensieve.domain.usecases.projector.SendHeartbeat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Keeps the hub told how the projector is: a heartbeat every [everyMs], and one at once when the
 * projector wakes, dreams or falls asleep, or another app comes in front. Beats go one at a time,
 * in order: the last word the hub hears is the latest, the one that matters as the projector
 * falls asleep and its network goes with it. A beat the hub does not take is forgotten: the next
 * one says it all again.
 * Each beat first makes sure network debugging is on, the hub's way in over adb: a restart of the
 * projector turns it off, and the hub would be left blind to act.
 */
class Heartbeats(
    private val scope: CoroutineScope,
    private val observeWakefulness: ObserveWakefulness,
    private val sendHeartbeat: SendHeartbeat,
    private val keepDebuggingOn: KeepDebuggingOn,
    private val everyMs: Long = EVERY_MS,
    private val notApps: Set<String> = NOT_APPS,
) {
    private var wakefulness = Wakefulness.AWAKE
    private var inFront: AppId? = null
    private val requests = Channel<Unit>(Channel.CONFLATED)

    fun start() {
        scope.launch {
            for (request in requests) {
                runCatching { keepDebuggingOn(NoParam) }
                runCatching { sendHeartbeat(Heartbeat(wakefulness, inFront)) }
            }
        }
        scope.launch { observeWakefulness(NoParam).collect { wakefulness = it; requests.trySend(Unit) } }
        scope.launch { while (true) { delay(everyMs); requests.trySend(Unit) } }
    }

    /** A window of [packageName] came in front. The system's own panels are no app: nothing new. */
    fun windowOf(packageName: String?) {
        val app = packageName?.takeUnless { it in notApps }?.let(::AppId) ?: return
        if (app == inFront) return
        inFront = app
        requests.trySend(Unit)
    }

    private companion object {
        const val EVERY_MS = 10_000L
        val NOT_APPS = setOf("com.android.systemui")
    }
}
