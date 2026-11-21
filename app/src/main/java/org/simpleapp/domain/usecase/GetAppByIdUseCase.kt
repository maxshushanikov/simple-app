package org.simpleapp.domain.usecase

import org.simpleapp.domain.model.AppInfo
import org.simpleapp.domain.repository.AppCatalogRepository

class GetAppByIdUseCase(
    private val repository: AppCatalogRepository
) {
    /** Пустой или состоящий из пробелов [id] — приложения нет, в репозиторий не ходим. */
    operator fun invoke(id: String): AppInfo? =
        if (id.isBlank()) null else repository.getAppById(id)
}
