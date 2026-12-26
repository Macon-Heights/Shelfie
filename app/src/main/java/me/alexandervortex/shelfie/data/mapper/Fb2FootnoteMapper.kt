package me.alexandervortex.shelfie.data.mapper

import me.alexandervortex.shelfie.data.mapper.ext.linkHref
import me.alexandervortex.shelfie.domain.model.Footnote
import org.jsoup.nodes.Element
import javax.inject.Inject

class Fb2FootnoteMapper @Inject constructor(
    private val footnoteMapper: FootnoteMapper,
) {

    fun map(document: Element): Map<String, Footnote> {
        return document.select("a").mapNotNull { link ->
            val href = link.linkHref() ?: return@mapNotNull null
            if (!href.startsWith("#") || href.length == 1) return@mapNotNull null

            val target = document.getElementById(href.removePrefix("#")) ?: return@mapNotNull null
            val inNotes = target.parents().any {
                it.tagName() == "body" && it.attr("name") in setOf("notes", "comments")
            }
            if (link.attr("type") != "note" && !inNotes) return@mapNotNull null

            footnoteMapper.map(target)?.let { href to it }
        }.toMap()
    }
}
