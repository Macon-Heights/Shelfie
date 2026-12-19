package me.alexandervortex.shelfie.feature.viewer.component

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import me.alexandervortex.shelfie.feature.viewer.model.StyledText
import me.alexandervortex.shelfie.feature.viewer.model.UI

class ChapterEntriesTest : FunSpec({

    test("chapter indexes match the reader's full element list") {
        val content = listOf(
            UI.EmptyLine,
            heading(1, "Chapter One"),
            UI.ComplexText(listOf(StyledText(emptySet(), "A paragraph"))),
            UI.EmptyLine,
            heading(2, "Chapter Two"),
        )

        chapterEntries(content) shouldBe listOf(
            ChapterEntry(1, "Chapter One", 1),
            ChapterEntry(4, "Chapter Two", 2),
        )
    }

    test("source node ids are used as chapter destinations") {
        val titles = listOf(
            UI.Heading(1, UI.ComplexText(listOf(StyledText(emptySet(), "Intro"))), "fb2#intro"),
            UI.Heading(1, UI.ComplexText(listOf(StyledText(emptySet(), "Intro"))), "fb2#intro-2"),
        )
        chapterEntries(titles).map { it.nodeId } shouldBe listOf("fb2#intro", "fb2#intro-2")
    }

    test("duplicate chapter titles keep distinct destinations") {
        val entries = chapterEntries(listOf(heading(1, "Introduction"), heading(1, "Introduction")))

        entries.map { it.elementIndex } shouldBe listOf(0, 1)
        entries.map { it.title } shouldBe listOf("Introduction", "Introduction")
    }

    test("empty or punctuation-only headings are not clickable") {
        chapterEntries(listOf(
            heading(1, ""),
            heading(1, "  ...  "),
            heading(1, "42"),
        )) shouldBe listOf(ChapterEntry(2, "42", 1))
    }

    test("styled heading parts form a readable title and levels stay in range") {
        chapterEntries(listOf(
            heading(0, "A  ", " chapter\n", " title "),
            heading(8, "Appendix"),
        )) shouldBe listOf(
            ChapterEntry(0, "A chapter title", 1),
            ChapterEntry(1, "Appendix", 6),
        )
    }
})

private fun heading(level: Int, vararg pieces: String) =
    UI.Heading(level, UI.ComplexText(pieces.map { StyledText(emptySet(), it) }))
