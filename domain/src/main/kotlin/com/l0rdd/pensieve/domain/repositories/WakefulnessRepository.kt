package com.l0rdd.pensieve.domain.repositories

import com.l0rdd.pensieve.domain.entities.projector.Wakefulness
import kotlinx.coroutines.flow.Flow

/** Whether the projector is awake, dreaming or asleep. */
interface WakefulnessRepository {
    /** The state now, then each change. */
    fun observe(): Flow<Wakefulness>
}
