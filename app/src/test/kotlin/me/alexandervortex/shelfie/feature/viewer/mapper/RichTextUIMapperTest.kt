package me.alexandervortex.shelfie.feature.viewer.mapper

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import me.alexandervortex.shelfie.domain.model.InlineNode
import me.alexandervortex.shelfie.domain.model.RichText
import me.alexandervortex.shelfie.domain.model.TextStyleUIModel
import me.alexandervortex.shelfie.feature.viewer.model.StyledText
import me.alexandervortex.shelfie.feature.viewer.model.UI

class RichTextUIMapperTest : FunSpec({

    test("preserves text style marks and adds link marks") {
        val source = RichText(
            listOf(InlineNode.Text("chapter", setOf(TextStyleUIModel.Bold), "chapter.xhtml#one"))
        )

        source.toComplexText() shouldBe UI.ComplexText(
            listOf(
                StyledText(
                    setOf(TextStyleUIModel.Bold, TextStyleUIModel.Link("chapter.xhtml#one")),
                    "chapter",
                )
            )
        )
    }

    test("keeps explicit newlines for paragraph content") {
        val source = RichText(
            listOf(InlineNode.Text("first"), InlineNode.LineBreak, InlineNode.Text("second"))
        )

        source.toComplexText() shouldBe UI.ComplexText(
            listOf(
                StyledText(emptySet(), "first"),
                StyledText(emptySet(), "\n"),
                StyledText(emptySet(), "second"),
            )
        )
    }

    test("omits heading line breaks while retaining heading text") {
        val source = RichText(
            listOf(InlineNode.Text("first"), InlineNode.LineBreak, InlineNode.Text("second"))
        )

        source.toComplexText(includeLineBreaks = false) shouldBe UI.ComplexText(
            listOf(
                StyledText(emptySet(), "first"),
                StyledText(emptySet(), "second"),
            )
        )
    }
})
