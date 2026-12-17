package me.alexandervortex.shelfie.domain.model

/** Location of the text at the reader's 25% viewport line. Offset is in pixels,
 * measured from the top of the element; it is never a TTS sentence index.
 */
data class ReadingPosition(
    val index: Int = 0,
    val offsetPx: Int = 0,
) {
    fun within(elementCount: Int): ReadingPosition =
        if (elementCount <= 0) ReadingPosition()
        else ReadingPosition(index.coerceIn(0, elementCount - 1), offsetPx.coerceAtLeast(0))

    /** The LazyColumn scroll offset needed to put this position at the anchor. */
    fun scrollOffsetFor(anchorPx: Int): Int = offsetPx - anchorPx
}
