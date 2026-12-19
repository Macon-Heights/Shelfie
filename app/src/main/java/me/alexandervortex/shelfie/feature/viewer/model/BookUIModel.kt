package me.alexandervortex.shelfie.feature.viewer.model

import me.alexandervortex.shelfie.domain.model.PreviewBookModel
import me.alexandervortex.shelfie.domain.model.ReadingPosition

data class BookUIModel(
    val id: String,
    val localPath: String,
    val titleInfo: PreviewBookModel,
    val elements: List<UI>,
    val readingPosition: ReadingPosition = ReadingPosition(),
    val footnotes: Map<String, String> = emptyMap(),
)