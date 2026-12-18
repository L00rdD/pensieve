package com.l0rdd.pensieve.domain.repositories

import com.l0rdd.pensieve.domain.entities.projector.Order

/** The projector's remote, played by the launcher itself: keys, apps and taps. */
interface RemoteRepository {
    /** Does [order]; false when it is not one the launcher can do. */
    suspend fun perform(order: Order): Boolean
}
