package me.alexandervortex.shelfie.feature.viewer.component

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import me.alexandervortex.shelfie.feature.viewer.model.StyledText
import me.alexandervortex.shelfie.feature.viewer.model.UI

class ChapterEntriesTest : FunSpec({

    test("chapter indexes match the reader's full element list") {
        val elements = listOf(
            UI.EmptyLine(),
            heading("chapter-1", 1, "Chapter One"),
            UI.ComplexText(listOf(StyledText(emptySet(), "A paragraph"))),
            UI.EmptyLine(),
            heading("chapter-2", 2, "Chapter Two"),
        )

        chapterEntries(elements) shouldBe listOf(
            ChapterEntry(1, "chapter-1", "Chapter One", 1),
            ChapterEntry(4, "chapter-2", "Chapter Two", 2),
        )
    }

    test("duplicate titles resolve to distinct source IDs") {
        val entries = chapterEntries(listOf(
            heading("id-a", 1, "Introduction"),
            heading("id-b", 1, "Introduction"),
        ))

        entries.map { it.nodeId } shouldBe listOf("id-a", "id-b")
        entries.map { it.elementIndex } shouldBe listOf(0, 1)
    }

    test("empty and punctuation-only headings are ignored") {
        chapterEntries(listOf(
            heading("empty", 1, ""),
            heading("punctuation", 1, "  ...  "),
            heading("number", 1, "42"),
        )) shouldBe listOf(ChapterEntry(2, "number", "42", 1))
    }

    test("styled heading parts form a readable title and levels stay in range") {
        chapterEntries(listOf(
            heading("heading", 0, "A  ", " chapter\n", " title "),
            heading("appendix", 8, "Appendix"),
        )) shouldBe listOf(
            ChapterEntry(0, "heading", "A chapter title", 1),
            ChapterEntry(1, "appendix", "Appendix", 6),
        )
    }

    test("preview headings without source IDs are not navigation targets") {
        val preview = UI.Heading(1, UI.ComplexText(listOf(StyledText(emptySet(), "Loading"))))
        chapterEntries(listOf(preview)) shouldBe emptyList()
    }
})

private fun heading(nodeId: String, level: Int, vararg parts: String) =
    UI.Heading(level, UI.ComplexText(parts.map { StyledText(emptySet(), it) }), nodeId)
