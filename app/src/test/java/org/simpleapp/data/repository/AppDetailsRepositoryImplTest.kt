package org.simpleapp.data.repository

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.simpleapp.data.mapper.toEntity
import org.simpleapp.fake.FakeAppCatalogRepository
import org.simpleapp.fake.FakeAppDetailsDao
import org.simpleapp.testutil.appInfo
import org.simpleapp.testutil.appInfos

class AppDetailsRepositoryImplTest {

    private fun repository(
        dao: FakeAppDetailsDao = FakeAppDetailsDao()
    ) = AppDetailsRepositoryImpl(dao, FakeAppCatalogRepository(apps = appInfos(3)))

    @Test
    fun observeAppDetails_savesAppFromCatalogAndEmitsItNotInWishlist() = runTest {
        val app = repository().observeAppDetails("app1").first()

        assertEquals(appInfo("app1"), app)
        assertFalse(app.isInWishlist)
    }

    @Test
    fun observeAppDetails_keepsStoredWishlistStatus() = runTest {
        val stored = appInfo("app1").copy(isInWishlist = true).toEntity()
        val repository = repository(FakeAppDetailsDao(listOf(stored)))

        assertTrue(repository.observeAppDetails("app1").first().isInWishlist)
    }

    @Test
    fun observeAppDetails_emitsNothingForUnknownId() = runTest {
        val result = withTimeoutOrNull(1_000) { repository().observeAppDetails("unknown").first() }

        assertNull(result)
    }

    @Test
    fun toggleWishlist_addsAppToWishlist() = runTest {
        val repository = repository()

        repository.toggleWishlist("app1")

        assertTrue(repository.observeAppDetails("app1").first().isInWishlist)
    }

    @Test
    fun toggleWishlist_twiceRemovesAppFromWishlist() = runTest {
        val repository = repository()

        repository.toggleWishlist("app1")
        repository.toggleWishlist("app1")

        assertFalse(repository.observeAppDetails("app1").first().isInWishlist)
    }

    @Test
    fun toggleWishlist_doesNotChangeOtherFieldsOrOtherApps() = runTest {
        val repository = repository()

        repository.toggleWishlist("app1")

        assertEquals(appInfo("app1").copy(isInWishlist = true), repository.observeAppDetails("app1").first())
        assertEquals(appInfo("app2"), repository.observeAppDetails("app2").first())
    }

    @Test
    fun toggleWishlist_isPushedToActiveSubscription() = runTest {
        val repository = repository()
        val flow = repository.observeAppDetails("app1")
        assertFalse(flow.first().isInWishlist)

        repository.toggleWishlist("app1")

        assertTrue(flow.first().isInWishlist)
    }

    @Test
    fun toggleWishlist_doesNothingForUnknownId() = runTest {
        val dao = FakeAppDetailsDao()
        val repository = repository(dao)

        repository.toggleWishlist("unknown")

        assertNull(dao.getAppDetails("unknown").first())
    }
}
