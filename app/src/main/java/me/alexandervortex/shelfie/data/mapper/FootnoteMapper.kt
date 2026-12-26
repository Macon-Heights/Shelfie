package me.alexandervortex.shelfie.data.mapper

import me.alexandervortex.shelfie.domain.model.Footnote
import org.jsoup.nodes.Element
import javax.inject.Inject

class FootnoteMapper @Inject constructor() {

    fun map(element: Element): Footnote? {
        val content = element.clone()
        content.select("a").toList().filter { link ->
            link.hasClass("note_anchor") || "backlink" in link.attr("epub:type").split(' ') ||
                link.attr("role") == "doc-backlink"
        }.forEach { it.remove() }

        val paragraphs = content.select("p").map { it.text() }.filter { it.isNotBlank() }
        val text = paragraphs.joinToString("\n\n").ifBlank { content.text() }
        return text.takeIf { it.isNotBlank() }?.let(::Footnote)
    }
}
