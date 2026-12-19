package me.alexandervortex.shelfie.domain.model.ext

import me.alexandervortex.shelfie.domain.model.BookDocument
import me.alexandervortex.shelfie.domain.model.BookNode

fun BookDocument.toSpineSection(
    id: String,
): BookNode.Section {

    val firstHeading = children
        .firstOrNull() as? BookNode.Heading

    return BookNode.Section(
        id = firstHeading?.id ?: "epub:$id",
        title = firstHeading?.content,
        children = if (firstHeading != null) {
            children.drop(1)
        } else {
            children
        },
    )
}