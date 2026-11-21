package org.simpleapp.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.simpleapp.fake.FakeAppCatalogRepository
import org.simpleapp.testutil.appInfos

class GetAppsUseCaseTest {

    @Test
    fun invoke_returnsAllAppsFromRepository() {
        val apps = appInfos(5)

        val result = GetAppsUseCase(FakeAppCatalogRepository(apps = apps))()

        assertEquals(apps, result)
    }

    @Test
    fun invoke_returnsEmptyListWhenRepositoryIsEmpty() {
        val result = GetAppsUseCase(FakeAppCatalogRepository(apps = emptyList()))()

        assertTrue(result.isEmpty())
    }

    @Test
    fun invoke_keepsRepositoryOrder() {
        val apps = appInfos(4).reversed()

        val result = GetAppsUseCase(FakeAppCatalogRepository(apps = apps))()

        assertEquals(apps.map { it.id }, result.map { it.id })
    }

    @Test
    fun invoke_returnsRepositoryListWithoutCopying() {
        val apps = appInfos(3)

        val result = GetAppsUseCase(FakeAppCatalogRepository(apps = apps))()

        assertSame(apps, result)
    }

    @Test
    fun invoke_asksRepositoryOnEveryCall() {
        val repository = FakeAppCatalogRepository(apps = appInfos(2))
        val useCase = GetAppsUseCase(repository)

        useCase()
        useCase()

        assertEquals(2, repository.getAppsCalls)
        assertEquals(0, repository.getShowcaseAppsCalls)
    }
}
