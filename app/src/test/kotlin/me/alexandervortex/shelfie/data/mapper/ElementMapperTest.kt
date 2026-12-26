package me.alexandervortex.shelfie.data.mapper

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.data.forAll
import io.kotest.data.headers
import io.kotest.data.row
import io.kotest.data.table
import me.alexandervortex.shelfie.domain.model.BookDocument
import me.alexandervortex.shelfie.domain.model.BookNode
import me.alexandervortex.shelfie.domain.model.GroupKind
import me.alexandervortex.shelfie.domain.model.InlineNode
import me.alexandervortex.shelfie.domain.model.RichText
import me.alexandervortex.shelfie.domain.model.TextStyleUIModel
import me.alexandervortex.shelfie.testutil.transformerTest
import me.alexandervortex.shelfie.data.mapper.ElementMapperTestData.binaries
import me.alexandervortex.shelfie.data.mapper.ElementMapperTestData.paragraphComplex
import me.alexandervortex.shelfie.data.mapper.ElementMapperTestData.paragraphComplexEpub
import me.alexandervortex.shelfie.data.mapper.ElementMapperTestData.paragraphComplexEpubModel
import me.alexandervortex.shelfie.data.mapper.ElementMapperTestData.paragraphComplexModel
import me.alexandervortex.shelfie.data.mapper.ElementMapperTestData.paragraphEmpty
import me.alexandervortex.shelfie.data.mapper.ElementMapperTestData.paragraphEmptyModel
import me.alexandervortex.shelfie.data.mapper.ElementMapperTestData.paragraphWithText
import me.alexandervortex.shelfie.data.mapper.ElementMapperTestData.paragraphWithTextModel
import org.jsoup.Jsoup
import org.jsoup.parser.Parser

class ElementMapperTest : BehaviorSpec({

    val mapper = ElementMapper(InlineMapper())
    val resources = MappingResources(binaries())

    forAll(
        table(
            headers("xml", "model", "name"),
            row(paragraphEmpty(), paragraphEmptyModel(), "paragraph empty"),
            row(paragraphWithText(), paragraphWithTextModel(), "paragraph with text"),
            row(paragraphComplex(), paragraphComplexModel(), "paragraph complex"),
            row(paragraphComplexEpub(), paragraphComplexEpubModel(), "paragraph complex epub"),
        )
    ) { xml, model, name ->

        transformerTest(model, name) {
            mapper.map(xml, resources)
        }
    }

    transformerTest(
        expected = BookDocument(
            children = listOf(
                BookNode.Group(
                    id = "node:root/0",
                    kind = GroupKind.Other("div"),
                    children = listOf(
                        heading("node:root/0/0", 2, "Учение дона Хуана: путь знания индейцев яки"),
                        heading("node:root/0/2", 3, "( Кастанеда - 1 )", setOf(TextStyleUIModel.Italic)),
                        heading("node:root/0/3", 3, "Карлос Кастанеда"),
                    ),
                )
            )
        ),
        name = "EPUB titlepage preserves individual headings"
    ) {
        val body = Jsoup.parse(
            "<body><div class=\"titlepage\">" +
                "<h2 class=\"title1\">Учение дона Хуана: путь знания индейцев яки</h2>" +
                "<br/><h3><em>( Кастанеда - 1 )</em></h3>" +
                "<h3>Карлос Кастанеда</h3></div></body>",
            "",
            Parser.xmlParser()
        ).selectFirst("body")

        mapper.map(body, resources)
    }

    transformerTest(
        expected = BookDocument(
            children = listOf(
                BookNode.Group(
                    id = "node:root/0",
                    kind = GroupKind.Other("div"),
                    children = listOf(
                        heading("node:root/0/0", 2, "Часть 1", setOf(TextStyleUIModel.Italic)),
                        heading("node:root/0/1", 2, "Учение", setOf(TextStyleUIModel.Italic)),
                    ),
                )
            )
        ),
        name = "EPUB title2 wrapper preserves both part headings"
    ) {
        val body = Jsoup.parse(
            "<body><div class=\"title2\">" +
                "<h2><em>Часть 1</em></h2><h2><em>Учение</em></h2>" +
                "</div></body>",
            "",
            Parser.xmlParser()
        ).selectFirst("body")

        mapper.map(body, resources)
    }
})

private fun heading(
    id: String,
    level: Int,
    text: String,
    marks: Set<TextStyleUIModel> = emptySet(),
) = BookNode.Heading(
    id = id,
    level = level,
    content = RichText(listOf(InlineNode.Text(text, marks))),
)
