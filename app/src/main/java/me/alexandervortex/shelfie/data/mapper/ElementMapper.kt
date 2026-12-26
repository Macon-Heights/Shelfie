package me.alexandervortex.shelfie.data.mapper

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import me.alexandervortex.shelfie.domain.model.BookDocument
import me.alexandervortex.shelfie.domain.model.BookNode
import me.alexandervortex.shelfie.domain.model.ByteImageModel
import me.alexandervortex.shelfie.domain.model.Footnote
import me.alexandervortex.shelfie.domain.model.GroupKind
import me.alexandervortex.shelfie.domain.model.InlineNode
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode
import javax.inject.Inject

class ElementMapper
@Inject constructor(
    private val inlineMapper: InlineMapper,
) {

    suspend fun map(
        root: Element?,
        binaries: Map<String, ByteArray>,
        footnotes: Map<String, Footnote> = emptyMap(),
    ): BookDocument = withContext(Dispatchers.Default) {
        if (root == null) {
            return@withContext BookDocument(emptyList())
        }

        BookDocument(
            children = mapNodes(
                nodes = root.childNodes(),
                binaries = binaries,
                parentPath = "root",
                footnotes = footnotes,
            )
        )
    }

    private suspend fun mapNodes(
        nodes: List<Node>,
        binaries: Map<String, ByteArray>,
        parentPath: String,
        footnotes: Map<String, Footnote>,
    ): List<BookNode> {

        val result = mutableListOf<BookNode>()
        val pendingInline = mutableListOf<InlineNode>()

        fun flushInline() {
            if (pendingInline.isEmpty()) return

            val content = inlineMapper.compactInline(pendingInline)

            if (content != null && content.plainText.isNotBlank()) {
                result += BookNode.Paragraph(
                    id = "$parentPath/text-${result.size}",
                    content = content,
                )
            }

            pendingInline.clear()
        }

        nodes.forEachIndexed { index, node ->
            yield()

            val path = "$parentPath/$index"

            when (node) {

                is TextNode -> {
                    pendingInline += inlineMapper.mapTextNode(
                        node = node,
                        marks = emptySet(),
                        link = null,
                    )
                }

                is Element -> {
                    if (isBlockElement(node)) {
                        flushInline()

                        mapBlock(
                            element = node,
                            binaries = binaries,
                            path = path,
                            footnotes = footnotes,
                        )?.let(result::add)
                    } else {
                        pendingInline += inlineMapper.mapInlineElement(
                            element = node,
                            footnotes = footnotes,
                            marks = emptySet(),
                            link = null,
                        )
                    }
                }
            }
        }

        flushInline()

        return result
    }

    private suspend fun mapBlock(
        element: Element,
        binaries: Map<String, ByteArray>,
        path: String,
        footnotes: Map<String, Footnote>,
    ): BookNode? {

        val tag = element.tagName().lowercase()
        val classes = element.classNames().map { it.lowercase() } // todo
        val id = elementId(element, path)

        fun isType(type: String) = tag == type || classes.any { it.contains(type) } // todo

        return when {

            tag == "section" || tag == "article" -> {
                mapSection(
                    element = element,
                    binaries = binaries,
                    path = path,
                    footnotes = footnotes,
                )
            }

            isType("subtitle") -> {
                inlineMapper.mapRichText(element, footnotes)?.let {
                    BookNode.Heading(
                        id = id,
                        level = 2,
                        content = it,
                    )
                }
            }

            // An EPUB title wrapper may contain several real headings.
            isType("title") && !tag.startsWith("h") &&
                    element.selectFirst("h1, h2, h3, h4, h5, h6") == null -> {
                inlineMapper.mapTitle(element, footnotes)?.let {
                    BookNode.Heading(
                        id = id,
                        level = 1,
                        content = it,
                    )
                }
            }

            tag.matches(Regex("h[1-6]")) -> {
                inlineMapper.mapRichText(element, footnotes)?.let {
                    BookNode.Heading(
                        id = id,
                        level = tag.substring(1).toInt(),
                        content = it,
                    )
                }
            }

            tag == "p" || classes.any { it == "p" || it == "paragraph" } -> {
                inlineMapper.mapRichText(element, footnotes)?.let {
                    BookNode.Paragraph(
                        id = id,
                        content = it
                    )
                }
            }

            tag == "image" || tag == "img" -> {
                image(element, binaries)?.let {
                    BookNode.Image(
                        id = id,
                        image = it,
                    )
                }
            }

            tag == "empty-line" -> {
                BookNode.EmptyLine(id)
            }

            tag == "blockquote" || tag == "cite" -> {
                mapGroup(
                    element = element,
                    binaries = binaries,
                    path = path,
                    kind = GroupKind.Quote,
                    footnotes = footnotes,
                )
            }

            tag == "poem" -> {
                mapGroup(
                    element = element,
                    binaries = binaries,
                    path = path,
                    kind = GroupKind.Poem,
                    footnotes = footnotes,
                )
            }

            tag == "stanza" -> {
                mapGroup(
                    element = element,
                    binaries = binaries,
                    path = path,
                    kind = GroupKind.Stanza,
                    footnotes = footnotes,
                )
            }

            tag == "epigraph" || "epigraph" in classes -> {
                mapGroup(
                    element = element,
                    binaries = binaries,
                    path = path,
                    kind = GroupKind.Epigraph,
                    footnotes = footnotes,
                )
            }

            else -> {
                mapGroup(
                    element = element,
                    binaries = binaries,
                    path = path,
                    kind = GroupKind.Other(tag),
                    footnotes = footnotes,
                )
            }
        }
    }

    private suspend fun mapSection(
        element: Element,
        binaries: Map<String, ByteArray>,
        path: String,
        footnotes: Map<String, Footnote>,
    ): BookNode.Section {

        val titleElement = element.children()
            .firstOrNull { child ->
                val tag = child.tagName().lowercase()

                tag == "title" ||
                        tag == "subtitle" ||
                        tag.matches(Regex("h[1-6]"))
            }

        val title = titleElement?.let {
            inlineMapper.mapTitle(it, footnotes)
        }

        val children = mapNodes(
            nodes = element.childNodes()
                .filterNot { it === titleElement },
            binaries = binaries,
            parentPath = path,
            footnotes = footnotes,
        )

        return BookNode.Section(
            id = elementId(element, path),
            title = title,
            children = children,
        )
    }

    private suspend fun mapGroup(
        element: Element,
        binaries: Map<String, ByteArray>,
        path: String,
        kind: GroupKind,
        footnotes: Map<String, Footnote>,
    ): BookNode? {
        val children = mapNodes(
            nodes = element.childNodes(),
            binaries = binaries,
            parentPath = path,
            footnotes = footnotes,
        )

        return if (kind is GroupKind.Other && children.size < 2) {
            children.firstOrNull()
        } else {
            BookNode.Group(
                id = elementId(element, path),
                kind = kind,
                children = children,
            )
        }
    }

    private fun image(
        element: Element,
        binaries: Map<String, ByteArray>,
    ): ByteImageModel? {

        val ref = element.attr("src")
            .ifBlank { element.attr("xlink:href") }
            .ifBlank { element.attr("l:href") }
            .ifBlank { element.attr("href") }
            .removePrefix("#")
            .trim()

        if (ref.isBlank()) return null

        val bytes = binaries[ref]
            ?: binaries[ref.substringAfterLast("/")]

        return bytes?.let {
            ByteImageModel(it)
        }
    }

    private fun elementId(
        element: Element,
        path: String,
    ): String {

        return element.attr("id")
            .ifBlank { element.attr("xml:id") }
            .ifBlank { "node:$path" }
    }

    private fun isBlockElement(
        element: Element,
    ): Boolean {
        val tag = element.tagName().lowercase()
        val classes = element.classNames().map { it.lowercase() }

        if (tag in BLOCK_TAGS || tag.matches(Regex("h[1-6]"))) {
            return true
        }

        if (classes.any { it.contains("title") || it.contains("subtitle") || it == "p" || it == "paragraph" }) {
            return true
        }

        return element.children().any { isBlockElement(it) }
    }

    private companion object {

        val BLOCK_TAGS = setOf(
            "section",
            "article",
            "div",
            "p",
            "title",
            "subtitle",
            "image",
            "img",
            "empty-line",
            "blockquote",
            "cite",
            "poem",
            "stanza",
            "epigraph",
        )
    }
}