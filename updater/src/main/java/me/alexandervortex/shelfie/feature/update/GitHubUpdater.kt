package me.alexandervortex.shelfie.feature.update

import javax.inject.Inject

class GitHubUpdater @Inject constructor(
    private val repository: UpdateRepository,
    private val manager: UpdateManager,
) : AppUpdater {

    override suspend fun getAvailableUpdate(currentVersion: String): AppUpdate? =
        repository.getAvailableUpdate(currentVersion)

    override fun downloadAndInstall(update: AppUpdate) =
        manager.downloadAndInstall(update)
}
