package me.alexandervortex.shelfie.data.parser

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.alexandervortex.shelfie.data.local.file.FileHelper
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.parser.Parser
import java.io.IOException
import java.net.URI
import java.net.URISyntaxException
import java.util.zip.ZipFile
import javax.inject.Inject

class LinkResolver @Inject constructor(
    private val fileHelper: FileHelper,
) {
    suspend fun resolve(localPath: String, href: String): String? = withContext(Dispatchers.IO) {
        val uri = try {
            URI(href)
        } catch (_: URISyntaxException) {
            return@withContext null
        }
        val id = uri.fragment?.takeIf { it.isNotBlank() } ?: return@withContext null
        val file = fileHelper.getFile(localPath) ?: return@withContext null

        try {
            val target = when (file.extension.lowercase()) {
                "fb2" -> {
                    if (!href.startsWith("#")) return@withContext null
                    file.inputStream().use {
                        val doc = Jsoup.parse(it, null, "", Parser.xmlParser())
                        doc.getElementById(id)?.takeIf { element ->
                            element.parents().any { it.tagName() == "body" && it.attr("name") in setOf("notes", "comments") } ||
                                doc.select("a[type=note]").any { link ->
                                    href in listOf(link.attr("href"), link.attr("xlink:href"), link.attr("l:href"))
                                }
                        }
                    }
                }

                "epub" -> {
                    if (uri.scheme != "epub") return@withContext null
                    ZipFile(file).use { zip ->
                        val path = uri.path?.removePrefix("/") ?: return@use null
                        val entry = zip.getEntry(path) ?: return@use null
                        zip.getInputStream(entry).use {
                            Jsoup.parse(it, "UTF-8", "", Parser.xmlParser()).getElementById(id)
                        }
                    }?.let { element ->
                        generateSequence(element) { it.parent() }
                            .takeWhile { it.tagName() !in setOf("body", "html") }
                            .firstOrNull(::isNote)
                            ?: element.takeIf { it.selectFirst("a.note_anchor") != null }
                    }
                }

                else -> null
            }
            target?.let(::noteText)
        } catch (_: IOException) {
            null
        }
    }

    private fun isNote(element: Element): Boolean {
        return element.attr("epub:type").split(' ').any { it in setOf("footnote", "endnote", "rearnote") } ||
            element.attr("role") in setOf("doc-footnote", "doc-endnote") ||
            element.classNames().any { it in setOf("footnote", "endnote") }
    }

    private fun noteText(element: Element): String? {
        val content = element.clone()
        content.select("a").toList().filter { link ->
            link.hasClass("note_anchor") || link.attr("epub:type") == "backlink" || link.attr("role") == "doc-backlink"
        }.forEach { it.remove() }
        val paragraphs = content.select("p").map { it.text() }.filter { it.isNotBlank() }
        return paragraphs.joinToString("\n\n").ifBlank { content.text() }.takeIf { it.isNotBlank() }
    }
}
