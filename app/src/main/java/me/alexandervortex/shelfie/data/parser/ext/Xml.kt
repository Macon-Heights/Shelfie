package me.alexandervortex.shelfie.data.parser.ext

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.parser.Parser
import java.io.InputStream

internal fun InputStream.parseXml(charsetName: String? = null): Document =
    Jsoup.parse(this, charsetName, "", Parser.xmlParser())

internal fun Element.firstNonBlankAttribute(vararg names: String): String =
    names.asSequence()
        .map { attr(it) }
        .firstOrNull { it.isNotBlank() }
        .orEmpty()
