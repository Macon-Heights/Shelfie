package me.alexandervortex.shelfie.data.mapper

import org.jsoup.nodes.Element
import java.io.IOException
import java.net.URI
import javax.inject.Inject

class FootnoteMapper @Inject constructor() {

    fun mapFb2(document: Element): Map<String, String> {
        return document.select("a").mapNotNull { link ->
            val href = link.attr("href").ifBlank { link.attr("xlink:href") }
                .ifBlank { link.attr("l:href") }.trim()
            if (!href.startsWith("#")) return@mapNotNull null

            val target = document.getElementById(href.removePrefix("#")) ?: return@mapNotNull null
            val inNotes = generateSequence(target) { it.parent() }.any {
                it.tagName() == "body" && it.attr("name") in setOf("notes", "comments")
            }
            if (link.attr("type") != "note" && !inNotes) return@mapNotNull null

            noteText(target)?.let { href to it }
        }.toMap()
    }

    // Qualify EPUB note links with their document path so repeated IDs remain distinct.
    fun mapEpub(
        body: Element,
        sourcePath: String,
        loadBody: (String) -> Element?
    ): Map<String, String> {
        val documents = mutableMapOf<String, Element?>(sourcePath to body)
        val notes = mutableMapOf<String, String>()

        body.select("a[href]").forEach { link ->
            val uri = resolveInternalLink(sourcePath, link.attr("href")) ?: return@forEach
            val fragment = uri.fragment ?: return@forEach
            val explicit = isNoteReference(link)
            val noteId = fragment.lowercase()
            if (!explicit && !noteId.startsWith("fn") && !noteId.startsWith("note") &&
                !noteId.startsWith("footnote") && !noteId.startsWith("endnote") &&
                !link.text().trim().matches(Regex("\\[?\\d+\\]?"))
            ) return@forEach

            val path = uri.path.removePrefix("/")
            val noteBody = documents.getOrPut(path) {
                try {
                    loadBody(path)
                } catch (_: IOException) {
                    null
                }
            }
            val target = noteBody?.getElementById(fragment) ?: return@forEach
            val container = generateSequence(target) { it.parent() }
                .takeWhile { it.tagName() != "body" && it.tagName() != "html" }
                .firstOrNull(::isNoteContainer)
                ?: target.takeIf { it.selectFirst("a.note_anchor") != null }
                ?: (if (explicit) {
                    if (target.tagName() == "a") target.parent() else target
                } else null)
                ?: return@forEach

            if (container.tagName() in setOf("body", "html")) return@forEach
            val text = noteText(container) ?: return@forEach
            val key = "$path#$fragment"
            notes[key] = text
            link.attr("href", key)
        }
        return notes
    }

    private fun resolveInternalLink(sourcePath: String, href: String): URI? {
        return try {
            val link = URI(href.trim())
            if (link.isAbsolute || link.rawAuthority != null || link.fragment.isNullOrBlank()) {
                null
            } else {
                URI(null, null, "/$sourcePath", null).resolve(link).normalize()
            }
        } catch (_: java.net.URISyntaxException) {
            null
        }
    }

    private fun isNoteReference(link: Element): Boolean {
        return "noteref" in link.attr("epub:type").split(' ') ||
            link.attr("role") == "doc-noteref" ||
            link.hasClass("noteref") || link.hasClass("footnote-ref")
    }

    private fun isNoteContainer(element: Element): Boolean {
        return element.attr("epub:type").split(' ').any { it in setOf("footnote", "endnote", "rearnote") } ||
            element.attr("role") in setOf("doc-footnote", "doc-endnote") ||
            element.classNames().any { it in setOf("footnote", "endnote") }
    }

    private fun noteText(element: Element): String? {
        val content = element.clone()
        content.select("a").toList().filter {
            it.hasClass("note_anchor") || "backlink" in it.attr("epub:type").split(' ') ||
                it.attr("role") == "doc-backlink"
        }.forEach { it.remove() }

        val paragraphs = content.select("p").map { it.text().trim() }.filter { it.isNotBlank() }
        return (if (paragraphs.isNotEmpty()) paragraphs.joinToString("\n\n") else content.text())
            .trim().takeIf { it.isNotBlank() }
    }
}
