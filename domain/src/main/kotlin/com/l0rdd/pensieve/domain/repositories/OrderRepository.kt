package com.l0rdd.pensieve.domain.repositories

import com.l0rdd.pensieve.domain.entities.projector.Order
import kotlinx.coroutines.flow.Flow

/** The hub's orders for the projector, as they come. */
interface OrderRepository {
    /** Each order as the hub sends it; the flow fails when the hub cannot be reached or the stream breaks. */
    fun observe(): Flow<Order>
}
