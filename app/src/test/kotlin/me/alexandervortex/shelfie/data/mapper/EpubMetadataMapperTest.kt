package me.alexandervortex.shelfie.data.mapper

import io.kotest.core.spec.style.BehaviorSpec
import me.alexandervortex.shelfie.domain.model.PreviewBookModel
import me.alexandervortex.shelfie.testutil.transformerTest
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.parser.Parser

class EpubMetadataMapperTest : BehaviorSpec({

    val mapper = EpubMetadataMapper()

    transformerTest(
        expected = PreviewBookModel(
            title = "Fluent Forever : How to Learn Any Language Fast and Never Forget It",
            author = "Gabriel Wyner",
            lang = "en",
            gallery = emptyList(),
        ),
        name = "Fluent Forever with a trailing ISBN and a creator in sort order"
    ) {
        mapper.map(
            metadata = fluentForeverMetadata(),
            coverImage = null,
            gallery = emptyList(),
        )
    }

    transformerTest(
        expected = PreviewBookModel(
            title = "Ловушка счастья. Перестаем переживать – начинаем жить",
            author = "Хэррис Расс",
            lang = "ru",
            gallery = emptyList(),
        ),
        name = "The Happiness Trap without structured subtitle or author sort order"
    ) {
        mapper.map(
            metadata = happinessTrapMetadata(),
            coverImage = null,
            gallery = emptyList(),
        )
    }
})

private fun fluentForeverMetadata(): Element = parseMetadata(
    """
    <metadata xmlns:dc="http://purl.org/dc/elements/1.1/" xmlns:opf="http://www.idpf.org/2007/opf">
        <dc:language>en</dc:language>
        <dc:title>Fluent Forever : How to Learn Any Language Fast and Never Forget It (9780385348102)</dc:title>
        <dc:creator opf:file-as="Wyner, Gabriel" opf:role="aut">Wyner, Gabriel</dc:creator>
        <dc:identifier opf:scheme="ISBN">9780385348102</dc:identifier>
        <dc:identifier id="uuid_id" opf:scheme="uuid">bf2603a3-8c7b-4a50-8dc0-b7a4aea5f58a</dc:identifier>
    </metadata>
    """
)

private fun happinessTrapMetadata(): Element = parseMetadata(
    """
    <metadata xmlns:dc="http://purl.org/dc/elements/1.1/">
        <dc:title>Ловушка счастья. Перестаем переживать – начинаем жить</dc:title>
        <dc:creator>Хэррис Расс</dc:creator>
        <dc:language>ru</dc:language>
        <dc:identifier id="bookid">urn:uuid:86da8b23-64db-4ed5-a2fd-e833c5d32b79</dc:identifier>
        <dc:identifier id="bookid1">isbn:978-5-699-7072</dc:identifier>
    </metadata>
    """
)

private fun parseMetadata(xml: String): Element =
    requireNotNull(Jsoup.parse(xml.trimIndent(), "", Parser.xmlParser()).selectFirst("metadata"))
