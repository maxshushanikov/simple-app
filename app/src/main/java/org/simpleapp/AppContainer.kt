package org.simpleapp

import android.content.Context
import org.simpleapp.data.local.AppDatabase
import org.simpleapp.data.repository.AppCatalogRepositoryImpl
import org.simpleapp.data.repository.AppDetailsRepositoryImpl
import org.simpleapp.data.source.AppCatalogLocalDataSource
import org.simpleapp.domain.repository.AppCatalogRepository
import org.simpleapp.domain.repository.AppDetailsRepository

object AppContainer {
    private lateinit var appContext: Context

    /** Вызывается один раз из [SimpleApp.onCreate]: Room нужен Context. */
    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private val database: AppDatabase by lazy { AppDatabase.create(appContext) }

    val appCatalogRepository: AppCatalogRepository by lazy {
        AppCatalogRepositoryImpl(AppCatalogLocalDataSource())
    }

    val appDetailsRepository: AppDetailsRepository by lazy {
        AppDetailsRepositoryImpl(database.appDetailsDao(), appCatalogRepository)
    }
}
