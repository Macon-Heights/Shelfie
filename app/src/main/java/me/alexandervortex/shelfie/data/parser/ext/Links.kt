package me.alexandervortex.shelfie.data.parser.ext

import org.jsoup.nodes.Element
import java.net.URI
import java.net.URISyntaxException

internal const val EPUB_SCHEME = "epub"

internal fun Element.linkHref(): String? {
    val href = attr("href")
        .ifBlank { attr("xlink:href") }
        .ifBlank { attr("l:href") }
        .trim()
        .takeIf { it.isNotEmpty() } ?: return null

    val base = baseUri().toUriOrNull()
    val uri = href.toUriOrNull() ?: return href

    // EPUB fragments are scoped to their XHTML document, unlike FB2 IDs.
    return if (base?.scheme == EPUB_SCHEME &&
        !uri.isAbsolute && uri.rawAuthority == null && uri.fragment != null
    ) {
        base.resolve(uri).normalize().toString()
    } else href
}

internal fun String.toUriOrNull(): URI? = try {
    URI(this)
} catch (_: URISyntaxException) {
    null
}
