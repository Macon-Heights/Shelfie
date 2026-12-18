package me.alexandervortex.shelfie.feature.viewer.model

import me.alexandervortex.shelfie.domain.model.ImageModel

sealed interface UI {
    /** Source identity for book items; absent only on placeholders and preview items. */
    val nodeId: String? get() = null

    data class EmptyLine(override val nodeId: String? = null) : UI

    data class Image(
        val image: ImageModel,
        override val nodeId: String? = null,
    ) : UI

    data class ComplexText(
        val parts: List<StyledText>,
        override val nodeId: String? = null,
    ) : UI

    data object Skeleton : UI

    data class Heading(
        val level: Int,
        val content: ComplexText,
        override val nodeId: String? = null,
    ) : UI
}
