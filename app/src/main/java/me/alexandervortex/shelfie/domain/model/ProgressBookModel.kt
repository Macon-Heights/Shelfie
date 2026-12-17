package me.alexandervortex.shelfie.domain.model

data class ProgressBookModel(
    val id: String,
    val localPath: String,
    val progress: ProgressModel,
    val book: ParsedBookModel
)