package com.l0rdd.pensieve.domain.usecases.projector

import com.l0rdd.pensieve.domain.entities.projector.Order
import com.l0rdd.pensieve.domain.entities.system.SystemScreen
import com.l0rdd.pensieve.domain.repositories.RemoteRepository
import com.l0rdd.pensieve.domain.repositories.SystemRepository
import com.l0rdd.pensieve.domain.usecases.UseCase

/**
 * Does one of the hub's orders. The settings key opens the quick panel, as the remote's ⚙ does;
 * everything else is the remote's. Whether it was done.
 */
class PerformOrder(
    private val remote: RemoteRepository,
    private val system: SystemRepository,
) : UseCase<Boolean, Order> {

    override suspend fun invoke(param: Order): Boolean {
        if (param == Order.Key(SETTINGS)) {
            system.open(SystemScreen.QUICK_PANEL)
            return true
        }
        return remote.perform(param)
    }

    private companion object {
        const val SETTINGS = "SETTINGS"
    }
}
