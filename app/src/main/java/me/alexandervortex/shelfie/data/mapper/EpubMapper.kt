package me.alexandervortex.shelfie.data.mapper

import me.alexandervortex.shelfie.domain.model.ext.toSpineSection
import me.alexandervortex.shelfie.data.mapper.ext.EPUB_SCHEME
import me.alexandervortex.shelfie.data.local.file.ZipHelper
import me.alexandervortex.shelfie.domain.model.BookDocument
import me.alexandervortex.shelfie.domain.model.ByteImageModel
import me.alexandervortex.shelfie.domain.model.ParsedBookModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.parser.Parser
import java.net.URI
import java.io.File
import java.io.InputStream
import java.util.zip.ZipFile
import javax.inject.Inject

private data class SpineItem(
    val id: String,
    val path: String,
)

class EpubMapper
@Inject constructor(
    private val elementMapper: ElementMapper,
    private val metadataMapper: EpubMetadataMapper,
    private val zipHelper: ZipHelper,
    private val footnoteMapper: EpubFootnoteMapper,
) {

    suspend fun map(stream: InputStream): ParsedBookModel =
        zipHelper.useZipFile(stream) { map(it) }

    suspend fun map(file: File): ParsedBookModel =
        zipHelper.useZipFile(file) { map(it) }

    private suspend fun map(
        zip: ZipFile
    ): ParsedBookModel = coroutineScope {
        val opfPath = withContext(Dispatchers.IO) { getOpfPath(zip) } ?: throw Exception("OPF not found")
        val opfDoc = withContext(Dispatchers.IO) {
            zip.getInputStream(zip.getEntry(opfPath)).use {
                Jsoup.parse(it, "UTF-8", "", Parser.xmlParser())
            }
        }

        val metadata = opfDoc.selectFirst("metadata")

        val manifest = opfDoc.select("manifest > item")
            .associate { it.attr("id") to it.attr("href") }

        val spine = opfDoc.select("spine > itemref")
            .mapNotNull { item ->
                val id = item.attr("idref")
                val path = manifest[id] ?: return@mapNotNull null
                SpineItem(id = id, path = resolvePath(opfPath, path))
            }

        val binaries = manifest.values
            .filter { path ->
                path.endsWith(".jpg", true) || path.endsWith(".png", true) || path.endsWith(".jpeg", true)
            }
            .map { path ->
                async(Dispatchers.IO) {
                    val fullPath = resolvePath(opfPath, path)
                    zip.getEntry(fullPath)?.let { entry ->
                        val data = zip.getInputStream(entry).use { it.readBytes() }
                        path to data
                    }
                }
            }
            .awaitAll()
            .filterNotNull()
            .flatMap { (path, data) ->
                listOf(path to data, path.substringAfterLast("/") to data)
            }
            .toMap()

        // Get cover image specifically
        val coverId = metadata?.selectFirst("meta[name=cover]")?.attr("content")
        val coverPath = coverId?.let { manifest[it] }
            ?: manifest.values.find {
                it.contains("cover", true) && (it.endsWith(".jpg", true) || it.endsWith(
                    ".png",
                    true
                ))
            }

        val coverImage =
            ByteImageModel(coverPath?.let { binaries[it] ?: binaries[it.substringAfterLast("/")] })

        val bodies = spine.map { it.path }.distinct().map { path ->
            async(Dispatchers.IO) {
                readBody(zip, path)?.let { path to it }
            }
        }.awaitAll().filterNotNull().toMap()

        val resources = MappingResources(
            binaries = binaries,
            footnotes = withContext(Dispatchers.IO) {
                footnoteMapper.map(bodies) { path -> readBody(zip, path) }
            },
        )

        val chapters = spine.map { item ->
            async {
                val body = bodies[item.path] ?: return@async null
                elementMapper.map(
                    root = body,
                    resources = resources,
                ).toSpineSection(id = item.id)
            }
        }.awaitAll().filterNotNull()

        ParsedBookModel(
            titleInfo = metadataMapper.map(
                metadata = metadata,
                coverImage = coverImage,
                gallery = binaries.values.distinct().map(::ByteImageModel),
            ),
            document = BookDocument(
                children = chapters
            ),
        )
    }

    private fun readBody(zip: ZipFile, path: String): Element? {
        val entry = zip.getEntry(path) ?: return null
        val baseUri = URI(EPUB_SCHEME, null, "/$path", null).toString()
        return zip.getInputStream(entry).use {
            Jsoup.parse(it, "UTF-8", baseUri, Parser.xmlParser()).selectFirst("body")
        }
    }

    private fun getOpfPath(zip: ZipFile): String? {
        val entry = zip.getEntry("META-INF/container.xml") ?: return null
        val doc = zip.getInputStream(entry).use { Jsoup.parse(it, "UTF-8", "", Parser.xmlParser()) }
        return doc.selectFirst("rootfile")?.attr("full-path")
    }

    private fun resolvePath(base: String, relative: String): String {
        if (!base.contains("/")) return relative
        val parent = base.substringBeforeLast("/")
        val parts = (parent.split("/") + relative.split("/")).filter { it.isNotEmpty() }
        val result = mutableListOf<String>()
        for (part in parts) {
            when (part) {
                "." -> continue
                ".." -> if (result.isNotEmpty()) result.removeAt(result.size - 1)
                else -> result.add(part)
            }
        }
        return result.joinToString("/")
    }
}