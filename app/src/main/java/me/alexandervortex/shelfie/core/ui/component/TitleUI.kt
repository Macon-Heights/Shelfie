package me.alexandervortex.shelfie.core.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import me.alexandervortex.shelfie.core.ui.ext.getColors
import me.alexandervortex.shelfie.core.ui.preview.BookPreviewFactory.getTitles
import me.alexandervortex.shelfie.core.ui.preview.CombinedPreviews

private const val spacing = 8

@Composable
fun TitleUI(
    modifier: Modifier = Modifier,
    text: AnnotatedString?,
    size: Int = 64,
    letterSpacing: TextUnit = spacing.sp,
    lineHeight: TextUnit = size.sp,
) {
    text?.let {
        Text(
            textAlign = TextAlign.End,
            color = getColors().onBackground,
            text = text,
            modifier = modifier.fillMaxWidth(),
            fontSize = size.sp,
            lineHeight = lineHeight,
            letterSpacing = letterSpacing,
            fontWeight = FontWeight.Thin,
        )
    }
}

@Preview
@Composable
private fun TitlePreview() {
    CombinedPreviews {
        TitleUI(text = AnnotatedString(getTitles().random().first()))
    }
}