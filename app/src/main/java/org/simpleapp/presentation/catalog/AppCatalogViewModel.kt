package org.simpleapp.presentation.catalog

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.simpleapp.AppContainer
import org.simpleapp.R
import org.simpleapp.domain.repository.AppCatalogRepository
import org.simpleapp.domain.usecase.GetAppsUseCase
import org.simpleapp.domain.usecase.LoadRatingsUseCase
import kotlin.system.measureTimeMillis

class AppCatalogViewModel(
    repository: AppCatalogRepository = AppContainer.appCatalogRepository
) : ViewModel() {

    private val getApps = GetAppsUseCase(repository)
    private val loadRatings = LoadRatingsUseCase(repository)

    private val _uiState = MutableStateFlow(AppCatalogUiState())
    val uiState: StateFlow<AppCatalogUiState> = _uiState.asStateFlow()

    private val _events = Channel<AppCatalogUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var ratingsJob: Job? = null

    init {
        loadApps()
    }

    private fun loadApps() {
        _uiState.update { it.copy(apps = getApps()) }
    }

    fun onToolbarClick() {
        viewModelScope.launch {
            _events.send(AppCatalogUiEvent.ShowSnackbar(R.string.toolbar_snackbar_message))
        }
    }

    fun onLoadRatingsClick(mode: RatingsLoadMode) {
        ratingsJob?.cancel()
        ratingsJob = viewModelScope.launch {
            _uiState.update { it.copy(ratings = emptyMap(), isLoadingRatings = true) }
            val ids = _uiState.value.apps.map { it.id }

            var ratings: Map<String, Float> = emptyMap()
            val elapsedMs = measureTimeMillis {
                ratings = loadRatings(ids, parallel = mode == RatingsLoadMode.PARALLEL)
            }
            Log.d(TAG, "Ratings for ${ids.size} apps, $mode: $elapsedMs ms")

            _uiState.update { state ->
                state.copy(
                    ratings = ratings,
                    isLoadingRatings = false,
                    sequentialTimeMs = if (mode == RatingsLoadMode.SEQUENTIAL) elapsedMs else state.sequentialTimeMs,
                    parallelTimeMs = if (mode == RatingsLoadMode.PARALLEL) elapsedMs else state.parallelTimeMs
                )
            }
        }
    }

    companion object {
        private const val TAG = "AppCatalogViewModel"

        fun factory(
            repository: AppCatalogRepository = AppContainer.appCatalogRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(AppCatalogViewModel::class.java)) {
                    return AppCatalogViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: $modelClass")
            }
        }
    }
}
