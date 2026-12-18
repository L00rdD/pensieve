package com.l0rdd.pensieve.domain.fakes

import com.l0rdd.pensieve.domain.entities.projector.Order
import com.l0rdd.pensieve.domain.repositories.RemoteRepository

/** Remembers the orders performed; refuses those in [refused]. */
class FakeRemoteRepository(private val refused: Set<Order> = emptySet()) : RemoteRepository {
    val performed = mutableListOf<Order>()
    override suspend fun perform(order: Order): Boolean { performed += order; return order !in refused }
}
