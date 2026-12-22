package com.l0rdd.pensieve.domain.fakes

import com.l0rdd.pensieve.domain.entities.apps.AppId
import com.l0rdd.pensieve.domain.repositories.ProcessRepository

/** Remembers the apps it was told to stop. */
class FakeProcessRepository : ProcessRepository {
    val stopped = mutableListOf<List<AppId>>()
    override suspend fun stop(apps: List<AppId>) { stopped += apps }
}
