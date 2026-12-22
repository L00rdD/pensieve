package com.l0rdd.pensieve.dependency_injector

import android.accessibilityservice.AccessibilityService
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.l0rdd.pensieve.domain.usecases.apps.CloseAppsBehind
import com.l0rdd.pensieve.domain.usecases.apps.HideApp
import com.l0rdd.pensieve.domain.usecases.apps.LaunchApp
import com.l0rdd.pensieve.domain.usecases.apps.MarkAppSeen
import com.l0rdd.pensieve.domain.usecases.apps.MoveFavorite
import com.l0rdd.pensieve.domain.usecases.apps.ObserveHomeApps
import com.l0rdd.pensieve.domain.usecases.apps.PinFavorite
import com.l0rdd.pensieve.domain.usecases.house.ObserveHouse
import com.l0rdd.pensieve.domain.usecases.house.ToggleCinemaMode
import com.l0rdd.pensieve.domain.usecases.house.ToggleOutlet
import com.l0rdd.pensieve.domain.usecases.house.ToggleScreen
import com.l0rdd.pensieve.domain.usecases.house.CommandScreen
import com.l0rdd.pensieve.domain.usecases.look.ChangeLook
import com.l0rdd.pensieve.domain.usecases.look.ObserveLook
import com.l0rdd.pensieve.data.datasources.AndroidAudioDataSource
import com.l0rdd.pensieve.data.datasources.PackageManagerAppsDataSource
import com.l0rdd.pensieve.data.datasources.ServiceAccessibilityActionsDataSource
import com.l0rdd.pensieve.data.repositories.projector.AccessibilityRemoteRepository
import com.l0rdd.pensieve.domain.usecases.projector.KeepDebuggingOn
import com.l0rdd.pensieve.domain.usecases.projector.ObserveOrders
import com.l0rdd.pensieve.domain.usecases.projector.ObserveWakefulness
import com.l0rdd.pensieve.domain.usecases.projector.PerformOrder
import com.l0rdd.pensieve.domain.usecases.projector.SendHeartbeat
import com.l0rdd.pensieve.domain.usecases.resume.LoadArtwork
import com.l0rdd.pensieve.domain.usecases.resume.ObserveResume
import com.l0rdd.pensieve.domain.usecases.resume.RestartPlayback
import com.l0rdd.pensieve.domain.usecases.resume.ResumePlayback
import com.l0rdd.pensieve.domain.usecases.system.OpenSystemScreen
import com.l0rdd.pensieve.domain.usecases.time.ObserveTime
import com.l0rdd.pensieve.presentation.state.home.HomeEvent
import com.l0rdd.pensieve.presentation.state.home.HomeUseCases
import com.l0rdd.pensieve.presentation.state.home.HomeViewModel
import com.l0rdd.pensieve.presentation.state.heartbeat.Heartbeats
import com.l0rdd.pensieve.presentation.state.memory.Housekeeping
import com.l0rdd.pensieve.presentation.state.heartbeat.Orders
import com.l0rdd.pensieve.presentation.state.panel.QuickPanelViewModel
import com.l0rdd.pensieve.presentation.strategies.HomeViewStrategyFactory
import com.l0rdd.pensieve.presentation.strategies.HomeViewTools
import com.l0rdd.pensieve.presentation.views.common.Bitmaps
import com.l0rdd.pensieve.presentation.views.common.Fonts
import com.l0rdd.pensieve.presentation.views.common.FrameClock
import kotlinx.coroutines.CoroutineScope

/** Builds the home screen's view model and its use cases on the app scope. */
fun injectHome(scope: AppScope): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = HomeViewModel(
        HomeUseCases(
            observeLook = ObserveLook(scope.look),
            changeLook = ChangeLook(scope.look),
            observeHomeApps = ObserveHomeApps(scope.apps, scope.shelf),
            launchApp = LaunchApp(scope.apps, scope.shelf),
            pinFavorite = PinFavorite(scope.shelf),
            moveFavorite = MoveFavorite(scope.shelf),
            hideApp = HideApp(scope.shelf),
            markAppSeen = MarkAppSeen(scope.shelf),
            observeResume = ObserveResume(scope.resume),
            resumePlayback = ResumePlayback(scope.resume),
            restartPlayback = RestartPlayback(scope.resume),
            loadArtwork = LoadArtwork(scope.artwork),
            observeHouse = ObserveHouse(scope.house),
            toggleOutlet = ToggleOutlet(scope.house),
            commandScreen = CommandScreen(scope.house),
            toggleCinemaMode = ToggleCinemaMode(scope.house),
            observeTime = ObserveTime(scope.clock),
            openSystemScreen = OpenSystemScreen(scope.system),
        ),
    ) as T
}

/** Builds the factory of the looks' home views, for an activity. */
fun injectHomeViews(context: Context, clock: FrameClock, dispatch: (HomeEvent) -> Unit) =
    HomeViewStrategyFactory(HomeViewTools(context, Fonts(context), Bitmaps(), clock, dispatch))

/** Builds what the ⚙ key needs: opening the quick panel. */
fun injectSettingsKey(scope: AppScope): OpenSystemScreen = OpenSystemScreen(scope.system)

/** Builds the heartbeat the service keeps for the hub, on the service's [coroutineScope]. */
fun injectHeartbeats(scope: AppScope, coroutineScope: CoroutineScope): Heartbeats =
    Heartbeats(coroutineScope, ObserveWakefulness(scope.wakefulness), SendHeartbeat(scope.projector), KeepDebuggingOn(scope.debugging))

/** The packages never closed to free memory: the maker's (the light, the lens, the remote), the chip's, Android's. */
private val KEPT = listOf("com.jmgo.", "com.mediatek.", "com.android.")

/** Builds the keeper of the memory, on the service's [coroutineScope]; [homePackage] is this home screen. */
fun injectHousekeeping(scope: AppScope, coroutineScope: CoroutineScope, homePackage: String): Housekeeping =
    Housekeeping(coroutineScope, ObserveWakefulness(scope.wakefulness), CloseAppsBehind(scope.apps, scope.processes, KEPT), homePackage)

/** Builds the taker of the hub's orders, on the service's [coroutineScope]: the remote is played through [service]. */
fun injectOrders(scope: AppScope, coroutineScope: CoroutineScope, service: AccessibilityService): Orders {
    val remote = AccessibilityRemoteRepository(
        ServiceAccessibilityActionsDataSource(service), AndroidAudioDataSource(service), PackageManagerAppsDataSource(service.applicationContext),
    )
    return Orders(coroutineScope, ObserveOrders(scope.orders), PerformOrder(remote, scope.system))
}

/** Builds the quick panel's view model on the app scope. */
fun injectQuickPanel(scope: AppScope): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = QuickPanelViewModel(
        ObserveLook(scope.look), ChangeLook(scope.look), ObserveHouse(scope.house),
        ToggleCinemaMode(scope.house), ToggleScreen(scope.house), OpenSystemScreen(scope.system),
        com.l0rdd.pensieve.domain.usecases.scenes.ObserveScenes(scope.scenes), com.l0rdd.pensieve.domain.usecases.scenes.ApplyScene(scope.scenes),
        com.l0rdd.pensieve.domain.usecases.apps.CloseApps(scope.apps, scope.projector),
        com.l0rdd.pensieve.domain.usecases.sources.ObserveSources(scope.sources), com.l0rdd.pensieve.domain.usecases.sources.OpenSource(scope.sources),
    ) as T
}

/** Builds the looks' menu styles, for the quick panel. */
fun injectMenuStyles(context: Context) = com.l0rdd.pensieve.presentation.strategies.MenuStyleStrategyFactory(Fonts(context))
