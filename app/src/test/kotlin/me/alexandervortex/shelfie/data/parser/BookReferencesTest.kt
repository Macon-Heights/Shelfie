package me.alexandervortex.shelfie.data.parser

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import me.alexandervortex.shelfie.domain.model.BookDocument
import me.alexandervortex.shelfie.domain.model.BookNode
import me.alexandervortex.shelfie.domain.model.InlineNode
import me.alexandervortex.shelfie.domain.model.RichText
import org.jsoup.Jsoup
import org.jsoup.parser.Parser

class BookReferencesTest : FunSpec({
    test("relative EPUB references resolve against their source XHTML") {
        resolveBookLink("OPS/Text/ch01.xhtml", "../Notes/endnotes.xhtml#fn1") shouldBe
            "OPS/Notes/endnotes.xhtml#fn1"
        resolveBookLink("OPS/Text/ch01.xhtml", "#same") shouldBe "OPS/Text/ch01.xhtml#same"
    }

    test("external and invalid links are not treated as book anchors") {
        resolveBookLink("OPS/ch.xhtml", "https://example.org/#id") shouldBe null
        resolveBookLink("OPS/ch.xhtml", "../../outside.xhtml#id") shouldBe null
        resolveBookLink("OPS/ch.xhtml", "#") shouldBe null
    }

    test("FB2 links use the same resource regardless of notes body") {
        resolveBookLink("fb2", "#n1") shouldBe "fb2#n1"
        resolveBookLink("fb2", "other.xhtml#n1") shouldBe null
    }

    test("resource scoping keeps distinct source IDs and resolves paragraph links") {
        val book = BookDocument(children = listOf(BookNode.Paragraph(
            id = "para",
            content = RichText(listOf(InlineNode.Text("1", link = "../Notes/n.xhtml#note"))),
        )))
        val chapter = book.inResource("OPS/Text/ch.xhtml").children.single() as BookNode.Paragraph
        chapter.id shouldBe "OPS/Text/ch.xhtml#para"
        (chapter.content.parts.single() as InlineNode.Text).link shouldBe "OPS/Notes/n.xhtml#note"
    }

    test("source note anchors preserve separate targets with identical labels") {
        val body = Jsoup.parse(
            "<body><section id='a'><p>First note.</p></section>" +
                "<section id='b'><p>Second note.</p></section></body>",
            "", Parser.xmlParser(),
        ).selectFirst("body")!!
        body.noteAnchors("fb2") shouldBe mapOf(
            "fb2#a" to "First note.",
            "fb2#b" to "Second note.",
        )
    }
})
