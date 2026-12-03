package com.devcodex.app.core.di

import android.content.Context
import com.devcodex.app.core.common.DefaultDispatcherProvider
import com.devcodex.app.core.common.DispatcherProvider
import com.devcodex.app.data.handbook.AndroidAssetTextReader
import com.devcodex.app.data.handbook.AssetHandbookRepository
import com.devcodex.app.data.preferences.DataStorePreferencesRepository
import com.devcodex.app.data.preferences.DataStoreUserProgressRepository
import com.devcodex.app.domain.repository.HandbookRepository
import com.devcodex.app.domain.repository.PreferencesRepository
import com.devcodex.app.domain.repository.UserProgressRepository

/**
 * Application-scoped dependency graph contract for manual dependency injection.
 */
interface AppContainer {
    val dispatchers: DispatcherProvider
    val preferencesRepository: PreferencesRepository
    val handbookRepository: HandbookRepository
    val userProgressRepository: UserProgressRepository
}

/**
 * Default production [AppContainer] instantiating application-scoped singletons lazily.
 */
class DefaultAppContainer(context: Context) : AppContainer {

    private val appContext: Context = context.applicationContext

    override val dispatchers: DispatcherProvider by lazy {
        DefaultDispatcherProvider()
    }

    override val preferencesRepository: PreferencesRepository by lazy {
        DataStorePreferencesRepository(appContext)
    }

    override val handbookRepository: HandbookRepository by lazy {
        AssetHandbookRepository(
            assetReader = AndroidAssetTextReader(appContext),
            dispatchers = dispatchers
        )
    }

    override val userProgressRepository: UserProgressRepository by lazy {
        DataStoreUserProgressRepository(appContext)
    }
}
