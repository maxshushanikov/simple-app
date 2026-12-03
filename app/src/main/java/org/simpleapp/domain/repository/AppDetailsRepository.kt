package org.simpleapp.domain.repository

import kotlinx.coroutines.flow.Flow
import org.simpleapp.domain.model.AppInfo

interface AppDetailsRepository {
    /** Подписка на приложение из БД: эмитит заново при любом изменении, в том числе wishlist-статуса. */
    fun observeAppDetails(id: String): Flow<AppInfo>

    /** Переключает wishlist-статус приложения и сохраняет его в БД. */
    suspend fun toggleWishlist(id: String)
}
