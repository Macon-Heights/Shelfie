package me.alexandervortex.shelfie.data.parser

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import me.alexandervortex.shelfie.data.mapper.ElementMapper
import me.alexandervortex.shelfie.data.mapper.PreviewBookMapper
import me.alexandervortex.shelfie.domain.model.BookNode
import me.alexandervortex.shelfie.domain.model.InlineNode
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

class BookParsersFootnoteTest : FunSpec({

    test("FB2 collects footnotes from the second body and keeps links") {
        val source = """
            <FictionBook>
              <description><title-info><book-title>Test</book-title></title-info></description>
              <body><section id="chapter"><title><p>First chapter</p></title>
                <p>Words<a l:href="#note-1">[1]</a></p>
              </section></body>
              <body name="notes"><section id="note-1"><p>Author's explanation.</p></section></body>
            </FictionBook>
        """.trimIndent()
        val parsed = Fb2Parser(PreviewBookMapper(), ElementMapper()).parse(source.byteInputStream())
        parsed.document.footnotes["fb2#note-1"] shouldBe "Author's explanation."
        val chapter = parsed.document.children.single() as BookNode.Section
        chapter.id shouldBe "fb2#chapter"
        val paragraph = chapter.children.filterIsInstance<BookNode.Paragraph>().single()
        paragraph.content.parts.filterIsInstance<InlineNode.Text>()
            .first { it.link != null }.link shouldBe "fb2#note-1"
    }

    test("EPUB resolves notes from non-spine XHTML with relative href") {
        val data = mapOf(
            "META-INF/container.xml" to
                "<container><rootfiles><rootfile full-path='OPS/package.opf'/></rootfiles></container>",
            "OPS/package.opf" to """
                <package><metadata><title>Test</title></metadata>
                  <manifest>
                    <item id="chapter" href="Text/ch.xhtml"/>
                    <item id="notes" href="Notes/notes.xhtml"/>
                  </manifest><spine><itemref idref="chapter"/></spine></package>
            """.trimIndent(),
            "OPS/Text/ch.xhtml" to """
                <html><body><h1 id="first">Chapter</h1>
                <p>Text<a href="../Notes/notes.xhtml#n1">[1]</a></p></body></html>
            """.trimIndent(),
            "OPS/Notes/notes.xhtml" to
                "<html><body><aside id='n1'><p>EPUB note text.</p></aside></body></html>",
        )
        val file = File.createTempFile("footnotes", ".epub")
        try {
            ZipOutputStream(file.outputStream()).use { zip ->
                data.forEach { (name, content) ->
                    zip.putNextEntry(ZipEntry(name))
                    zip.write(content.toByteArray())
                    zip.closeEntry()
                }
            }
            val parsed = ZipFile(file).use { EpubParser(ElementMapper()).parse(it) }
            parsed.document.footnotes["OPS/Notes/notes.xhtml#n1"] shouldBe "EPUB note text."
            val chapter = parsed.document.children.single() as BookNode.Section
            chapter.id shouldBe "OPS/Text/ch.xhtml#first"
            val paragraph = chapter.children.filterIsInstance<BookNode.Paragraph>().single()
            paragraph.content.parts.filterIsInstance<InlineNode.Text>()
                .first { it.link != null }.link shouldBe "OPS/Notes/notes.xhtml#n1"
        } finally {
            file.delete()
        }
    }
})
