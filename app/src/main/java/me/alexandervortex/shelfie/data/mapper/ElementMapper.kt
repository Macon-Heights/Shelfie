package me.alexandervortex.shelfie.data.mapper

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import me.alexandervortex.shelfie.data.parser.ext.firstNonBlankAttribute
import me.alexandervortex.shelfie.data.parser.ext.findImageBytes
import me.alexandervortex.shelfie.domain.model.BookDocument
import me.alexandervortex.shelfie.domain.model.BookNode
import me.alexandervortex.shelfie.domain.model.ByteImageModel
import me.alexandervortex.shelfie.domain.model.GroupKind
import me.alexandervortex.shelfie.domain.model.InlineNode
import org.jsoup.nodes.Element
import org.jsoup.nodes.Node
import org.jsoup.nodes.TextNode
import javax.inject.Inject

class ElementMapper
@Inject constructor() {

    suspend fun map(
        root: Element?,
        binaries: Map<String, ByteArray>,
    ): BookDocument = withContext(Dispatchers.Default) {
        if (root == null) {
            return@withContext BookDocument(emptyList())
        }

        BookDocument(
            children = mapNodes(
                nodes = root.childNodes(),
                binaries = binaries,
                parentPath = "root",
            )
        )
    }

    private suspend fun mapNodes(
        nodes: List<Node>,
        binaries: Map<String, ByteArray>,
        parentPath: String,
    ): List<BookNode> {

        val result = mutableListOf<BookNode>()
        val pendingInline = mutableListOf<InlineNode>()

        fun flushInline() {
            if (pendingInline.isEmpty()) return

            val content = InlineMapper.compactInline(pendingInline)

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
                    pendingInline += InlineMapper.mapTextNode(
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
                        )?.let(result::add)
                    } else {
                        pendingInline += InlineMapper.mapInlineElement(
                            element = node,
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
                )
            }

            isType("subtitle") -> {
                InlineMapper.mapRichText(element)?.let {
                    BookNode.Heading(
                        id = id,
                        level = 2,
                        content = it,
                    )
                }
            }

            isType("title") && !tag.startsWith("h") -> {
                InlineMapper.mapTitle(element)?.let {
                    BookNode.Heading(
                        id = id,
                        level = 1,
                        content = it,
                    )
                }
            }

            tag.matches(HEADING_TAG) -> {
                InlineMapper.mapRichText(element)?.let {
                    BookNode.Heading(
                        id = id,
                        level = tag.substring(1).toInt(),
                        content = it,
                    )
                }
            }

            tag == "p" || classes.any { it == "p" || it == "paragraph" } -> {
                InlineMapper.mapRichText(element)?.let {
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
                )
            }

            tag == "poem" -> {
                mapGroup(
                    element = element,
                    binaries = binaries,
                    path = path,
                    kind = GroupKind.Poem,
                )
            }

            tag == "stanza" -> {
                mapGroup(
                    element = element,
                    binaries = binaries,
                    path = path,
                    kind = GroupKind.Stanza,
                )
            }

            tag == "epigraph" -> {
                mapGroup(
                    element = element,
                    binaries = binaries,
                    path = path,
                    kind = GroupKind.Epigraph,
                )
            }

            else -> {
                mapGroup(
                    element = element,
                    binaries = binaries,
                    path = path,
                    kind = GroupKind.Other(tag),
                )
            }
        }
    }

    private suspend fun mapSection(
        element: Element,
        binaries: Map<String, ByteArray>,
        path: String,
    ): BookNode.Section {

        val titleElement = element.children()
            .firstOrNull { child ->
                val tag = child.tagName().lowercase()

                tag == "title" ||
                        tag == "subtitle" ||
                        tag.matches(HEADING_TAG)
            }

        val title = titleElement?.let {
            InlineMapper.mapTitle(it)
        }

        val children = mapNodes(
            nodes = element.childNodes()
                .filterNot { it === titleElement },
            binaries = binaries,
            parentPath = path,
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
    ): BookNode? {
        val children = mapNodes(
            nodes = element.childNodes(),
            binaries = binaries,
            parentPath = path,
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

        val ref = element.firstNonBlankAttribute("src", "xlink:href", "l:href", "href")
            .removePrefix("#")
            .trim()

        if (ref.isBlank()) return null

        return binaries.findImageBytes(ref)?.let(::ByteImageModel)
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

        if (tag in BLOCK_TAGS || tag.matches(HEADING_TAG)) {
            return true
        }

        if (classes.any { it.contains("title") || it.contains("subtitle") || it == "p" || it == "paragraph" }) {
            return true
        }

        return element.children().any { isBlockElement(it) }
    }

    private companion object {

        val HEADING_TAG = Regex("h[1-6]")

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