package org.simpleapp.presentation.appdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.simpleapp.domain.repository.AppCatalogRepository
import org.simpleapp.domain.repository.AppDetailsRepository
import org.simpleapp.domain.usecase.GetAppByIdUseCase
import org.simpleapp.domain.usecase.GetShowcaseAppsUseCase
import org.simpleapp.domain.usecase.ObserveAppDetailsUseCase
import org.simpleapp.domain.usecase.ToggleWishlistUseCase

class AppDetailsViewModel(
    private val appId: String,
    repository: AppCatalogRepository,
    appDetailsRepository: AppDetailsRepository
) : ViewModel() {

    private val getAppById = GetAppByIdUseCase(repository)
    private val getShowcaseApps = GetShowcaseAppsUseCase(repository)
    private val observeAppDetailsUseCase = ObserveAppDetailsUseCase(appDetailsRepository)
    private val toggleWishlistUseCase = ToggleWishlistUseCase(appDetailsRepository)

    private val _state = MutableStateFlow<AppDetailsState>(
        getAppById(appId)
            ?.let { app ->
                AppDetailsState.Content(
                    app = app,
                    showcaseApps = getShowcaseApps()
                )
            }
            ?: AppDetailsState.NotFound
    )
    val state: StateFlow<AppDetailsState> = _state.asStateFlow()

    private var installJob: Job? = null

    init {
        // Приложения нет в каталоге — подписываться не на что, остаётся NotFound.
        if (_state.value is AppDetailsState.Content) {
            observeAppDetails()
        }
    }

    /**
     * Подписка на БД: любое изменение строки (в том числе wishlist-статуса) приходит сюда
     * и обновляет стейт. installState и showcaseApps при этом сохраняются.
     */
    private fun observeAppDetails() {
        viewModelScope.launch {
            observeAppDetailsUseCase(appId)
                .catch { _state.value = AppDetailsState.Error }
                .collect { appDetails ->
                    _state.update { current ->
                        if (current is AppDetailsState.Content) {
                            current.copy(
                                app = appDetails,
                                isInWishlist = appDetails.isInWishlist
                            )
                        } else {
                            AppDetailsState.Content(
                                app = appDetails,
                                showcaseApps = getShowcaseApps(),
                                isInWishlist = appDetails.isInWishlist
                            )
                        }
                    }
                }
        }
    }

    fun toggleWishlist() {
        viewModelScope.launch {
            toggleWishlistUseCase(appId)
        }
    }

    fun onInstallClick() {
        val current = _state.value
        if (current !is AppDetailsState.Content) return

        when (current.installState) {
            is InstallState.Installing -> cancelInstall()
            InstallState.Installed -> Unit
            InstallState.NotInstalled -> {
                installJob = viewModelScope.launch { emulateInstall() }
            }
        }
    }

    private fun cancelInstall() {
        installJob?.cancel()
        installJob = null
        setInstallState(InstallState.NotInstalled)
    }

    private suspend fun emulateInstall() {
        // Сразу показываем «Отменить», не дожидаясь первого шага.
        setInstallState(InstallState.Installing(0))
        for (progress in PROGRESS_STEP..MAX_PROGRESS step PROGRESS_STEP) {
            delay(STEP_DELAY_MS)
            setInstallState(InstallState.Installing(progress))
        }
        setInstallState(InstallState.Installed)
    }

    private fun setInstallState(installState: InstallState) {
        _state.update { state ->
            if (state is AppDetailsState.Content) {
                state.copy(installState = installState)
            } else {
                state
            }
        }
    }

    companion object {
        private const val PROGRESS_STEP = 5
        private const val MAX_PROGRESS = 100
        private const val STEP_DELAY_MS = 150L

        fun factory(
            appId: String,
            repository: AppCatalogRepository,
            appDetailsRepository: AppDetailsRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(AppDetailsViewModel::class.java)) {
                    return AppDetailsViewModel(appId, repository, appDetailsRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: $modelClass")
            }
        }
    }
}
