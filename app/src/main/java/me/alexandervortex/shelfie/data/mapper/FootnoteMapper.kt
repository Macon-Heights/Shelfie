package me.alexandervortex.shelfie.data.mapper

import me.alexandervortex.shelfie.domain.model.Footnote
import org.jsoup.nodes.Element
import java.io.IOException
import java.net.URI
import java.net.URISyntaxException
import javax.inject.Inject

class FootnoteMapper @Inject constructor() {

    fun mapFb2(document: Element): Map<String, Footnote> {
        return document.select("a").mapNotNull { link ->
            val href = link.linkHref()?.takeIf { it.startsWith("#") } ?: return@mapNotNull null
            val target = document.getElementById(href.removePrefix("#")) ?: return@mapNotNull null
            val inNotes = target.parents().any {
                it.tagName() == "body" && it.attr("name") in setOf("notes", "comments")
            }
            if (link.attr("type") != "note" && !inNotes) return@mapNotNull null

            noteText(target)?.let { href to Footnote(it) }
        }.toMap()
    }

    fun mapEpub(
        bodies: List<Element>,
        loadBody: (String) -> Element?,
    ): Map<String, Footnote> {
        val documents = mutableMapOf<String, Element?>()
        bodies.forEach { body -> documents[URI(body.baseUri()).path.removePrefix("/")] = body }
        val notes = mutableMapOf<String, Footnote>()

        bodies.forEach { body ->
            body.select("a[href]").forEach linkLoop@ { link ->
                val href = link.linkHref() ?: return@linkLoop
                if (!href.startsWith("epub:/") || href in notes) return@linkLoop
                val uri = try {
                    URI(href)
                } catch (_: URISyntaxException) {
                    return@linkLoop
                }
                val id = uri.fragment?.takeIf { it.isNotBlank() } ?: return@linkLoop
                val path = uri.path?.removePrefix("/") ?: return@linkLoop
                if (path !in documents) {
                    documents[path] = try {
                        loadBody(path)
                    } catch (_: IOException) {
                        null
                    }
                }
                val target = documents[path]?.getElementById(id) ?: return@linkLoop
                val note = generateSequence(target) { it.parent() }
                    .takeWhile { it.tagName() !in setOf("body", "html") }
                    .firstOrNull(::isNote)
                    ?: target.takeIf { it.selectFirst("a.note_anchor") != null }
                    ?: (if (isNoteReference(link)) {
                        if (target.tagName() == "a") target.parent() else target
                    } else null)
                    ?: return@linkLoop

                if (note.tagName() in setOf("body", "html")) return@linkLoop
                noteText(note)?.let { notes[href] = Footnote(it) }
            }
        }
        return notes
    }

    private fun isNoteReference(link: Element): Boolean {
        return "noteref" in link.attr("epub:type").split(' ') ||
            link.attr("role") == "doc-noteref" ||
            link.hasClass("noteref") || link.hasClass("footnote-ref")
    }

    private fun isNote(element: Element): Boolean {
        return element.attr("epub:type").split(' ').any { it in setOf("footnote", "endnote", "rearnote") } ||
            element.attr("role") in setOf("doc-footnote", "doc-endnote") ||
            element.classNames().any { it in setOf("footnote", "endnote") }
    }

    private fun noteText(element: Element): String? {
        val content = element.clone()
        content.select("a").toList().filter { link ->
            link.hasClass("note_anchor") || "backlink" in link.attr("epub:type").split(' ') ||
                link.attr("role") == "doc-backlink"
        }.forEach { it.remove() }
        val paragraphs = content.select("p").map { it.text() }.filter { it.isNotBlank() }
        return paragraphs.joinToString("\n\n").ifBlank { content.text() }.takeIf { it.isNotBlank() }
    }
}

internal fun Element.linkHref(): String? {
    val href = attr("href")
        .ifBlank { attr("xlink:href") }
        .ifBlank { attr("l:href") }
        .trim()
        .takeIf { it.isNotEmpty() } ?: return null

    // EPUB references are relative to their XHTML document.
    return try {
        val uri = URI(href)
        val base = URI(baseUri())
        if (base.scheme == "epub" && !uri.isAbsolute && uri.rawAuthority == null && uri.fragment != null) {
            base.resolve(uri).normalize().toString()
        } else href
    } catch (_: URISyntaxException) {
        href
    }
}
