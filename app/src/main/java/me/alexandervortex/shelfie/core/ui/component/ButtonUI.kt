package me.alexandervortex.shelfie.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import me.alexandervortex.shelfie.core.ui.ext.clipNShadow
import me.alexandervortex.shelfie.core.ui.ext.getColors
import me.alexandervortex.shelfie.core.ui.preview.CombinedPreviews
import me.alexandervortex.shelfie.core.ui.theme.IC_ADD
import me.alexandervortex.shelfie.core.ui.theme.SHAPE_END_L
import me.alexandervortex.shelfie.core.ui.theme.SHAPE_L
import me.alexandervortex.shelfie.core.ui.theme.SHAPE_START_L

private const val MIN_SIZE = 48

const val BUTTON_BIG = 64
const val BUTTON_SMALL = MIN_SIZE

@Composable
fun ButtonUI(
    modifier: Modifier = Modifier,
    modifierAfter: Modifier = Modifier,
    content: @Composable (Color) -> Unit,
    shape: Shape = SHAPE_L,
    containerColor: Color? = null,
    contentColor: Color? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    val colors = getColors()
    val defaultContainerColor = colors.primary
    val defaultContentColor = colors.onPrimary

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .sizeIn(
                minHeight = MIN_SIZE.dp,
                minWidth = MIN_SIZE.dp
            )
            .clipNShadow(shape)
            .background(containerColor ?: defaultContainerColor)
            .then(modifierAfter)
            .then(
                if (onClick != null) Modifier.clickable(enabled = enabled, onClick = onClick)
                else Modifier
            )
    ) { content(contentColor ?: defaultContentColor) }
}

@Composable
@CombinedPreviews
private fun ButtonPreview() {
    CombinedPreviews {
        Row {
            ButtonUI(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                    .padding(32.dp),
                modifierAfter = Modifier.size(BUTTON_BIG.dp),
                onClick = {},
                content = {
                    Icon(
                        imageVector = IC_ADD,
                        contentDescription = null,
                        tint = it
                    )
                }
            )
            ButtonUI(
                modifierAfter = Modifier.size(64.dp),
                content = { Icon(IC_ADD, null, tint = it) }
            )
        }
        Row {
            ButtonUI(
                modifierAfter = Modifier.weight(1f),
                content = { Text(text = "button", color = it) }
            )
            ButtonUI(
                shape = SHAPE_START_L,
                containerColor = getColors().error,
                contentColor = getColors().onError,
                content = { Text(text = "-", color = it) }
            )
            ButtonUI(
                shape = SHAPE_END_L,
                content = { Text(text = "+", color = it) }
            )
        }
    }
}