package com.l0rdd.pensieve.domain.fakes

import com.l0rdd.pensieve.domain.entities.projector.Wakefulness
import com.l0rdd.pensieve.domain.repositories.WakefulnessRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Wakes, dreams and sleeps on demand through [state]. */
class FakeWakefulnessRepository(initial: Wakefulness = Wakefulness.AWAKE) : WakefulnessRepository {
    val state = MutableStateFlow(initial)
    override fun observe(): Flow<Wakefulness> = state
}
