package me.alexandervortex.shelfie.feature.viewer

import me.alexandervortex.shelfie.domain.model.BookNode
import me.alexandervortex.shelfie.domain.model.Footnote
import me.alexandervortex.shelfie.domain.model.GroupKind
import me.alexandervortex.shelfie.domain.model.InlineNode
import me.alexandervortex.shelfie.domain.model.ProgressBookModel
import me.alexandervortex.shelfie.domain.model.RichText
import me.alexandervortex.shelfie.feature.viewer.model.BookUIModel
import me.alexandervortex.shelfie.feature.viewer.model.StyledText
import me.alexandervortex.shelfie.domain.model.TextStyleUIModel
import me.alexandervortex.shelfie.feature.viewer.model.UI
import javax.inject.Inject

class ViewerUIFactory
@Inject constructor() {

    fun getBookUIModel(
        model: ProgressBookModel?
    ): BookUIModel? {
        val result = model?.let {
            val document = model.book.document
            val elements = document.children.flatMap { mapBookNode(it, document.footnotes) }
            BookUIModel(
                id = model.id,
                localPath = model.localPath,
                titleInfo = model.book.titleInfo,
                elements = elements,
                readingPosition = model.progress.position.within(
                    elements.size
                )
            )
        }
        return result
    }

    private fun mapBookNode(node: BookNode, footnotes: Map<String, Footnote>): List<UI> {
        return when (node) {
            is BookNode.Section -> mapSection(4, node, footnotes)
            is BookNode.Paragraph -> mapParagraph(node.content, footnotes)
            is BookNode.Heading -> mapHeading(node, footnotes)
            is BookNode.Image -> listOf(UI.Image(node.image))
            is BookNode.Group -> {
                val children = node.children.flatMap { mapBookNode(it, footnotes) }
                if (node.kind == GroupKind.Epigraph) {
                    children.map { if (it is UI.ComplexText) it.copy(isCompact = true) else it }
                } else {
                    children
                }
            }
            is BookNode.EmptyLine -> listOf(UI.EmptyLine)
        }
    }

    private fun mapParagraph(content: RichText, footnotes: Map<String, Footnote>): List<UI> {
        return listOf(
            UI.ComplexText(
                parts = content.parts.mapNotNull { node ->
                    when (node) {
                        is InlineNode.Text -> mapInlineText(node, footnotes)

                        InlineNode.LineBreak -> StyledText(emptySet(), "\n")
                    }
                }
            )
        )
    }

    private fun mapInlineText(node: InlineNode.Text, footnotes: Map<String, Footnote>): StyledText {
        val marks = if (node.link != null) {
            node.marks + TextStyleUIModel.Link(node.link)
        } else {
            node.marks
        }
        return StyledText(marks, node.text, footnote = node.link?.let { footnotes[it] })
    }

    private fun mapHeading(node: BookNode.Heading, footnotes: Map<String, Footnote>): List<UI> {
        return listOf(
            UI.Heading(
                level = node.level,
                content = UI.ComplexText(
                    parts = node.content.parts.mapNotNull { inline ->
                        (inline as? InlineNode.Text)?.let {
                            mapInlineText(it, footnotes)
                        }
                    }
                )
            )
        )
    }

    private fun mapSection(level: Int, node: BookNode.Section, footnotes: Map<String, Footnote>): List<UI> {
        val title = node.title?.let { rich ->
            UI.Heading(
                level = level,
                content = UI.ComplexText(
                    parts = rich.parts.mapNotNull { inline ->
                        (inline as? InlineNode.Text)?.let {
                            mapInlineText(it, footnotes)
                        }
                    }
                )
            )
        }
        val children = node.children.flatMap { mapBookNode(it, footnotes) }
        return if (title != null) listOf(title) + children else children
    }
}