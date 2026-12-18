package com.l0rdd.pensieve.domain.entities.projector

import com.l0rdd.pensieve.domain.entities.apps.AppId

/**
 * What the projector tells the hub of itself, every few seconds and as soon as something changes:
 * its [wakefulness], and the app [inFront] (null until one has shown). Silence means asleep for
 * good, or gone.
 */
data class Heartbeat(val wakefulness: Wakefulness, val inFront: AppId?)
