package com.l0rdd.pensieve.presentation.state.heartbeat

import com.l0rdd.pensieve.domain.entities.projector.Order
import com.l0rdd.pensieve.domain.entities.system.SystemScreen
import com.l0rdd.pensieve.domain.repositories.OrderRepository
import com.l0rdd.pensieve.domain.repositories.RemoteRepository
import com.l0rdd.pensieve.domain.repositories.SystemRepository
import com.l0rdd.pensieve.domain.usecases.projector.ObserveOrders
import com.l0rdd.pensieve.domain.usecases.projector.PerformOrder
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OrdersTest {

    private class FakeOrders(private val streams: ArrayDeque<List<Order>>) : OrderRepository {
        var opened = 0
        override fun observe(): Flow<Order> = flow {
            opened++
            streams.removeFirstOrNull()?.forEach { emit(it) }
            error("stream broke")
        }
    }

    private class FakeRemote : RemoteRepository {
        val performed = mutableListOf<Order>()
        override suspend fun perform(order: Order): Boolean { performed += order; if (order == Order.Key("BAD")) error("boom"); return true }
    }

    private class FakeSystem : SystemRepository {
        override suspend fun open(screen: SystemScreen) = Unit
    }

    @Test
    fun `orders are done as they come, and the stream is opened again after it breaks`() = runTest {
        val orders = FakeOrders(ArrayDeque(listOf(listOf(Order.Key("DPAD_UP"), Order.Key("BAD"), Order.Tap(0.5f, 0.5f)), emptyList(), listOf(Order.Key("BACK")))))
        val remote = FakeRemote()
        Orders(backgroundScope, ObserveOrders(orders), PerformOrder(remote, FakeSystem()), retryMs = 5_000).start()
        runCurrent()
        assertEquals(listOf(Order.Key("DPAD_UP"), Order.Key("BAD"), Order.Tap(0.5f, 0.5f)), remote.performed)
        assertEquals(1, orders.opened)
        advanceTimeBy(5_001)
        runCurrent()
        assertEquals(2, orders.opened)
        advanceTimeBy(5_001)
        runCurrent()
        assertEquals(3, orders.opened)
        assertEquals(Order.Key("BACK"), remote.performed.last())
    }
}
