package me.alexandervortex.shelfie.data.mapper

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.runBlocking
import me.alexandervortex.shelfie.domain.model.BookNode
import org.jsoup.Jsoup
import org.jsoup.parser.Parser

class NodeIdentityTest : FunSpec({

    val mapper = ElementMapper()

    suspend fun ids(xml: String, resource: String): List<String> {
        val root = Jsoup.parse(xml, "", Parser.xmlParser()).selectFirst("body")
        return mapper.map(root, emptyMap(), resource).children.map(BookNode::id)
    }

    test("the same source produces identical IDs on subsequent parses") {
        val source = "<body><p id='intro'>One</p><p>Two</p></body>"
        ids(source, "epub:text/one.xhtml") shouldBe ids(source, "epub:text/one.xhtml")
    }

    test("two EPUB files with matching anchor names have distinct IDs") {
        val xml = "<body><p id='intro'>One</p><p>Two</p></body>"
        val first = ids(xml, "epub:text/one.xhtml")
        val second = ids(xml, "epub:text/two.xhtml")
        (first.toSet() intersect second.toSet()) shouldBe emptySet()
    }

    test("anchored IDs survive insertion of preceding unanchored content") {
        val old = ids("<body><p id='target'>One</p></body>", "epub:one.xhtml")
        val changed = ids("<body><p>New</p><p id='target'>One</p></body>", "epub:one.xhtml")
        old.single() shouldBe changed.last()
    }

    test("duplicated source IDs are disambiguated by DOM position") {
        val xml = "<body><p id='same'>One</p><p id='same'>Two</p></body>"
        val ids = ids(xml, "fb2:main")
        ids.size shouldBe 2
        ids.toSet().size shouldBe 2
        ids shouldBe listOf("fb2:main#same@root/0", "fb2:main#same@root/1")
    }

    test("generated paths differ for multiple sibling paragraphs") {
        val result = ids("<body><p>A</p><p>B</p></body>", "fb2:main")
        result shouldBe listOf("fb2:main@root/0", "fb2:main@root/1")
    }
})
