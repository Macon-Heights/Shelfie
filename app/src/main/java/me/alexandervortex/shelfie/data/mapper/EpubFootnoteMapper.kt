package me.alexandervortex.shelfie.data.mapper

import me.alexandervortex.shelfie.data.mapper.ext.EPUB_SCHEME
import me.alexandervortex.shelfie.data.mapper.ext.linkHref
import me.alexandervortex.shelfie.data.mapper.ext.toUriOrNull
import me.alexandervortex.shelfie.domain.model.Footnote
import org.jsoup.nodes.Element
import java.io.IOException
import javax.inject.Inject

class EpubFootnoteMapper @Inject constructor(
    private val footnoteMapper: FootnoteMapper,
) {

    fun map(
        bodies: Map<String, Element>,
        loadBody: (String) -> Element?,
    ): Map<String, Footnote> {
        val documents = mutableMapOf<String, Element?>().apply { putAll(bodies) }
        val notes = mutableMapOf<String, Footnote>()

        for (body in bodies.values) {
            for (link in body.select("a[href]")) {
                val href = link.linkHref() ?: continue
                if (href in notes) continue

                val uri = href.toUriOrNull() ?: continue
                if (uri.scheme != EPUB_SCHEME) continue
                val id = uri.fragment?.takeIf { it.isNotBlank() } ?: continue
                val path = uri.path?.removePrefix("/") ?: continue

                if (path !in documents) {
                    documents[path] = try {
                        loadBody(path)
                    } catch (_: IOException) {
                        null
                    }
                }

                val target = documents[path]?.getElementById(id) ?: continue
                val note = findEpubNote(link, target) ?: continue
                footnoteMapper.map(note)?.let { notes[href] = it }
            }
        }
        return notes
    }

    private fun findEpubNote(link: Element, target: Element): Element? {
        val note = generateSequence(target) { it.parent() }
            .takeWhile { it.tagName() !in setOf("body", "html") }
            .firstOrNull(::isEpubNote)
            ?: target.takeIf { it.selectFirst("a.note_anchor") != null }
            ?: if (isEpubNoteReference(link)) {
                if (target.tagName() == "a") target.parent() else target
            } else null

        return note?.takeUnless { it.tagName() in setOf("body", "html") }
    }

    private fun isEpubNoteReference(link: Element): Boolean {
        return "noteref" in link.attr("epub:type").split(' ') ||
            link.attr("role") == "doc-noteref" ||
            link.hasClass("noteref") || link.hasClass("footnote-ref")
    }

    private fun isEpubNote(element: Element): Boolean {
        return element.attr("epub:type").split(' ').any { it in setOf("footnote", "endnote", "rearnote") } ||
            element.attr("role") in setOf("doc-footnote", "doc-endnote") ||
            element.classNames().any { it in setOf("footnote", "endnote") }
    }
}
