package org.simpleapp.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import org.simpleapp.data.local.AppDetailsDao
import org.simpleapp.data.mapper.toDomain
import org.simpleapp.data.mapper.toEntity
import org.simpleapp.domain.model.AppInfo
import org.simpleapp.domain.repository.AppCatalogRepository
import org.simpleapp.domain.repository.AppDetailsRepository

class AppDetailsRepositoryImpl(
    private val appDetailsDao: AppDetailsDao,
    private val catalogRepository: AppCatalogRepository
) : AppDetailsRepository {

    override fun observeAppDetails(id: String): Flow<AppInfo> =
        appDetailsDao.getAppDetails(id)
            .onStart { ensureSaved(id) }
            .filterNotNull()
            // В Room снимки не хранятся — берём их из каталога.
            .map { it.toDomain().copy(screenshots = catalogRepository.getAppById(id)?.screenshots.orEmpty()) }

    override suspend fun toggleWishlist(id: String) {
        ensureSaved(id)
        val currentEntity = appDetailsDao.getAppDetails(id).first()
        currentEntity?.let {
            appDetailsDao.updateWishlistStatus(id, !it.isInWishlist)
        }
    }

    /** Кладёт приложение из каталога в БД, если его там ещё нет (wishlist-статус не трогает). */
    private suspend fun ensureSaved(id: String) {
        catalogRepository.getAppById(id)?.let { appDetailsDao.insertIfAbsent(it.toEntity()) }
    }
}
