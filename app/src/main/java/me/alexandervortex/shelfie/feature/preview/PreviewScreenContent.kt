package me.alexandervortex.shelfie.feature.preview

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.alexandervortex.shelfie.R
import me.alexandervortex.shelfie.domain.model.ByteImageModel
import me.alexandervortex.shelfie.domain.model.PreviewBookModel
import me.alexandervortex.shelfie.core.ui.component.ButtonUI
import me.alexandervortex.shelfie.core.ui.component.CarouselImageUI
import me.alexandervortex.shelfie.core.ui.component.ImageUI
import me.alexandervortex.shelfie.core.ui.ext.getColors
import me.alexandervortex.shelfie.core.ui.preview.BookPreviewFactory.getImages
import me.alexandervortex.shelfie.core.ui.preview.CombinedPreviews
import me.alexandervortex.shelfie.feature.viewer.preview.getTitleInfo

private const val COVER_HEIGHT = 256
private const val CAROUSEL_HEIGHT = 144
private const val HORIZONTAL_PADDING = 24
private const val SECTION_GAP = 24

@Composable
fun PreviewScreenContent(
    state: PreviewBookModel,
    onImport: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(HORIZONTAL_PADDING.dp),
            verticalArrangement = Arrangement.spacedBy(SECTION_GAP.dp)
        ) {
            ImageUI(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = COVER_HEIGHT.dp),
                model = state.coverImage,
                contentScale = ContentScale.Fit,
            )

            BookHeader(title = state.title, author = state.author)

            CarouselImageUI(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(CAROUSEL_HEIGHT.dp),
                images = state.gallery,
            )

            state.annotation?.takeIf { it.isNotBlank() }?.let { annotation ->
                Text(
                    text = annotation,
                    style = MaterialTheme.typography.bodyLarge,
                    color = getColors().onBackground,
                )
            }
        }

        ButtonUI(
            modifier = Modifier
                .padding(horizontal = HORIZONTAL_PADDING.dp, vertical = 16.dp)
                .fillMaxWidth(),
            modifierAfter = Modifier.clickable(onClick = onImport),
            content = {
                Text(text = stringResource(R.string.add_book_import_title), color = it)
            }
        )
    }
}

@Composable
private fun BookHeader(title: String?, author: String?) {
    val bookTitle = title?.takeIf { it.isNotBlank() }
    val bookAuthor = author?.takeIf { it.isNotBlank() }
    if (bookTitle == null && bookAuthor == null) return

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        bookTitle?.let {
            Text(
                text = it,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Medium,
                color = getColors().onBackground,
            )
        }
        bookAuthor?.let {
            Text(
                text = it,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.titleMedium,
                color = getColors().onSurfaceVariant,
            )
        }
    }
}

@CombinedPreviews
@Composable
private fun AddScreenPreview() {
    CombinedPreviews {
        val context = LocalContext.current
        val cover = remember {
            ByteImageModel(context.resources.openRawResource(getImages().random()).readBytes())
        }
        val screens = remember {
            getImages().map { ByteImageModel(context.resources.openRawResource(it).readBytes()) }
        }
        val state = getTitleInfo(cover, screens).copy(
            title = "Путешествие по неизведанным мирам: подробная история одного необыкновенного приключения"
        )
        PreviewScreenContent(state) {}
    }
}