package me.alexandervortex.shelfie.data.parser

import me.alexandervortex.shelfie.domain.model.BookDocument
import me.alexandervortex.shelfie.domain.model.BookNode
import me.alexandervortex.shelfie.domain.model.InlineNode
import me.alexandervortex.shelfie.domain.model.RichText
import org.jsoup.nodes.Element

/** Resolve a book-internal link relative to the XHTML resource containing it. */
internal fun resolveBookLink(resource: String, href: String): String? {
    val target = href.trim().split("#", limit = 2)
    if (target.size != 2 || target[1].isBlank()) return null
    val relative = target[0]
    if (relative.contains(":") || relative.startsWith("//")) return null
    if (resource == "fb2") return if (relative.isBlank()) "fb2#${target[1]}" else null

    val segments = mutableListOf<String>()
    val path = if (relative.isBlank()) resource else
        resource.substringBeforeLast("/", "").let { parent ->
            if (parent.isBlank()) relative else "$parent/$relative"
        }
    for (segment in path.split("/")) {
        when (segment) {
            "", "." -> Unit
            ".." -> if (segments.isNotEmpty()) segments.removeAt(segments.lastIndex) else return null
            else -> segments.add(segment)
        }
    }
    return "${segments.joinToString("/")}#${target[1]}"
}

/** Keep the original source IDs; scope them by resource to avoid EPUB collisions. */
internal fun BookDocument.inResource(resource: String): BookDocument =
    copy(children = children.map { it.inResource(resource) })

private fun BookNode.inResource(resource: String): BookNode {
    val qualifiedId = if (id.startsWith("node:")) "$resource@$id" else "$resource#$id"
    return when (this) {
        is BookNode.Section -> copy(
            id = qualifiedId,
            title = title?.inResource(resource),
            children = children.map { it.inResource(resource) },
        )
        is BookNode.Paragraph -> copy(id = qualifiedId, content = content.inResource(resource))
        is BookNode.Heading -> copy(id = qualifiedId, content = content.inResource(resource))
        is BookNode.Image -> copy(id = qualifiedId)
        is BookNode.Group -> copy(id = qualifiedId, children = children.map { it.inResource(resource) })
        is BookNode.EmptyLine -> copy(id = qualifiedId)
    }
}

private fun RichText.inResource(resource: String) = copy(
    parts = parts.map { part ->
        if (part is InlineNode.Text && part.link != null) {
            part.copy(link = resolveBookLink(resource, part.link) ?: part.link)
        } else part
    }
)

/** Index actual author-provided anchors, never generated DOM paths. */
internal fun Element.noteAnchors(resource: String): Map<String, String> =
    getAllElements().mapNotNull { element ->
        val id = element.attr("id").ifBlank { element.attr("xml:id") }
        if (id.isBlank()) return@mapNotNull null

        val blocks = element.children().filter {
            it.tagName() in setOf("title", "p", "li", "subtitle")
        }
        val text = (if (blocks.isNotEmpty()) blocks.joinToString("\n") { it.text() }
            else element.text()).trim()
        text.takeIf(String::isNotBlank)?.let { "$resource#$id" to it }
    }.toMap()
