package com.l0rdd.pensieve.data.repositories.projector

import com.l0rdd.pensieve.data.fakes.FakeHttpDataSource
import com.l0rdd.pensieve.data.mappers.OrderMapper
import com.l0rdd.pensieve.domain.entities.apps.AppId
import com.l0rdd.pensieve.domain.entities.projector.Order
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class HubOrderRepositoryTest {

    @Test
    fun `each event of the hub's stream is an order, what is no order is skipped`() = runTest {
        val events = listOf(
            """{"key": "DPAD_UP"}""", """{"app": "com.netflix.ninja"}""", """{"app": "home"}""", """{"tap": [0.5, 0.25]}""",
            """{"key": "BACK", "app": "home"}""", """{"tap": [0.5]}""", """{"tap": ["a", 0]}""", "{}", "not json", """{"else": 1}""",
        )
        val http = FakeHttpDataSource(streams = mapOf("http://hub/api/projectors/projector/orders" to events))
        assertEquals(
            listOf(Order.Key("DPAD_UP"), Order.Open(AppId("com.netflix.ninja")), Order.Open(null), Order.Tap(0.5f, 0.25f)),
            HubOrderRepository(http, "http://hub", "projector", OrderMapper()).observe().toList(),
        )
    }
}
