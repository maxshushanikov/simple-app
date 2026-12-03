package org.simpleapp.fake

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.update
import org.simpleapp.domain.model.AppInfo
import org.simpleapp.domain.repository.AppDetailsRepository

/** Репозиторий для тестов use case'ов и ViewModel. Если задан [observeError], подписка падает с ним. */
class FakeAppDetailsRepository(
    initial: List<AppInfo> = emptyList()
) : AppDetailsRepository {

    private val apps = MutableStateFlow(initial.associateBy { it.id })

    var observeError: Throwable? = null

    val observedIds = mutableListOf<String>()
    val toggledIds = mutableListOf<String>()

    override fun observeAppDetails(id: String): Flow<AppInfo> {
        observedIds += id
        val error = observeError
        return if (error != null) {
            flow { throw error }
        } else {
            apps.mapNotNull { it[id] }
        }
    }

    override suspend fun toggleWishlist(id: String) {
        toggledIds += id
        apps.update { current ->
            current[id]?.let { current + (id to it.copy(isInWishlist = !it.isInWishlist)) } ?: current
        }
    }
}
