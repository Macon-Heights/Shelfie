package me.alexandervortex.shelfie.feature.catalogue.component

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.AnimationConstants.DefaultDurationMillis
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.alexandervortex.shelfie.core.ui.component.ProgressUI
import me.alexandervortex.shelfie.core.ui.ext.clipNShadow
import me.alexandervortex.shelfie.core.ui.ext.getColors
import me.alexandervortex.shelfie.domain.model.CatalogueItemModel
import me.alexandervortex.shelfie.feature.catalogue.model.CatalogueItemUIModel
import me.alexandervortex.shelfie.core.ui.preview.CombinedPreviews
import me.alexandervortex.shelfie.core.ui.theme.IC_DELETE
import me.alexandervortex.shelfie.core.ui.theme.SHAPE_M

private const val ROOT_PADDINGS = 16
private const val SPACE_SYMBOL = " "

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogueItemUI(
    model: CatalogueItemUIModel,
    modifier: Modifier = Modifier,
    onSwipeToRemove: (() -> Unit)? = null,
) {
    if (model !is CatalogueItemUIModel.Model || onSwipeToRemove == null) {
        CardContent(model, modifier)
        return
    }

    val onRemove by rememberUpdatedState(onSwipeToRemove)
    val swipeState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onRemove()
                false // Return the card to its place until removal is confirmed.
            } else {
                true
            }
        }
    )

    SwipeToDismissBox(
        state = swipeState,
        modifier = modifier,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            if (swipeState.dismissDirection == SwipeToDismissBoxValue.EndToStart) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(SHAPE_M)
                        .background(getColors().error)
                        .padding(horizontal = ROOT_PADDINGS.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(
                        imageVector = IC_DELETE,
                        contentDescription = null,
                        tint = getColors().onError
                    )
                }
            }
        }
    ) {
        CardContent(model)
    }
}

@Composable
private fun CardContent(
    model: CatalogueItemUIModel,
    modifier: Modifier = Modifier,
) {
    val book = (model as? CatalogueItemUIModel.Model)?.data
    val color = if (book == null) {
        val animatedColor by rememberInfiniteTransition().animateColor(
            initialValue = getColors().surfaceVariant,
            targetValue = getColors().surfaceContainer,
            animationSpec = infiniteRepeatable(
                animation = tween(DefaultDurationMillis * 3, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            )
        )
        animatedColor
    } else {
        getColors().surfaceVariant
    }
    val onColor = getColors().onSurfaceVariant
    val onColorForTitle = getColors().onSurface

    Column(
        modifier = modifier
            .clipNShadow(SHAPE_M)
            .background(color)
            .padding(ROOT_PADDINGS.dp)
    ) {
        Text(
            text = book?.title ?: SPACE_SYMBOL,
            color = onColorForTitle,
            fontSize = 18.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Left
        )
        Spacer(Modifier.size(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            val scrollIndex = book?.scrollIndex
            val elements = book?.elements

            if (scrollIndex != null && elements != null && elements > 0 && scrollIndex > 0) {
                val textValue = (scrollIndex * 100) / elements
                Text(
                    text = "$textValue%",
                    color = onColor,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.Start
                )
            }
            Text(
                text = book?.author ?: SPACE_SYMBOL,
                color = onColor,
                fontWeight = FontWeight.Light,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End
            )
        }
        Spacer(Modifier.size(8.dp))
        ProgressUI(book?.scrollIndex, book?.elements)
    }
}

@Composable
@CombinedPreviews
fun BookComponentPreview() {
    val model = CatalogueItemUIModel.Model(
        data = CatalogueItemModel(
            id = "thisisid",
            localPath = "",
            title = "Harry Potter and the Sorcerer's Stone",
            author = "J.K. Rowling Rowling",
            year = "1001",
            scrollIndex = 50,
            elements = 365,
        )
    )
    CombinedPreviews {
        CatalogueItemUI(model, onSwipeToRemove = {})
    }
}
