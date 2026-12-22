package com.l0rdd.pensieve.domain.repositories

import com.l0rdd.pensieve.domain.entities.apps.AppId

/** The apps' processes on the projector itself, with no hub in between. */
interface ProcessRepository {
    /** Stops [apps] at once, players and services with them. */
    suspend fun stop(apps: List<AppId>)
}
