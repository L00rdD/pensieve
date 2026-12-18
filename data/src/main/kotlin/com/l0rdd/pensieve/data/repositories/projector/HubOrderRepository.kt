package com.l0rdd.pensieve.data.repositories.projector

import com.l0rdd.pensieve.data.datasources.HttpDataSource
import com.l0rdd.pensieve.data.mappers.OrderMapper
import com.l0rdd.pensieve.data.models.OrderModel
import com.l0rdd.pensieve.domain.entities.projector.Order
import com.l0rdd.pensieve.domain.repositories.OrderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull

/** [OrderRepository] on the hub's stream of orders (Server-Sent Events). What is no order is skipped. */
class HubOrderRepository(
    private val http: HttpDataSource,
    private val hubUrl: String,
    private val projectorId: String,
    private val mapper: OrderMapper,
) : OrderRepository {

    override fun observe(): Flow<Order> =
        http.events("$hubUrl/api/projectors/$projectorId/orders").mapNotNull { OrderModel.parse(it)?.let(mapper::toEntity) }
}
