package me.alexandervortex.shelfie.feature.update

interface AppUpdater {
    suspend fun getAvailableUpdate(currentVersion: String): AppUpdate?
    fun downloadAndInstall(update: AppUpdate)
}
