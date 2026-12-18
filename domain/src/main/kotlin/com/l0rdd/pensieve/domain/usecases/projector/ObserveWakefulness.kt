package com.l0rdd.pensieve.domain.usecases.projector

import com.l0rdd.pensieve.domain.entities.projector.Wakefulness
import com.l0rdd.pensieve.domain.repositories.WakefulnessRepository
import com.l0rdd.pensieve.domain.usecases.NoParam
import com.l0rdd.pensieve.domain.usecases.StreamUseCase
import kotlinx.coroutines.flow.Flow

/** Follows the projector as it wakes, dreams and sleeps. */
class ObserveWakefulness(private val wakefulness: WakefulnessRepository) : StreamUseCase<Wakefulness, NoParam> {

    override fun invoke(param: NoParam): Flow<Wakefulness> = wakefulness.observe()
}
