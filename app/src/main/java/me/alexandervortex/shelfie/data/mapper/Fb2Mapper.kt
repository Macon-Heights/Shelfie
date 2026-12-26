package me.alexandervortex.shelfie.data.mapper

import me.alexandervortex.shelfie.data.mapper.ext.getBinaries
import me.alexandervortex.shelfie.data.mapper.ext.getBody
import me.alexandervortex.shelfie.data.mapper.ext.getTitleInfo
import me.alexandervortex.shelfie.domain.model.ByteImageModel
import me.alexandervortex.shelfie.domain.model.ParsedBookModel
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.parser.Parser
import java.io.File
import java.io.InputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import javax.inject.Inject

class Fb2Mapper
@Inject constructor(
    private val previewBookMapper: PreviewBookMapper,
    private val elementMapper: ElementMapper,
    private val footnoteMapper: Fb2FootnoteMapper,
) {

    suspend fun map(file: File): ParsedBookModel = withContext(Dispatchers.IO) {
        file.inputStream().use { map(it) }
    }

    suspend fun map(
        inputStream: InputStream
    ): ParsedBookModel = coroutineScope {
        val doc: Document = withContext(Dispatchers.IO) {
            Jsoup.parse(
                inputStream,
                null,
                "",
                Parser.xmlParser()
            )
        }

        val isFb2 = doc.children().any {
            it.tagName().substringAfter(':').equals("FictionBook", ignoreCase = true)
        }
        require(isFb2) {
            "Invalid FB2 document"
        }
        val body = requireNotNull(doc.getBody()) { "FB2 body not found" }
        val titleInfo = doc.getTitleInfo()
        val binaries = doc.getBinaries()
        val resources = MappingResources(
            binaries = binaries,
            footnotes = footnoteMapper.map(doc),
        )

        val coverImage = getCoverImage(titleInfo, binaries)

        val titleInfoModelDeferred = async {
            previewBookMapper.map(
                titleInfo = titleInfo,
                coverImage = coverImage,
                gallery = binaries.values.distinct().map(::ByteImageModel),
            )
        }

        val document = elementMapper.map(
            root = body,
            resources = resources,
        )

        ParsedBookModel(
            titleInfo = titleInfoModelDeferred.await(),
            document = document,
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
            ?.attr("xlink:href")
            ?.ifBlank { coverImageElement.attr("l:href") }
            ?.ifBlank { coverImageElement.attr("href") }
            ?.removePrefix("#")
            ?.trim()
            .orEmpty()

        if (ref.isBlank()) return null

        return ByteImageModel(binaries[ref])
    }
}