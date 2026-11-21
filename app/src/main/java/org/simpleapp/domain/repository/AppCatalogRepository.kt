package org.simpleapp.domain.repository

import org.simpleapp.domain.model.AppInfo

interface AppCatalogRepository {
    fun getApps(): List<AppInfo>

    fun getShowcaseApps(): List<AppInfo>

    fun getAppById(id: String): AppInfo?

    /** Рейтинги запрашиваются по очереди: каждый — после получения предыдущего. */
    suspend fun loadRatingsSequentially(ids: List<String>): Map<String, Float>

    /** Рейтинги запрашиваются одновременно без ограничений (async + awaitAll). */
    suspend fun loadRatingsInParallel(ids: List<String>): Map<String, Float>
}
