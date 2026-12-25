package me.alexandervortex.shelfie.data.parser

import me.alexandervortex.shelfie.data.parser.ext.firstNonBlankAttribute
import me.alexandervortex.shelfie.data.parser.ext.getBinaries
import me.alexandervortex.shelfie.data.parser.ext.getBody
import me.alexandervortex.shelfie.data.parser.ext.getTitleInfo
import me.alexandervortex.shelfie.data.parser.ext.parseXml
import me.alexandervortex.shelfie.data.parser.ext.toGallery
import me.alexandervortex.shelfie.data.mapper.ElementMapper
import me.alexandervortex.shelfie.data.mapper.PreviewBookMapper
import me.alexandervortex.shelfie.domain.model.ByteImageModel
import me.alexandervortex.shelfie.domain.model.ParsedBookModel
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.io.InputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class Fb2Parser
@Inject constructor(
    private val previewBookMapper: PreviewBookMapper,
    private val elementMapper: ElementMapper,
) {

    suspend fun parse(
        inputStream: InputStream,
        includeGallery: Boolean = false,
    ): ParsedBookModel {
        val doc: Document = withContext(Dispatchers.IO) {
            inputStream.parseXml()
        }

        val body = doc.getBody()
        val titleInfo = doc.getTitleInfo()
        val binaries = doc.getBinaries()

        val coverImage = getCoverImage(titleInfo, binaries)

        val preview = previewBookMapper.map(
            titleInfo = titleInfo,
            coverImage = coverImage,
            gallery = if (includeGallery) binaries.toGallery() else emptyList(),
        )

        return ParsedBookModel(
            titleInfo = preview,
            document = elementMapper.map(root = body, binaries = binaries),
        )
    }

    private fun getCoverImage(
        titleInfo: Element?,
        binaries: Map<String, ByteArray>,
    ): ByteImageModel? {
        val coverImageElement = titleInfo
            ?.selectFirst("coverpage > image")
            ?: titleInfo?.selectFirst("coverpage image")

        val ref = coverImageElement
            ?.firstNonBlankAttribute("xlink:href", "l:href", "href")
            ?.removePrefix("#")
            ?.trim()
            .orEmpty()

        if (ref.isBlank()) return null

        return ByteImageModel(binaries[ref])
    }
}