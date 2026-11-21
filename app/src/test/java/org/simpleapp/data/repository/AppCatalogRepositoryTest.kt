package org.simpleapp.data.repository

import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.simpleapp.data.mapper.toDomain
import org.simpleapp.data.source.AppCatalogLocalDataSource
import org.simpleapp.domain.model.AppIcon
import org.simpleapp.fake.FakeAppCatalogDataSource
import org.simpleapp.testutil.appDto
import org.simpleapp.testutil.appDtos
import org.simpleapp.testutil.appInfo

class AppCatalogRepositoryTest {

    private fun repositoryWith(dataSource: FakeAppCatalogDataSource) =
        AppCatalogRepositoryImpl(dataSource)

    // ---------- getApps ----------

    @Test
    fun getApps_mapsDtosToDomainModelsKeepingOrder() {
        val dataSource = FakeAppCatalogDataSource(
            apps = listOf(appDto("a", "MUSIC"), appDto("b", "MAPS"), appDto("c", "SBER"))
        )

        val apps = repositoryWith(dataSource).getApps()

        assertEquals(
            listOf(
                appInfo("a", AppIcon.MUSIC),
                appInfo("b", AppIcon.MAPS),
                appInfo("c", AppIcon.SBER)
            ),
            apps
        )
    }

    @Test
    fun getApps_returnsEmptyListWhenDataSourceIsEmpty() {
        val repository = repositoryWith(FakeAppCatalogDataSource(apps = emptyList()))

        assertTrue(repository.getApps().isEmpty())
    }

    @Test
    fun getApps_readsDataSourceOnlyOnce() {
        val dataSource = FakeAppCatalogDataSource(apps = appDtos(3))
        val repository = repositoryWith(dataSource)

        repository.getApps()
        repository.getApps()
        repository.getShowcaseApps()
        repository.getAppById("app1")

        assertEquals(1, dataSource.getAppsCalls)
    }

    @Test
    fun getApps_returnsTheSameCachedListOnEveryCall() {
        val repository = repositoryWith(FakeAppCatalogDataSource(apps = appDtos(3)))

        assertSame(repository.getApps(), repository.getApps())
    }

    @Test
    fun getApps_throwsWhenDataSourceReturnsUnknownIconKey() {
        val repository = repositoryWith(
            FakeAppCatalogDataSource(apps = listOf(appDto("broken", iconKey = "UNKNOWN")))
        )

        assertThrows(IllegalArgumentException::class.java) { repository.getApps() }
    }

    // ---------- getShowcaseApps ----------

    @Test
    fun getShowcaseApps_returnsFirstNineAppsWhenCatalogIsLarger() {
        val dataSource = FakeAppCatalogDataSource(apps = appDtos(12))
        val repository = repositoryWith(dataSource)

        val showcase = repository.getShowcaseApps()

        assertEquals(9, showcase.size)
        assertEquals(appDtos(12).take(9).map { it.toDomain() }, showcase)
    }

    @Test
    fun getShowcaseApps_returnsAllAppsWhenCatalogHasFewerThanNine() {
        val repository = repositoryWith(FakeAppCatalogDataSource(apps = appDtos(3)))

        assertEquals(repository.getApps(), repository.getShowcaseApps())
        assertEquals(3, repository.getShowcaseApps().size)
    }

    @Test
    fun getShowcaseApps_returnsExactlyNineWhenCatalogHasNine() {
        val repository = repositoryWith(FakeAppCatalogDataSource(apps = appDtos(9)))

        assertEquals(9, repository.getShowcaseApps().size)
    }

    @Test
    fun getShowcaseApps_isEmptyWhenCatalogIsEmpty() {
        val repository = repositoryWith(FakeAppCatalogDataSource(apps = emptyList()))

        assertTrue(repository.getShowcaseApps().isEmpty())
    }

    // ---------- getAppById ----------

    @Test
    fun getAppById_returnsAppWithMatchingId() {
        val repository = repositoryWith(FakeAppCatalogDataSource(apps = appDtos(5)))

        assertEquals(appInfo("app3"), repository.getAppById("app3"))
    }

    @Test
    fun getAppById_returnsNullForUnknownId() {
        val repository = repositoryWith(FakeAppCatalogDataSource(apps = appDtos(5)))

        assertNull(repository.getAppById("unknown"))
    }

    @Test
    fun getAppById_returnsNullForEmptyId() {
        val repository = repositoryWith(FakeAppCatalogDataSource(apps = appDtos(5)))

        assertNull(repository.getAppById(""))
    }

    @Test
    fun getAppById_isCaseSensitive() {
        val repository = repositoryWith(FakeAppCatalogDataSource(apps = listOf(appDto("vk"))))

        assertNull(repository.getAppById("VK"))
        assertEquals(appInfo("vk"), repository.getAppById("vk"))
    }

    @Test
    fun getAppById_findsAppThatIsNotInShowcase() {
        val repository = repositoryWith(FakeAppCatalogDataSource(apps = appDtos(12)))

        assertEquals(appInfo("app12"), repository.getAppById("app12"))
        assertFalse(repository.getShowcaseApps().any { it.id == "app12" })
    }

    // ---------- loadRatingsSequentially ----------

    @Test
    fun loadRatingsSequentially_returnsRatingForEveryId() = runTest {
        val ratings = mapOf("a" to 3.5f, "b" to 4.0f, "c" to 5.0f)
        val repository = repositoryWith(FakeAppCatalogDataSource(ratings = ratings))

        assertEquals(ratings, repository.loadRatingsSequentially(listOf("a", "b", "c")))
    }

    @Test
    fun loadRatingsSequentially_requestsIdsOneByOneInGivenOrder() = runTest {
        val dataSource = FakeAppCatalogDataSource()
        val repository = repositoryWith(dataSource)

        val result = repository.loadRatingsSequentially(listOf("c", "a", "b"))

        assertEquals(listOf("c", "a", "b"), dataSource.requestedRatingIds)
        assertEquals(listOf("c", "a", "b"), result.keys.toList())
    }

    @Test
    fun loadRatingsSequentially_returnsEmptyMapForEmptyList() = runTest {
        val dataSource = FakeAppCatalogDataSource()

        val result = repositoryWith(dataSource).loadRatingsSequentially(emptyList())

        assertTrue(result.isEmpty())
        assertTrue(dataSource.requestedRatingIds.isEmpty())
    }

    @Test
    fun loadRatingsSequentially_takesSumOfAllDelays() = runTest {
        val repository = repositoryWith(FakeAppCatalogDataSource(ratingDelayMs = 1_500L))

        repository.loadRatingsSequentially(listOf("a", "b", "c"))

        assertEquals(4_500L, currentTime)
    }

    // ---------- loadRatingsInParallel ----------

    @Test
    fun loadRatingsInParallel_returnsRatingForEveryId() = runTest {
        val ratings = mapOf("a" to 3.5f, "b" to 4.0f, "c" to 5.0f)
        val repository = repositoryWith(
            FakeAppCatalogDataSource(ratings = ratings, ratingDelayMs = 1_500L)
        )

        assertEquals(ratings, repository.loadRatingsInParallel(listOf("a", "b", "c")))
    }

    @Test
    fun loadRatingsInParallel_returnsEmptyMapForEmptyList() = runTest {
        val dataSource = FakeAppCatalogDataSource()

        val result = repositoryWith(dataSource).loadRatingsInParallel(emptyList())

        assertTrue(result.isEmpty())
        assertTrue(dataSource.requestedRatingIds.isEmpty())
    }

    @Test
    fun loadRatingsInParallel_takesAsLongAsOneRequest() = runTest {
        val repository = repositoryWith(FakeAppCatalogDataSource(ratingDelayMs = 1_500L))

        repository.loadRatingsInParallel(listOf("a", "b", "c", "d", "e"))

        assertEquals(1_500L, currentTime)
    }

    @Test
    fun loadRatingsInParallel_requestsEveryIdExactlyOnce() = runTest {
        val dataSource = FakeAppCatalogDataSource(ratingDelayMs = 100L)

        repositoryWith(dataSource).loadRatingsInParallel(listOf("a", "b", "c"))

        assertEquals(listOf("a", "b", "c"), dataSource.requestedRatingIds.sorted())
    }

    // ---------- с настоящим локальным источником ----------

    @Test
    fun localCatalog_hasUniqueIdsAndCompleteData() {
        val apps = AppCatalogRepositoryImpl(AppCatalogLocalDataSource()).getApps()

        assertFalse(apps.isEmpty())
        assertEquals(apps.size, apps.map { it.id }.distinct().size)
        assertTrue(
            apps.all { app ->
                app.id.isNotBlank() &&
                    app.name.isNotBlank() &&
                    app.description.isNotBlank() &&
                    app.category.isNotBlank()
            }
        )
    }

    @Test
    fun localCatalog_showcaseIsFirstNineApps() {
        val repository = AppCatalogRepositoryImpl(AppCatalogLocalDataSource())

        assertEquals(9, repository.getShowcaseApps().size)
        assertEquals(repository.getApps().take(9), repository.getShowcaseApps())
    }

    @Test
    fun localCatalog_ratingsAreBetweenThreeAndFive() = runTest {
        val repository = AppCatalogRepositoryImpl(AppCatalogLocalDataSource())
        val ids = repository.getApps().map { it.id }

        val ratings = repository.loadRatingsInParallel(ids)

        assertEquals(ids.toSet(), ratings.keys)
        assertTrue(ratings.values.all { it in 3.0f..5.0f })
    }
}
