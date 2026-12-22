package com.l0rdd.pensieve.domain.usecases.apps

import com.l0rdd.pensieve.domain.entities.apps.AppId
import com.l0rdd.pensieve.domain.repositories.AppRepository
import com.l0rdd.pensieve.domain.repositories.ProcessRepository
import com.l0rdd.pensieve.domain.usecases.UseCase

/**
 * Keeps the projector's 2 GB for the app in front and the projector's own services: stops every
 * app of the home screen but the spared one, and those whose package starts with one of [kept]
 * (the maker's, the chip's, Android's: among them the process that drives the light).
 * A spared app that is not one of the home screen's own (settings over a film, the maker's panels)
 * closes nothing: the film behind it stays.
 */
class CloseAppsBehind(
    private val apps: AppRepository,
    private val processes: ProcessRepository,
    private val kept: List<String>,
) : UseCase<Unit, AppId?> {

    override suspend fun invoke(param: AppId?) {
        val closable = apps.installed().filterNot { app -> kept.any { app.value.startsWith(it) } }
        if (param != null && param !in closable) return
        processes.stop(closable.filter { it != param })
    }
}
