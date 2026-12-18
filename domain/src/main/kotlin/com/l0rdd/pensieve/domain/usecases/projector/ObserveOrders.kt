package com.l0rdd.pensieve.domain.usecases.projector

import com.l0rdd.pensieve.domain.entities.projector.Order
import com.l0rdd.pensieve.domain.repositories.OrderRepository
import com.l0rdd.pensieve.domain.usecases.NoParam
import com.l0rdd.pensieve.domain.usecases.StreamUseCase
import kotlinx.coroutines.flow.Flow

/** Follows the hub's orders for the projector. */
class ObserveOrders(private val orders: OrderRepository) : StreamUseCase<Order, NoParam> {

    override fun invoke(param: NoParam): Flow<Order> = orders.observe()
}
