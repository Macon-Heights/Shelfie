package me.alexandervortex.shelfie.data.mapper

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import me.alexandervortex.shelfie.domain.model.BookNode
import me.alexandervortex.shelfie.domain.model.SourceAnchor
import org.jsoup.Jsoup
import org.jsoup.parser.Parser

class SourceAnchorTest : FunSpec({
    val mapper = ElementMapper()

    suspend fun nodes(xml: String, resource: String) =
        mapper.map(
            Jsoup.parse(xml, "", Parser.xmlParser()).selectFirst("body"),
            emptyMap(),
            resource,
        ).children

    test("only source-declared anchors are retained") {
        val result = nodes("<body><p id='note1'>Note</p><p>Plain</p></body>", "fb2")
        result.map { it.anchor } shouldBe listOf(SourceAnchor("fb2", "note1"), null)
    }

    test("the same HTML anchor belongs to different EPUB resources") {
        val xml = "<body><p id='note1'>Note</p></body>"
        val first = nodes(xml, "OPS/ch1.xhtml").single().anchor
        val second = nodes(xml, "OPS/notes.xhtml").single().anchor
        first shouldBe SourceAnchor("OPS/ch1.xhtml", "note1")
        second shouldBe SourceAnchor("OPS/notes.xhtml", "note1")
        (first == second) shouldBe false
    }

    test("source-anchored wrappers are not discarded during flattening") {
        val nodes = nodes("<body><span id='note'><p>Footnote</p></span></body>", "fb2")
        (nodes.single() as BookNode.Group).anchor shouldBe SourceAnchor("fb2", "note")
    }

    test("a section and its title keep their distinct source anchors") {
        val elements = nodes(
            "<body><section id='chapter'><title id='heading'><p>Title</p></title></section></body>",
            "fb2",
        )
        val section = elements.single() as BookNode.Section
        section.anchor shouldBe SourceAnchor("fb2", "chapter")
        section.titleAnchor shouldBe SourceAnchor("fb2", "heading")
    }
})
