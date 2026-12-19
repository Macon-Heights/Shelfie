package me.alexandervortex.shelfie.domain.model.ext

import me.alexandervortex.shelfie.domain.model.BookDocument
import me.alexandervortex.shelfie.domain.model.BookNode

/** The EPUB spine wrapper is synthetic and has no source anchor. */
fun BookDocument.toSpineSection(): BookNode.Section {
    val firstHeading = children.firstOrNull() as? BookNode.Heading
    return BookNode.Section(
        title = firstHeading?.content,
        children = if (firstHeading != null) children.drop(1) else children,
        titleAnchor = firstHeading?.anchor,
    )
}
