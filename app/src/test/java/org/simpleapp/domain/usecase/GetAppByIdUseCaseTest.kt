package org.simpleapp.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.simpleapp.fake.FakeAppCatalogRepository
import org.simpleapp.testutil.appInfo
import org.simpleapp.testutil.appInfos

class GetAppByIdUseCaseTest {

    @Test
    fun invoke_returnsAppWithGivenId() {
        val useCase = GetAppByIdUseCase(FakeAppCatalogRepository(apps = appInfos(5)))

        assertEquals(appInfo("app4"), useCase("app4"))
    }

    @Test
    fun invoke_returnsNullForUnknownId() {
        val useCase = GetAppByIdUseCase(FakeAppCatalogRepository(apps = appInfos(5)))

        assertNull(useCase("unknown"))
    }

    @Test
    fun invoke_returnsNullForEmptyIdWithoutAskingRepository() {
        val repository = FakeAppCatalogRepository(apps = appInfos(5))

        assertNull(GetAppByIdUseCase(repository)(""))
        assertEquals(0, repository.getAppByIdCalls)
    }

    @Test
    fun invoke_returnsNullForBlankIdWithoutAskingRepository() {
        val repository = FakeAppCatalogRepository(apps = appInfos(5))

        assertNull(GetAppByIdUseCase(repository)("   "))
        assertEquals(0, repository.getAppByIdCalls)
    }

    @Test
    fun invoke_doesNotTrimId() {
        val repository = FakeAppCatalogRepository(apps = appInfos(5))

        assertNull(GetAppByIdUseCase(repository)(" app1"))
        assertEquals(1, repository.getAppByIdCalls)
    }

    @Test
    fun invoke_returnsNullWhenCatalogIsEmpty() {
        val useCase = GetAppByIdUseCase(FakeAppCatalogRepository(apps = emptyList()))

        assertNull(useCase("app1"))
    }
}
