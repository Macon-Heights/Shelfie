package me.alexandervortex.shelfie.feature.viewer

import me.alexandervortex.shelfie.domain.model.BookNode
import me.alexandervortex.shelfie.domain.model.ProgressBookModel
import me.alexandervortex.shelfie.domain.model.RichText
import me.alexandervortex.shelfie.feature.viewer.mapper.toComplexText
import me.alexandervortex.shelfie.feature.viewer.model.BookUIModel
import me.alexandervortex.shelfie.feature.viewer.model.UI
import javax.inject.Inject

class ViewerUIFactory
@Inject constructor() {

    fun getBookUIModel(model: ProgressBookModel?): BookUIModel? {
        return model?.let { book ->
            BookUIModel(
                id = book.id,
                localPath = book.localPath,
                titleInfo = book.book.titleInfo,
                elements = book.book.document.children.flatMap(::mapBookNode),
                progressIndex = book.progress.progressIndex,
                progressOffset = book.progress.progressOffset,
            )
        }
    }

    private fun mapBookNode(node: BookNode): List<UI> = when (node) {
        is BookNode.Section -> mapSection(4, node)
        is BookNode.Paragraph -> listOf(node.content.toComplexText())
        is BookNode.Heading -> listOf(
            UI.Heading(node.level, node.content.toComplexText(includeLineBreaks = false))
        )
        is BookNode.Image -> listOf(UI.Image(node.image))
        is BookNode.Group -> node.children.flatMap(::mapBookNode)
        is BookNode.EmptyLine -> listOf(UI.EmptyLine)
    }

    private fun mapSection(level: Int, node: BookNode.Section): List<UI> {
        val title = node.title?.let { rich ->
            UI.Heading(level, rich.toComplexText(includeLineBreaks = false))
        }
        val children = node.children.flatMap(::mapBookNode)
        return if (title != null) listOf(title) + children else children
    }
}
