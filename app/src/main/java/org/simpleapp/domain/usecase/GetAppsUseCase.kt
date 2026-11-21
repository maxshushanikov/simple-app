package org.simpleapp.domain.usecase

import org.simpleapp.domain.model.AppInfo
import org.simpleapp.domain.repository.AppCatalogRepository

class GetAppsUseCase(
    private val repository: AppCatalogRepository
) {
    operator fun invoke(): List<AppInfo> = repository.getApps()
}
