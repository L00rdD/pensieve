package com.l0rdd.pensieve.domain.fakes

import com.l0rdd.pensieve.domain.repositories.DebuggingRepository

/** Counts the times it was asked, and answers [on]. */
class FakeDebuggingRepository(var on: Boolean = true) : DebuggingRepository {
    var asked = 0
    override suspend fun keepOn(): Boolean { asked++; return on }
}
