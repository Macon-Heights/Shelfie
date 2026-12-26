package me.alexandervortex.shelfie.data.mapper

import me.alexandervortex.shelfie.domain.model.ImageModel
import me.alexandervortex.shelfie.domain.model.PreviewBookModel
import org.jsoup.nodes.Element
import javax.inject.Inject

class EpubMetadataMapper
@Inject constructor() {

    fun map(
        metadata: Element?,
        coverImage: ImageModel?,
        gallery: List<ImageModel?>
    ): PreviewBookModel {
        return PreviewBookModel(
            title = metadata?.let(::getTitle),
            author = metadata?.let(::getAuthor),
            coverImage = coverImage,
            date = metadata?.selectFirst("dc|date")?.text(),
            annotation = metadata?.selectFirst("dc|description")?.text(),
            genre = metadata?.selectFirst("dc|subject")?.text(),
            lang = metadata?.selectFirst("dc|language")?.text(),
            gallery = gallery,
        )
    }

    private fun getTitle(metadata: Element): String? {
        val title = (metadata.selectFirst("dc|title") ?: metadata.selectFirst("title"))
            ?.text()?.trim()?.takeIf { it.isNotEmpty() } ?: return null

        val isbn = metadata.select("dc|identifier, identifier")
            .firstOrNull {
                it.attr("opf:scheme").equals("ISBN", ignoreCase = true) &&
                    it.text().isNotBlank() &&
                    title.endsWith(" (${it.text().trim()})")
            }
            ?.text()?.trim()

        return if (isbn != null) title.removeSuffix(" ($isbn)") else title
    }

    private fun getAuthor(metadata: Element): String? {
        val creator = metadata.selectFirst("dc|creator") ?: metadata.selectFirst("creator")
            ?: return null
        val name = creator.text().trim().takeIf { it.isNotEmpty() } ?: return null

        // Only reorder an explicitly identified author whose name is also its sort key.
        if (creator.attr("opf:role") != "aut" || creator.attr("opf:file-as").trim() != name) {
            return name
        }

        val parts = name.split(',').map { it.trim() }
        return if (parts.size == 2 && parts.all { it.isNotEmpty() }) {
            "${parts[1]} ${parts[0]}"
        } else {
            name
        }
    }
}
