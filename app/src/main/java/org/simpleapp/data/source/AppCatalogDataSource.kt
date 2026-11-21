package org.simpleapp.data.source

import org.simpleapp.data.model.AppDto

interface AppCatalogDataSource {
    fun getApps(): List<AppDto>

    suspend fun getRating(id: String): Float
}
