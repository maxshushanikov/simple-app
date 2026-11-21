package org.simpleapp.domain.usecase

import org.simpleapp.domain.repository.AppCatalogRepository

class LoadRatingsUseCase(
    private val repository: AppCatalogRepository
) {
    /**
     * Загружает рейтинги для [ids]. Повторяющиеся id запрашиваются один раз,
     * для пустого списка обращения к репозиторию нет.
     */
    suspend operator fun invoke(ids: List<String>, parallel: Boolean): Map<String, Float> {
        val uniqueIds = ids.distinct()
        if (uniqueIds.isEmpty()) return emptyMap()

        return if (parallel) {
            repository.loadRatingsInParallel(uniqueIds)
        } else {
            repository.loadRatingsSequentially(uniqueIds)
        }
    }
}
