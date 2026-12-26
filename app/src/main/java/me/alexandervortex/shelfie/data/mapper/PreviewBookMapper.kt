package me.alexandervortex.shelfie.data.mapper

import me.alexandervortex.shelfie.domain.model.ImageModel
import me.alexandervortex.shelfie.domain.model.PreviewBookModel
import org.jsoup.nodes.Element
import javax.inject.Inject

class PreviewBookMapper
@Inject constructor() {

    fun map(
        titleInfo: Element?,
        coverImage: ImageModel?,
        gallery: List<ImageModel?>
    ): PreviewBookModel {
        val result = PreviewBookModel(
            title = (titleInfo?.selectFirst("book-title") ?: titleInfo?.selectFirst("title"))?.text()?.trim(),
            date = titleInfo?.selectFirst("date")?.text()?.trim(),
            author = titleInfo?.selectFirst("author")?.let {
                val first = it.selectFirst("first-name")?.text()?.trim()
                val last = it.selectFirst("last-name")?.text()?.trim()
                listOfNotNull(first, last)
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
                    .takeIf { it.isNotBlank() }
            },
            annotation = titleInfo?.selectFirst("annotation")?.text()?.trim(),
            genre = titleInfo?.selectFirst("genre")?.text()?.trim(),
            lang = titleInfo?.selectFirst("lang")?.text()?.trim(),
            coverImage = coverImage,
            gallery = gallery
        )
        return result
    }
}