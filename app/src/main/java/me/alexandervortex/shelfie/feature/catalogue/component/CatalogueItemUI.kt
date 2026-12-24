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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import me.alexandervortex.shelfie.core.ui.theme.IC_UNCHECK
import me.alexandervortex.shelfie.core.ui.theme.SHAPE_M

private const val ROOT_PADDINGS = 16
private const val SPACE_SYMBOL = " "

@Composable
fun CatalogueItemUI(
    isRemoveMode: Boolean,
    model: CatalogueItemUIModel,
    modifier: Modifier = Modifier,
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

        when (model) {
            is CatalogueItemUIModel.Model -> BookCard(book = model.data)
            CatalogueItemUIModel.Skeleton -> BookCardSkeleton()
        }
    }
}

@Composable
fun BookCard(
    book: CatalogueItemModel,
    modifier: Modifier = Modifier,
) {
    BookCardContent(
        title = book.title ?: SPACE_SYMBOL,
        author = book.author ?: SPACE_SYMBOL,
        scrollIndex = book.scrollIndex,
        elements = book.elements,
        color = getColors().surfaceVariant,
        modifier = modifier,
    )
}

@Composable
fun BookCardSkeleton(
    modifier: Modifier = Modifier,
) {
    val animatedColor by rememberInfiniteTransition().animateColor(
        initialValue = getColors().surfaceVariant,
        targetValue = getColors().surfaceContainer,
        animationSpec = infiniteRepeatable(
            animation = tween(DefaultDurationMillis * 3, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    BookCardContent(
        title = SPACE_SYMBOL,
        author = SPACE_SYMBOL,
        scrollIndex = null,
        elements = null,
        color = animatedColor,
        modifier = modifier,
    )
}

@Composable
private fun BookCardContent(
    title: String,
    author: String,
    scrollIndex: Int?,
    elements: Int?,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val onColor = getColors().onSurfaceVariant
    val onColorForTitle = getColors().onSurface

    Column(
        modifier = modifier
            .clipNShadow(SHAPE_M)
            .background(color)
            .padding(ROOT_PADDINGS.dp)
    ) {
        Text(
            text = title,
            color = onColorForTitle,
            fontSize = 18.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Left
        )
        Spacer(Modifier.size(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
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
                text = author,
                color = onColor,
                fontWeight = FontWeight.Light,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End
            )
        }
        Spacer(Modifier.size(8.dp))
        ProgressUI(scrollIndex, elements)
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
        CatalogueItemUI(true, model, Modifier)
    }
}

@Composable
@CombinedPreviews
fun BookCardSkeletonPreview() {
    CombinedPreviews {
        BookCardSkeleton()
    }
}
