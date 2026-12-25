package me.alexandervortex.shelfie.feature.preview

import me.alexandervortex.shelfie.domain.model.PreviewBookModel

sealed interface PreviewScreenState {
    data object Loading : PreviewScreenState
    data class Content(val book: PreviewBookModel) : PreviewScreenState
    data object UnsupportedFormat : PreviewScreenState
    data object CannotOpen : PreviewScreenState
}
