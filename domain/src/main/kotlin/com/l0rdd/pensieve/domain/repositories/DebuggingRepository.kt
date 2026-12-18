package com.l0rdd.pensieve.domain.repositories

/** The projector's network debugging, the hub's way in over adb, which a restart turns off. */
interface DebuggingRepository {
    /** Turns it back on when it is off. Whether it is on now. */
    suspend fun keepOn(): Boolean
}
