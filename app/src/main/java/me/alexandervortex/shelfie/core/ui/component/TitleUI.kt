package me.alexandervortex.shelfie.core.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import me.alexandervortex.shelfie.core.ui.ext.getColors
import me.alexandervortex.shelfie.core.ui.preview.BookPreviewFactory.getTitles
import me.alexandervortex.shelfie.core.ui.preview.CombinedPreviews

private val DEFAULT_LETTER_SPACING = 8.sp

@Composable
fun TitleUI(
    modifier: Modifier = Modifier,
    text: AnnotatedString?,
    size: Int = 64,
    textAlign: TextAlign = TextAlign.End,
    fontWeight: FontWeight = FontWeight.Thin,
    letterSpacing: TextUnit = DEFAULT_LETTER_SPACING,
    color: Color? = null,
) {
    text?.let {
        Text(
            textAlign = textAlign,
            color = color ?: getColors().onBackground,
            text = text,
            modifier = modifier.fillMaxWidth(),
            fontSize = size.sp,
            lineHeight = size.sp,
            letterSpacing = letterSpacing,
            fontWeight = fontWeight,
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