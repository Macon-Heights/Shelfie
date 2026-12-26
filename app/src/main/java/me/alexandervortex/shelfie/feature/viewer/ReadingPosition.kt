package me.alexandervortex.shelfie.feature.viewer

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import me.alexandervortex.shelfie.domain.model.ReadingPosition
import kotlin.math.roundToInt

internal const val READING_LINE_FRACTION = 0.25f

internal fun LazyListState.readingLinePx(): Int = with(layoutInfo) {
    viewportStartOffset + (viewportSize.height * READING_LINE_FRACTION).roundToInt()
}

internal fun LazyListState.readingPosition(): ReadingPosition? =
    readingPositionAt(readingLinePx(), layoutInfo.visibleItemsInfo)

/** The position represented by the horizontal guide across the reader viewport. */
internal fun readingPositionAt(
    anchorPx: Int,
    visibleItems: List<LazyListItemInfo>,
): ReadingPosition? {
    val item = visibleItems.firstOrNull { anchorPx in it.offset until (it.offset + it.size) }
        ?: visibleItems.lastOrNull { it.offset <= anchorPx }
        ?: visibleItems.firstOrNull()
        ?: return null
    return ReadingPosition(
        index = item.index,
        offsetPx = (anchorPx - item.offset).coerceIn(0, (item.size - 1).coerceAtLeast(0)),
    )
}

/**
 * Scroll to the requested reading pixel, then correct any remaining padding
 * difference against actual measured item coordinates.
 */
internal suspend fun LazyListState.scrollToReadingPosition(
    position: ReadingPosition,
    animated: Boolean = false,
) {
    val line = readingLinePx()
    val offset = position.scrollOffsetFor(line)
    if (animated) animateScrollToItem(position.index, offset)
    else scrollToItem(position.index, offset)

    val item = layoutInfo.visibleItemsInfo.firstOrNull { it.index == position.index } ?: return
    val correction = item.offset + position.offsetPx - line
    if (correction != 0) scrollBy(correction.toFloat())
}
