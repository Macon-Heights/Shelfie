package me.alexandervortex.shelfie.domain.model

data class ProgressModel(
    val position: ReadingPosition = ReadingPosition(),
    val elements: Int = 0,
)
