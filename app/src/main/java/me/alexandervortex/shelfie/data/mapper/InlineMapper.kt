package me.alexandervortex.shelfie.data.mapper

import kotlinx.coroutines.yield
import me.alexandervortex.shelfie.domain.model.Footnote
import me.alexandervortex.shelfie.domain.model.InlineNode
import me.alexandervortex.shelfie.domain.model.RichText
import me.alexandervortex.shelfie.domain.model.TextStyleUIModel
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode
import javax.inject.Inject

class InlineMapper
@Inject constructor() {

    internal suspend fun mapRichText(
        element: Element,
        footnotes: Map<String, Footnote>,
    ): RichText? {
        return compactInline(
            mapInlineNodes(
                nodes = element.childNodes(),
                footnotes = footnotes,
                marks = emptySet(),
                link = null,
            )
        )
    }

    internal suspend fun mapTitle(
        element: Element,
        footnotes: Map<String, Footnote>,
    ): RichText? {

        val paragraphs = element.children()
            .filter { it.tagName().equals("p", ignoreCase = true) }

        if (paragraphs.isEmpty()) {
            return mapRichText(element, footnotes)
        }

        val result = mutableListOf<InlineNode>()

        paragraphs.forEachIndexed { index, paragraph ->

            result += mapInlineNodes(
                nodes = paragraph.childNodes(),
                footnotes = footnotes,
                marks = emptySet(),
                link = null,
            )

            if (index != paragraphs.lastIndex) {
                result += InlineNode.LineBreak
            }
        }

        return compactInline(result)
    }

    private suspend fun mapInlineNodes(
        nodes: List<Node>,
        footnotes: Map<String, Footnote>,
        marks: Set<TextStyleUIModel>,
        link: String?,
    ): List<InlineNode> {

        val result = mutableListOf<InlineNode>()

        nodes.forEach { node ->
            yield()
            when (node) {

                is TextNode -> {
                    if (node.text().trim().isNotEmpty()) result += mapTextNode(
                        node = node,
                        marks = marks,
                        link = link,
                        footnote = link?.let { footnotes[it] },
                    )
                }

                is Element -> {
                    result += mapInlineElement(
                        element = node,
                        footnotes = footnotes,
                        marks = marks,
                        link = link,
                    )
                }
            }
        }

        return result
    }

    internal suspend fun mapInlineElement(
        element: Element,
        footnotes: Map<String, Footnote>,
        marks: Set<TextStyleUIModel>,
        link: String?,
    ): List<InlineNode> {

        val tag = element.tagName().lowercase()

        return when (tag) {

            "strong", "b" ->
                mapInlineNodes(
                    element.childNodes(),
                    footnotes,
                    marks + TextStyleUIModel.Bold,
                    link,
                )

            "emphasis", "em", "i" ->
                mapInlineNodes(
                    element.childNodes(),
                    footnotes,
                    marks + TextStyleUIModel.Italic,
                    link,
                )

            "u" ->
                mapInlineNodes(
                    element.childNodes(),
                    footnotes,
                    marks + TextStyleUIModel.Underline,
                    link,
                )

            "sub" ->
                mapInlineNodes(
                    element.childNodes(),
                    footnotes,
                    marks + TextStyleUIModel.Sub,
                    link,
                )

            "sup" ->
                mapInlineNodes(
                    element.childNodes(),
                    footnotes,
                    marks + TextStyleUIModel.Sup,
                    link,
                )

            "strike", "s", "del" ->
                mapInlineNodes(
                    element.childNodes(),
                    footnotes,
                    marks + TextStyleUIModel.Strikethrough,
                    link,
                )

            "code", "tt" ->
                mapInlineNodes(
                    element.childNodes(),
                    footnotes,
                    marks + TextStyleUIModel.Monospace,
                    link,
                )

            "a" -> {
                val href = href(element)

                mapInlineNodes(
                    nodes = element.childNodes(),
                    footnotes = footnotes,
                    marks = marks,
                    link = href ?: link,
                )
            }

            "br" -> {
                listOf(InlineNode.LineBreak)
            }

            else -> {
                // Unknown inline elements are transparent.
                // Their children are still preserved.
                mapInlineNodes(
                    nodes = element.childNodes(),
                    footnotes = footnotes,
                    marks = marks,
                    link = link,
                )
            }
        }
    }

    internal fun mapTextNode(
        node: TextNode,
        marks: Set<TextStyleUIModel>,
        link: String?,
        footnote: Footnote? = null,
    ): InlineNode.Text {

        return InlineNode.Text(
            text = node.text(),
            marks = marks,
            link = link,
            footnote = footnote,
        )
    }

    private fun href(
        element: Element,
    ): String? {

        return element.attr("href")
            .ifBlank { element.attr("xlink:href") }
            .ifBlank { element.attr("l:href") }
            .trim()
            .takeIf { it.isNotEmpty() }
    }

    internal fun compactInline(
        source: List<InlineNode>,
    ): RichText? {
        if (source.isEmpty()) return null
        val result = mutableListOf<InlineNode>()

        source.forEach { node ->
            if (node is InlineNode.Text && node.text.isEmpty()) return@forEach

            val previous = result.lastOrNull()

            if (
                previous is InlineNode.Text &&
                node is InlineNode.Text &&
                previous.marks == node.marks &&
                previous.link == node.link &&
                previous.footnote == node.footnote
            ) {
                result[result.lastIndex] = previous.copy(
                    text = previous.text + node.text
                )
            } else {
                result += node
            }
        }

        return if (result.isNotEmpty()) {
            RichText(parts = result)
        } else null
    }
}
