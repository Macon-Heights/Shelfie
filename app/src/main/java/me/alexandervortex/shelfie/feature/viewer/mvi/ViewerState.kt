package me.alexandervortex.shelfie.feature.viewer.mvi

import me.alexandervortex.shelfie.feature.playback.MediaServiceState
import me.alexandervortex.shelfie.feature.viewer.model.BookUIModel

data class ViewerState(
    val book: BookUIModel? = null,
    val serviceState: MediaServiceState = MediaServiceState(),
    val isMenuVisible: Boolean = true,
    val isSectionsVisible: Boolean = false,
    val isSettingsVisible: Boolean = false,
    val error: String = "",
)