package com.l0rdd.pensieve.presentation.state.heartbeat

import com.l0rdd.pensieve.domain.usecases.NoParam
import com.l0rdd.pensieve.domain.usecases.projector.ObserveOrders
import com.l0rdd.pensieve.domain.usecases.projector.PerformOrder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Takes the hub's orders and does them, for as long as the service lives. The stream breaks when
 * the hub restarts or the projector sleeps: it is opened again [retryMs] later, as many times as
 * needed. An order that fails is dropped: the hub does not wait for an answer.
 */
class Orders(
    private val scope: CoroutineScope,
    private val observeOrders: ObserveOrders,
    private val performOrder: PerformOrder,
    private val retryMs: Long = RETRY_MS,
) {
    fun start() {
        scope.launch {
            while (true) {
                try {
                    observeOrders(NoParam).collect { order -> runCatching { performOrder(order) } }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // the hub is away, or the stream broke: again in a moment
                }
                delay(retryMs)
            }
        }
    }

    private companion object {
        const val RETRY_MS = 5_000L
    }
}
