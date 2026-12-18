package com.l0rdd.pensieve.domain.usecases.projector

import com.l0rdd.pensieve.domain.entities.projector.Heartbeat
import com.l0rdd.pensieve.domain.repositories.ProjectorRepository
import com.l0rdd.pensieve.domain.usecases.UseCase

/** Tells the hub how the projector is: it needs no adb to know it is on, and what it shows. */
class SendHeartbeat(private val projector: ProjectorRepository) : UseCase<Unit, Heartbeat> {

    override suspend fun invoke(param: Heartbeat) = projector.beat(param)
}
