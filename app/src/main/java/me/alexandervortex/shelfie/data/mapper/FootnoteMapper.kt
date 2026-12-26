package me.alexandervortex.shelfie.data.mapper

import me.alexandervortex.shelfie.domain.model.Footnote
import org.jsoup.nodes.Element
import javax.inject.Inject

class FootnoteMapper @Inject constructor() {

    fun mapFb2(document: Element): Map<String, Footnote> {
        return document.select("a").mapNotNull { link ->
            val href = link.attr("href")
                .ifBlank { link.attr("xlink:href") }
                .ifBlank { link.attr("l:href") }
                .trim()
            if (!href.startsWith("#") || href.length == 1) return@mapNotNull null

            val target = document.getElementById(href.removePrefix("#")) ?: return@mapNotNull null
            val inNotes = target.parents().any {
                it.tagName() == "body" && it.attr("name") in setOf("notes", "comments")
            }
            if (link.attr("type") != "note" && !inNotes) return@mapNotNull null

            val paragraphs = target.select("p").map { it.text() }.filter { it.isNotBlank() }
            val text = paragraphs.joinToString("\n\n").ifBlank { target.text() }
            text.takeIf { it.isNotBlank() }?.let { href to Footnote(it) }
        }.toMap()
    }
}
