package org.simpleapp.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.simpleapp.domain.model.AppInfo
import org.simpleapp.domain.repository.AppDetailsRepository

class ObserveAppDetailsUseCase(
    private val repository: AppDetailsRepository
) {
    operator fun invoke(id: String): Flow<AppInfo> = repository.observeAppDetails(id)
}
