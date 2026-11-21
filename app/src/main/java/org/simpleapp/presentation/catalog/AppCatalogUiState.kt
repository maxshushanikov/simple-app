package org.simpleapp.presentation.catalog

import org.simpleapp.domain.model.AppInfo

data class AppCatalogUiState(
    val apps: List<AppInfo> = emptyList(),
    val ratings: Map<String, Float> = emptyMap(),
    val isLoadingRatings: Boolean = false,
    val sequentialTimeMs: Long? = null,
    val parallelTimeMs: Long? = null
)
