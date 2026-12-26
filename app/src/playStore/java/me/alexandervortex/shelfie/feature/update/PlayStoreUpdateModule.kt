package me.alexandervortex.shelfie.feature.update

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PlayStoreUpdateModule {

    @Provides
    @Singleton
    fun provideAppUpdater(): AppUpdater = object : AppUpdater {
        override suspend fun getAvailableUpdate(currentVersion: String): AppUpdate? = null

        override fun downloadAndInstall(update: AppUpdate) = Unit
    }
}
