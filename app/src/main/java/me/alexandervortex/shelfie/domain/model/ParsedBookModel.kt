package me.alexandervortex.shelfie.domain.model

data class ParsedBookModel(
    val titleInfo: PreviewBookModel,
    val document: BookDocument,
)