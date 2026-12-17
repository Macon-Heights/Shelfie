package me.alexandervortex.shelfie.core.ui.preview

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import me.alexandervortex.shelfie.core.ui.ext.getColors
import me.alexandervortex.shelfie.core.ui.theme.ShelfieTheme

@Preview(
    name = "Light Mode",
    showBackground = true,
)
@Preview(
    name = "Dark Mode",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
annotation class CombinedPreviews

@Composable
fun CombinedPreviews(
    content: @Composable ColumnScope.() -> Unit,
) {
    ShelfieTheme {
        Surface(color = getColors().background) {
            Column { content.invoke(this) }
        }
    }
}
