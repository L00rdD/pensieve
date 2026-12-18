package com.l0rdd.pensieve.domain.fakes

import com.l0rdd.pensieve.domain.entities.apps.AppId
import com.l0rdd.pensieve.domain.entities.projector.Heartbeat
import com.l0rdd.pensieve.domain.repositories.ProjectorRepository

/** Remembers the apps it was told to close, and the heartbeats sent. */
class FakeProjectorRepository : ProjectorRepository {
    val closed = mutableListOf<List<AppId>>()
    val beats = mutableListOf<Heartbeat>()
    override suspend fun close(apps: List<AppId>) { closed += apps }
    override suspend fun beat(heartbeat: Heartbeat) { beats += heartbeat }
}
