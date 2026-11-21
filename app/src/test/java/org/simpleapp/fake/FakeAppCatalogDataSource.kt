package org.simpleapp.fake

import kotlinx.coroutines.delay
import org.simpleapp.data.model.AppDto
import org.simpleapp.data.source.AppCatalogDataSource

/** Источник данных для тестов репозитория: без случайных значений, задержка — в виртуальном времени. */
class FakeAppCatalogDataSource(
    private val apps: List<AppDto> = emptyList(),
    private val ratings: Map<String, Float> = emptyMap(),
    private val ratingDelayMs: Long = 0L
) : AppCatalogDataSource {

    var getAppsCalls = 0
        private set

    val requestedRatingIds = mutableListOf<String>()

    override fun getApps(): List<AppDto> {
        getAppsCalls++
        return apps
    }

    override suspend fun getRating(id: String): Float {
        requestedRatingIds += id
        delay(ratingDelayMs)
        return ratings[id] ?: DEFAULT_RATING
    }

    private companion object {
        const val DEFAULT_RATING = 4.0f
    }
}
