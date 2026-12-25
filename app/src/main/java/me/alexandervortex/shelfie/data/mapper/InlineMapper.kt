package me.alexandervortex.shelfie.data.mapper

import kotlinx.coroutines.yield
import me.alexandervortex.shelfie.data.parser.ext.firstNonBlankAttribute
import me.alexandervortex.shelfie.domain.model.InlineNode
import me.alexandervortex.shelfie.domain.model.RichText
import me.alexandervortex.shelfie.domain.model.TextStyleUIModel
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode

internal object InlineMapper {

    suspend fun mapRichText(element: Element): RichText? {
        return compactInline(
            mapInlineNodes(element.childNodes(), emptySet(), null)
        )
    }

    suspend fun mapTitle(element: Element): RichText? {
        val paragraphs = element.children()
            .filter { it.tagName().equals("p", ignoreCase = true) }

        if (paragraphs.isEmpty()) return mapRichText(element)

        val result = mutableListOf<InlineNode>()
        paragraphs.forEachIndexed { index, paragraph ->
            result += mapInlineNodes(paragraph.childNodes(), emptySet(), null)

            if (index != paragraphs.lastIndex) {
                result += InlineNode.LineBreak
            }
        }

        return compactInline(result)
    }

    private suspend fun mapInlineNodes(
        nodes: List<Node>,
        marks: Set<TextStyleUIModel>,
        link: String?,
    ): List<InlineNode> {
        val result = mutableListOf<InlineNode>()

        nodes.forEach { node ->
            yield()
            when (node) {
                is TextNode -> {
                    if (node.text().trim().isNotEmpty()) {
                        result += mapTextNode(node, marks, link)
                    }
                }

                is Element -> {
                    result += mapInlineElement(node, marks, link)
                }
            }
        }

        return result
    }

    suspend fun mapInlineElement(
        element: Element,
        marks: Set<TextStyleUIModel>,
        link: String?,
    ): List<InlineNode> {
        val tag = element.tagName().lowercase()
        if (tag == "br") return listOf(InlineNode.LineBreak)

        val mark = when (tag) {
            "strong", "b" -> TextStyleUIModel.Bold
            "emphasis", "em", "i" -> TextStyleUIModel.Italic
            "u" -> TextStyleUIModel.Underline
            "sub" -> TextStyleUIModel.Sub
            "sup" -> TextStyleUIModel.Sup
            "strike", "s", "del" -> TextStyleUIModel.Strikethrough
            "code", "tt" -> TextStyleUIModel.Monospace
            else -> null
        }

        val childLink = if (tag == "a") {
            element.firstNonBlankAttribute("href", "xlink:href", "l:href")
                .trim()
                .takeIf { it.isNotEmpty() } ?: link
        } else {
            link
        }

        // Unknown inline elements remain transparent.
        return mapInlineNodes(
            nodes = element.childNodes(),
            marks = mark?.let { marks + it } ?: marks,
            link = childLink,
        )
    }

    fun mapTextNode(
        node: TextNode,
        marks: Set<TextStyleUIModel>,
        link: String?,
    ): InlineNode.Text = InlineNode.Text(
        text = node.text(),
        marks = marks,
        link = link,
    )

    fun compactInline(source: List<InlineNode>): RichText? {
        if (source.isEmpty()) return null
        val result = mutableListOf<InlineNode>()

        source.forEach { node ->
            if (node is InlineNode.Text && node.text.isEmpty()) return@forEach

            val previous = result.lastOrNull()

            if (
                previous is InlineNode.Text &&
                node is InlineNode.Text &&
                previous.marks == node.marks &&
                previous.link == node.link
            ) {
                result[result.lastIndex] = previous.copy(text = previous.text + node.text)
            } else {
                result += node
            }
        }

        return result.takeIf { it.isNotEmpty() }?.let { RichText(parts = it) }
    }
}
