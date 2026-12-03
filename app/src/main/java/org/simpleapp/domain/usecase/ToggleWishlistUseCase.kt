package org.simpleapp.domain.usecase

import org.simpleapp.domain.repository.AppDetailsRepository

class ToggleWishlistUseCase(
    private val repository: AppDetailsRepository
) {
    suspend operator fun invoke(id: String) = repository.toggleWishlist(id)
}
