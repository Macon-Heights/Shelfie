package me.alexandervortex.shelfie.feature.viewer.model

import me.alexandervortex.shelfie.domain.model.ImageModel

sealed interface UI {

    data object EmptyLine : UI

    data class Image(
        val image: ImageModel,
    ) : UI

    data class ComplexText(
        val parts: List<StyledText>,
        val id: String? = null,
    ) : UI

    data object Skeleton : UI

    data class Heading(
        val level: Int,
        val content: ComplexText,
        val id: String? = null,
    ) : UI
}