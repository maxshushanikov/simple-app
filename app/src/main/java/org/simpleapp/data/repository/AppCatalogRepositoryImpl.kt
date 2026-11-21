package org.simpleapp.data.repository

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.simpleapp.data.mapper.toDomain
import org.simpleapp.data.source.AppCatalogLocalDataSource
import org.simpleapp.domain.model.AppInfo
import org.simpleapp.domain.repository.AppCatalogRepository

class AppCatalogRepositoryImpl(
    private val dataSource: AppCatalogLocalDataSource
) : AppCatalogRepository {
    private val cachedApps: List<AppInfo> by lazy {
        dataSource.getApps().map { it.toDomain() }
    }

    override fun getApps(): List<AppInfo> = cachedApps

    override fun getShowcaseApps(): List<AppInfo> = cachedApps.take(SHOWCASE_APP_COUNT)

    override fun getAppById(id: String): AppInfo? = cachedApps.find { it.id == id }

    override suspend fun loadRatingsSequentially(ids: List<String>): Map<String, Float> {
        val ratings = LinkedHashMap<String, Float>()
        for (id in ids) {
            ratings[id] = dataSource.getRating(id)
        }
        return ratings
    }

    override suspend fun loadRatingsInParallel(ids: List<String>): Map<String, Float> =
        coroutineScope {
            ids.map { id -> async { id to dataSource.getRating(id) } }
                .awaitAll()
                .toMap()
        }

    private companion object {
        const val SHOWCASE_APP_COUNT = 9
    }
}
