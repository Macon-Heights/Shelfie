package me.alexandervortex.shelfie.feature.viewer

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import me.alexandervortex.shelfie.domain.model.BookDocument
import me.alexandervortex.shelfie.domain.model.BookNode
import me.alexandervortex.shelfie.domain.model.InlineNode
import me.alexandervortex.shelfie.domain.model.ParsedBookModel
import me.alexandervortex.shelfie.domain.model.ProgressBookModel
import me.alexandervortex.shelfie.domain.model.ProgressModel
import me.alexandervortex.shelfie.domain.model.RichText
import me.alexandervortex.shelfie.feature.viewer.preview.getTitleInfo

class ViewerNodeIdentityTest : FunSpec({

    test("the reader carries original IDs through to flattened UI elements") {
        val section = BookNode.Section(
            id = "epub:one.xhtml#chapter",
            title = RichText(listOf(InlineNode.Text("Chapter"))),
            children = listOf(
                BookNode.Paragraph(
                    id = "epub:one.xhtml#text",
                    content = RichText(listOf(InlineNode.Text("Paragraph"))),
                ),
                BookNode.EmptyLine(id = "epub:one.xhtml@root/2"),
            ),
        )
        val model = ProgressBookModel(
            id = "book",
            localPath = "book.epub",
            progress = ProgressModel(),
            book = ParsedBookModel(getTitleInfo(), BookDocument(listOf(section))),
        )

        val elements = ViewerUIFactory().getBookUIModel(model)!!.elements
        elements.map { it.nodeId } shouldBe listOf(
            "epub:one.xhtml#chapter",
            "epub:one.xhtml#text",
            "epub:one.xhtml@root/2",
        )
    }
})
