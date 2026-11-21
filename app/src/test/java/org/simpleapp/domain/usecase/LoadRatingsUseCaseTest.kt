package org.simpleapp.domain.usecase

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.simpleapp.fake.FakeAppCatalogRepository

class LoadRatingsUseCaseTest {

    private val ratings = mapOf("a" to 3.5f, "b" to 4.0f, "c" to 5.0f)

    @Test
    fun invoke_inSequentialMode_usesSequentialLoading() = runTest {
        val repository = FakeAppCatalogRepository(ratings = ratings)

        LoadRatingsUseCase(repository)(listOf("a", "b"), parallel = false)

        assertEquals(listOf(listOf("a", "b")), repository.sequentialRequests)
        assertTrue(repository.parallelRequests.isEmpty())
    }

    @Test
    fun invoke_inParallelMode_usesParallelLoading() = runTest {
        val repository = FakeAppCatalogRepository(ratings = ratings)

        LoadRatingsUseCase(repository)(listOf("a", "b"), parallel = true)

        assertEquals(listOf(listOf("a", "b")), repository.parallelRequests)
        assertTrue(repository.sequentialRequests.isEmpty())
    }

    @Test
    fun invoke_returnsRatingsFromRepository() = runTest {
        val useCase = LoadRatingsUseCase(FakeAppCatalogRepository(ratings = ratings))

        assertEquals(ratings, useCase(listOf("a", "b", "c"), parallel = true))
        assertEquals(ratings, useCase(listOf("a", "b", "c"), parallel = false))
    }

    @Test
    fun invoke_returnsEmptyMapForEmptyIdsInBothModes() = runTest {
        val repository = FakeAppCatalogRepository(ratings = ratings)
        val useCase = LoadRatingsUseCase(repository)

        assertTrue(useCase(emptyList(), parallel = true).isEmpty())
        assertTrue(useCase(emptyList(), parallel = false).isEmpty())
    }

    @Test
    fun invoke_doesNotAskRepositoryForEmptyIds() = runTest {
        val repository = FakeAppCatalogRepository(ratings = ratings)
        val useCase = LoadRatingsUseCase(repository)

        useCase(emptyList(), parallel = true)
        useCase(emptyList(), parallel = false)

        assertTrue(repository.parallelRequests.isEmpty())
        assertTrue(repository.sequentialRequests.isEmpty())
    }

    @Test
    fun invoke_requestsDuplicateIdsOnlyOnce() = runTest {
        val repository = FakeAppCatalogRepository(ratings = ratings)

        LoadRatingsUseCase(repository)(listOf("a", "b", "a", "c", "b"), parallel = false)

        assertEquals(listOf(listOf("a", "b", "c")), repository.sequentialRequests)
    }

    @Test
    fun invoke_keepsOrderOfIds() = runTest {
        val repository = FakeAppCatalogRepository(ratings = ratings)

        val result = LoadRatingsUseCase(repository)(listOf("c", "a", "b"), parallel = true)

        assertEquals(listOf("c", "a", "b"), repository.parallelRequests.single())
        assertEquals(listOf("c", "a", "b"), result.keys.toList())
    }
}
