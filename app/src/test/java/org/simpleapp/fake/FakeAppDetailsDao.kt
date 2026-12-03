package org.simpleapp.fake

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import org.simpleapp.data.local.AppDetailsDao
import org.simpleapp.data.local.AppDetailsEntity

/** DAO в памяти: как и Room, эмитит заново при каждом изменении таблицы. */
class FakeAppDetailsDao(
    initial: List<AppDetailsEntity> = emptyList()
) : AppDetailsDao {

    private val rows = MutableStateFlow(initial.associateBy { it.id })

    override fun getAppDetails(id: String): Flow<AppDetailsEntity?> = rows.map { it[id] }

    override suspend fun insertIfAbsent(entity: AppDetailsEntity) {
        rows.update { current ->
            if (entity.id in current) current else current + (entity.id to entity)
        }
    }

    override suspend fun updateWishlistStatus(id: String, isInWishlist: Boolean) {
        rows.update { current ->
            current[id]?.let { current + (id to it.copy(isInWishlist = isInWishlist)) } ?: current
        }
    }
}
