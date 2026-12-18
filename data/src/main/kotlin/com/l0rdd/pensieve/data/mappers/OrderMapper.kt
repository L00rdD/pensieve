package com.l0rdd.pensieve.data.mappers

import com.l0rdd.pensieve.data.models.OrderModel
import com.l0rdd.pensieve.domain.entities.apps.AppId
import com.l0rdd.pensieve.domain.entities.projector.Order

/** The hub's order as the domain's: `home` is the home screen, not an app. */
class OrderMapper {
    fun toEntity(model: OrderModel): Order? = when {
        model.key != null -> Order.Key(model.key)
        model.app != null -> Order.Open(model.app.takeUnless { it == HOME }?.let(::AppId))
        model.tap != null -> Order.Tap(model.tap.first, model.tap.second)
        else -> null
    }

    private companion object {
        const val HOME = "home"
    }
}
