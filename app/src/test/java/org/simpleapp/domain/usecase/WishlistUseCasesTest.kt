package org.simpleapp.domain.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.simpleapp.fake.FakeAppDetailsRepository
import org.simpleapp.testutil.appInfo
import org.simpleapp.testutil.appInfos

class WishlistUseCasesTest {

    @Test
    fun observeAppDetails_returnsAppFromRepository() = runTest {
        val repository = FakeAppDetailsRepository(appInfos(3))

        assertEquals(appInfo("app2"), ObserveAppDetailsUseCase(repository)("app2").first())
        assertEquals(listOf("app2"), repository.observedIds)
    }

    @Test
    fun toggleWishlist_delegatesToRepository() = runTest {
        val repository = FakeAppDetailsRepository(appInfos(3))

        ToggleWishlistUseCase(repository)("app3")

        assertEquals(listOf("app3"), repository.toggledIds)
        assertTrue(repository.observeAppDetails("app3").first().isInWishlist)
    }
}
