package com.l0rdd.pensieve.domain.usecases.projector

import com.l0rdd.pensieve.domain.repositories.DebuggingRepository
import com.l0rdd.pensieve.domain.usecases.NoParam
import com.l0rdd.pensieve.domain.usecases.UseCase

/** Keeps the hub's way in over adb open: network debugging back on when a restart turned it off. */
class KeepDebuggingOn(private val debugging: DebuggingRepository) : UseCase<Boolean, NoParam> {

    override suspend fun invoke(param: NoParam): Boolean = debugging.keepOn()
}
