package org.simpleapp.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.simpleapp.fake.FakeAppCatalogRepository
import org.simpleapp.testutil.appInfos

class GetShowcaseAppsUseCaseTest {

    @Test
    fun invoke_returnsShowcaseAppsFromRepository() {
        val all = appInfos(12)
        val showcase = all.take(9)

        val result = GetShowcaseAppsUseCase(
            FakeAppCatalogRepository(apps = all, showcaseApps = showcase)
        )()

        assertEquals(showcase, result)
    }

    @Test
    fun invoke_doesNotReturnWholeCatalogWhenShowcaseIsSmaller() {
        val all = appInfos(12)

        val result = GetShowcaseAppsUseCase(
            FakeAppCatalogRepository(apps = all, showcaseApps = all.take(9))
        )()

        assertEquals(9, result.size)
    }

    @Test
    fun invoke_returnsEmptyListWhenShowcaseIsEmpty() {
        val result = GetShowcaseAppsUseCase(
            FakeAppCatalogRepository(apps = appInfos(3), showcaseApps = emptyList())
        )()

        assertTrue(result.isEmpty())
    }

    @Test
    fun invoke_usesShowcaseMethodOnly() {
        val repository = FakeAppCatalogRepository(apps = appInfos(3))

        GetShowcaseAppsUseCase(repository)()

        assertEquals(1, repository.getShowcaseAppsCalls)
        assertEquals(0, repository.getAppsCalls)
    }

    @Test
    fun invoke_asksRepositoryOnEveryCall() {
        val repository = FakeAppCatalogRepository(apps = appInfos(3))
        val useCase = GetShowcaseAppsUseCase(repository)

        useCase()
        useCase()
        useCase()

        assertEquals(3, repository.getShowcaseAppsCalls)
    }
}
