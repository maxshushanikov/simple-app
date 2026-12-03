package org.simpleapp.viewmodel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.simpleapp.fake.FakeAppCatalogRepository
import org.simpleapp.fake.FakeAppDetailsRepository
import org.simpleapp.presentation.appdetails.AppDetailsState
import org.simpleapp.presentation.appdetails.AppDetailsViewModel
import org.simpleapp.testutil.appInfos

@OptIn(ExperimentalCoroutinesApi::class)
class AppDetailsViewModelTest {

    private val apps = appInfos(3)
    private val catalog = FakeAppCatalogRepository(apps = apps)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun content(viewModel: AppDetailsViewModel) =
        viewModel.state.value as AppDetailsState.Content

    @Test
    fun initialState_isContentWithoutWishlist() {
        val viewModel = AppDetailsViewModel("app1", catalog, FakeAppDetailsRepository(apps))

        assertFalse(content(viewModel).isInWishlist)
    }

    @Test
    fun toggleWishlist_updatesStateThroughFlow() {
        val repository = FakeAppDetailsRepository(apps)
        val viewModel = AppDetailsViewModel("app1", catalog, repository)

        viewModel.toggleWishlist()

        assertEquals(listOf("app1"), repository.toggledIds)
        assertTrue(content(viewModel).isInWishlist)
        assertTrue(content(viewModel).app.isInWishlist)
    }

    @Test
    fun toggleWishlist_twiceTurnsWishlistOff() {
        val viewModel = AppDetailsViewModel("app1", catalog, FakeAppDetailsRepository(apps))

        viewModel.toggleWishlist()
        viewModel.toggleWishlist()

        assertFalse(content(viewModel).isInWishlist)
    }

    @Test
    fun toggleWishlist_keepsInstallStateAndShowcase() {
        val viewModel = AppDetailsViewModel("app1", catalog, FakeAppDetailsRepository(apps))
        val before = content(viewModel)

        viewModel.toggleWishlist()

        assertEquals(before.installState, content(viewModel).installState)
        assertEquals(before.showcaseApps, content(viewModel).showcaseApps)
    }

    @Test
    fun storedWishlistStatus_isShownAfterSubscription() {
        val stored = apps.map { if (it.id == "app2") it.copy(isInWishlist = true) else it }
        val viewModel = AppDetailsViewModel("app2", catalog, FakeAppDetailsRepository(stored))

        assertTrue(content(viewModel).isInWishlist)
    }

    @Test
    fun flowError_switchesStateToError() {
        val repository = FakeAppDetailsRepository(apps).apply { observeError = IllegalStateException("db") }

        val viewModel = AppDetailsViewModel("app1", catalog, repository)

        assertEquals(AppDetailsState.Error, viewModel.state.value)
    }

    @Test
    fun unknownApp_staysNotFoundAndDoesNotSubscribe() {
        val repository = FakeAppDetailsRepository(apps)

        val viewModel = AppDetailsViewModel("unknown", catalog, repository)

        assertEquals(AppDetailsState.NotFound, viewModel.state.value)
        assertTrue(repository.observedIds.isEmpty())
    }
}
