package org.simpleapp.fake

import org.simpleapp.domain.model.AppInfo
import org.simpleapp.domain.repository.AppCatalogRepository

/** Репозиторий для тестов use case'ов: запоминает, как его вызывали. */
class FakeAppCatalogRepository(
    private val apps: List<AppInfo> = emptyList(),
    private val showcaseApps: List<AppInfo> = apps,
    private val ratings: Map<String, Float> = emptyMap()
) : AppCatalogRepository {

    var getAppsCalls = 0
        private set
    var getShowcaseAppsCalls = 0
        private set
    var getAppByIdCalls = 0
        private set

    val sequentialRequests = mutableListOf<List<String>>()
    val parallelRequests = mutableListOf<List<String>>()

    override fun getApps(): List<AppInfo> {
        getAppsCalls++
        return apps
    }

    override fun getShowcaseApps(): List<AppInfo> {
        getShowcaseAppsCalls++
        return showcaseApps
    }

    override fun getAppById(id: String): AppInfo? {
        getAppByIdCalls++
        return apps.find { it.id == id }
    }

    override suspend fun loadRatingsSequentially(ids: List<String>): Map<String, Float> {
        sequentialRequests += ids
        return ids.associateWith { ratings.getValue(it) }
    }

    override suspend fun loadRatingsInParallel(ids: List<String>): Map<String, Float> {
        parallelRequests += ids
        return ids.associateWith { ratings.getValue(it) }
    }
}
