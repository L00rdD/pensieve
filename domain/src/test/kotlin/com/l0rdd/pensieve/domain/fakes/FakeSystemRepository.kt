package com.l0rdd.pensieve.domain.fakes

import com.l0rdd.pensieve.domain.entities.system.SystemScreen
import com.l0rdd.pensieve.domain.repositories.SystemRepository

/** Remembers the screens opened. */
class FakeSystemRepository : SystemRepository {
    val opened = mutableListOf<SystemScreen>()
    override suspend fun open(screen: SystemScreen) { opened += screen }
}
