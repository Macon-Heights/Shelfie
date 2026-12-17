package me.alexandervortex.shelfie.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import me.alexandervortex.shelfie.core.ui.ext.getColors
import me.alexandervortex.shelfie.core.ui.theme.SHAPE_S

@Composable
fun ProgressUI(scrollIndex: Int?, elements: Int?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(SHAPE_S)
    ) {
        if (scrollIndex != null && elements != null) {
            if (scrollIndex > 0 && elements > 0 && scrollIndex <= elements) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(scrollIndex.toFloat())
                        .clip(SHAPE_S)
                        .background(getColors().onSurfaceVariant)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight((elements - scrollIndex).toFloat())
                        .background(getColors().onSurfaceVariant.copy(alpha = 0.3f))
                )
            }
        }
    }
}

