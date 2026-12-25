package me.alexandervortex.shelfie.data.parser

import me.alexandervortex.shelfie.domain.model.ext.toSpineSection
import me.alexandervortex.shelfie.data.mapper.ElementMapper
import me.alexandervortex.shelfie.data.parser.ext.findImageBytes
import me.alexandervortex.shelfie.data.parser.ext.parseXml
import me.alexandervortex.shelfie.data.parser.ext.toGallery
import me.alexandervortex.shelfie.domain.model.BookDocument
import me.alexandervortex.shelfie.domain.model.BookNode
import me.alexandervortex.shelfie.domain.model.ByteImageModel
import me.alexandervortex.shelfie.domain.model.ParsedBookModel
import me.alexandervortex.shelfie.domain.model.PreviewBookModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.util.zip.ZipFile
import javax.inject.Inject

private data class SpineItem(
    val id: String,
    val path: String,
)

class EpubParser
@Inject constructor(
    private val elementMapper: ElementMapper,
) {

    suspend fun parse(
        zip: ZipFile,
        includeGallery: Boolean = false,
    ): ParsedBookModel {
        val opfPath = zip.readXml("META-INF/container.xml")
            ?.selectFirst("rootfile")
            ?.attr("full-path")
            ?: error("OPF not found")
        val opfDoc = zip.readXml(opfPath) ?: error("OPF not found: $opfPath")

        val metadata = opfDoc.selectFirst("metadata")
        val manifest = opfDoc.select("manifest > item")
            .associate { it.attr("id") to it.attr("href") }

        val spine = opfDoc.select("spine > itemref")
            .mapNotNull { item ->
                val id = item.attr("idref")
                val path = manifest[id] ?: return@mapNotNull null
                SpineItem(id = id, path = path)
            }

        val binaries = readImages(zip, opfPath, manifest.values)
        val chapters = readChapters(zip, opfPath, spine, binaries)

        return ParsedBookModel(
            titleInfo = PreviewBookModel(
                title = metadata?.selectFirst("dc|title")?.text()
                    ?: metadata?.selectFirst("title")?.text(),
                author = metadata?.selectFirst("dc|creator")?.text()
                    ?: metadata?.selectFirst("creator")?.text(),
                coverImage = getCoverImage(metadata, manifest, binaries),
                date = metadata?.selectFirst("dc|date")?.text(),
                annotation = metadata?.selectFirst("dc|description")?.text(),
                genre = metadata?.selectFirst("dc|subject")?.text(),
                lang = metadata?.selectFirst("dc|language")?.text(),
                gallery = if (includeGallery) binaries.toGallery() else emptyList(),
            ),
            document = BookDocument(children = chapters),
        )
    }

    private suspend fun readImages(
        zip: ZipFile,
        opfPath: String,
        paths: Collection<String>,
    ): Map<String, ByteArray> = coroutineScope {
        paths.filter { path ->
            path.endsWith(".jpg", true) || path.endsWith(".png", true) || path.endsWith(".jpeg", true)
        }.map { path ->
            async(Dispatchers.IO) {
                val fullPath = resolvePath(opfPath, path)
                zip.getEntry(fullPath)?.let { entry ->
                    path to zip.getInputStream(entry).use { it.readBytes() }
                }
            }
        }.awaitAll()
            .filterNotNull()
            .flatMap { (path, data) ->
                listOf(path to data, path.substringAfterLast("/") to data)
            }
            .toMap()
    }

    private fun getCoverImage(
        metadata: Element?,
        manifest: Map<String, String>,
        binaries: Map<String, ByteArray>,
    ): ByteImageModel {
        val coverId = metadata?.selectFirst("meta[name=cover]")?.attr("content")
        val coverPath = coverId?.let { manifest[it] }
            ?: manifest.values.find {
                it.contains("cover", true) &&
                    (it.endsWith(".jpg", true) || it.endsWith(".png", true))
            }

        return ByteImageModel(coverPath?.let { binaries.findImageBytes(it) })
    }

    private suspend fun readChapters(
        zip: ZipFile,
        opfPath: String,
        spine: List<SpineItem>,
        binaries: Map<String, ByteArray>,
    ): List<BookNode.Section> = coroutineScope {
        spine.map { item ->
            async {
                val fullPath = resolvePath(base = opfPath, relative = item.path)
                val body = zip.readXml(fullPath)?.selectFirst("body") ?: return@async null
                elementMapper.map(root = body, binaries = binaries)
                    .toSpineSection(id = item.id)
            }
        }.awaitAll().filterNotNull()
    }

    private suspend fun ZipFile.readXml(path: String): Document? = withContext(Dispatchers.IO) {
        val entry = getEntry(path) ?: return@withContext null
        getInputStream(entry).use { it.parseXml("UTF-8") }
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
