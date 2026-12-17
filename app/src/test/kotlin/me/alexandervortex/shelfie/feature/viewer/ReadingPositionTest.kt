package me.alexandervortex.shelfie.feature.viewer

import androidx.compose.foundation.lazy.LazyListItemInfo
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import me.alexandervortex.shelfie.domain.model.ReadingPosition

class ReadingPositionTest : FunSpec({

    test("the item intersecting the reading line defines the position") {
        readingPositionAt(
            anchorPx = 50,
            visibleItems = listOf(item(2, -80, 120), item(3, 40, 100)),
        ) shouldBe ReadingPosition(index = 3, offsetPx = 10)
    }

    test("a gap is assigned to the preceding item without overflowing its bounds") {
        readingPositionAt(
            anchorPx = 50,
            visibleItems = listOf(item(2, -60, 80), item(3, 65, 100)),
        ) shouldBe ReadingPosition(index = 2, offsetPx = 79)
    }

    test("line above the first item uses the first item") {
        readingPositionAt(
            anchorPx = 20,
            visibleItems = listOf(item(7, 45, 100)),
        ) shouldBe ReadingPosition(index = 7, offsetPx = 0)
    }

    test("unmeasured viewport without visible elements has no reading position") {
        readingPositionAt(anchorPx = 0, visibleItems = emptyList()) shouldBe null
    }

    test("restoration places the same text pixel at the reading line") {
        val position = ReadingPosition(index = 9, offsetPx = 120)
        position.scrollOffsetFor(anchorPx = 80) shouldBe 40
        position.within(elementCount = 5) shouldBe ReadingPosition(index = 4, offsetPx = 120)
        ReadingPosition(index = -3, offsetPx = -10).within(5) shouldBe ReadingPosition()
        position.within(0) shouldBe ReadingPosition()
    }
})

private fun item(i: Int, start: Int, height: Int): LazyListItemInfo =
    mockk {
        every { index } returns i
        every { offset } returns start
        every { size } returns height
    }
