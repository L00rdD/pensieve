package com.l0rdd.pensieve.dependency_injector

import com.l0rdd.pensieve.domain.repositories.AppRepository
import com.l0rdd.pensieve.domain.repositories.ArtworkRepository
import com.l0rdd.pensieve.domain.repositories.ClockRepository
import com.l0rdd.pensieve.domain.repositories.DebuggingRepository
import com.l0rdd.pensieve.domain.repositories.HouseRepository
import com.l0rdd.pensieve.domain.repositories.LookRepository
import com.l0rdd.pensieve.domain.repositories.OrderRepository
import com.l0rdd.pensieve.domain.repositories.ProcessRepository
import com.l0rdd.pensieve.domain.repositories.ProjectorRepository
import com.l0rdd.pensieve.domain.repositories.ResumeRepository
import com.l0rdd.pensieve.domain.repositories.SceneRepository
import com.l0rdd.pensieve.domain.repositories.ShelfRepository
import com.l0rdd.pensieve.domain.repositories.SourceRepository
import com.l0rdd.pensieve.domain.repositories.SystemRepository
import com.l0rdd.pensieve.domain.repositories.WakefulnessRepository

/** The repositories that live as long as the app. */
class AppScope(
    val apps: AppRepository,
    val shelf: ShelfRepository,
    val resume: ResumeRepository,
    val artwork: ArtworkRepository,
    val house: HouseRepository,
    val look: LookRepository,
    val clock: ClockRepository,
    val system: SystemRepository,
    val scenes: SceneRepository,
    val projector: ProjectorRepository,
    val sources: SourceRepository,
    val wakefulness: WakefulnessRepository,
    val orders: OrderRepository,
    val debugging: DebuggingRepository,
    val processes: ProcessRepository,
)
