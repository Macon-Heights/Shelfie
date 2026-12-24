package me.alexandervortex.shelfie.feature.catalogue.component

import me.alexandervortex.shelfie.core.ui.component.ProgressUI

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.AnimationConstants.DefaultDurationMillis
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.alexandervortex.shelfie.core.ui.ext.clipNShadow
import me.alexandervortex.shelfie.core.ui.ext.getColors
import me.alexandervortex.shelfie.domain.model.CatalogueItemModel
import me.alexandervortex.shelfie.feature.catalogue.model.CatalogueItemUIModel
import me.alexandervortex.shelfie.core.ui.preview.CombinedPreviews
import me.alexandervortex.shelfie.core.ui.theme.IC_CHECK
import me.alexandervortex.shelfie.core.ui.theme.IC_DELETE
import me.alexandervortex.shelfie.core.ui.theme.IC_UNCHECK
import me.alexandervortex.shelfie.core.ui.theme.SHAPE_M

private const val ROOT_PADDINGS = 16
private const val SPACE_SYMBOL = " "

@Composable
fun CatalogueItemUI(
    isRemoveMode: Boolean,
    model: CatalogueItemUIModel,
    modifier: Modifier = Modifier,
    onSwipeToRemove: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isRemoveMode && model is CatalogueItemUIModel.Model) {
            Image(
                modifier = Modifier
                    .size(32.dp)
                    .clipNShadow(SHAPE_M)
                    .background(getColors().surfaceVariant),
                imageVector = if (model.isChecked) IC_CHECK else IC_UNCHECK,
                contentDescription = null,
                colorFilter = ColorFilter.tint(getColors().primary)
            )
            Spacer(Modifier.size(16.dp))
        }

        if (!isRemoveMode && model is CatalogueItemUIModel.Model && onSwipeToRemove != null) {
            SwipeToRemoveCard(onSwipeToRemove) {
                CardContent(model)
            }
        } else {
            CardContent(model)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToRemoveCard(
    onSwipeToRemove: () -> Unit,
    content: @Composable () -> Unit,
) {
    val currentOnSwipeToRemove by rememberUpdatedState(onSwipeToRemove)
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                currentOnSwipeToRemove()
                false // Keep the card until the caller confirms removal.
            } else {
                true
            }
        }
    )

    SwipeToDismissBox(
        state = state,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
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
    ) {
        content()
    }
}

@Composable
private fun CardContent(model: CatalogueItemUIModel) {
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
        modifier = Modifier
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
        isChecked = false,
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
        CatalogueItemUI(false, model, onSwipeToRemove = {})
        Spacer(Modifier.size(16.dp))
        CatalogueItemUI(true, model, Modifier)
    }
}
