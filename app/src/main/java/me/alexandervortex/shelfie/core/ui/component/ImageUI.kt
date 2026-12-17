package me.alexandervortex.shelfie.core.ui.component

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.alexandervortex.shelfie.domain.model.BitmapImageModel
import me.alexandervortex.shelfie.domain.model.ByteImageModel
import me.alexandervortex.shelfie.domain.model.ImageModel
import me.alexandervortex.shelfie.core.ui.preview.BookPreviewFactory.getImages
import me.alexandervortex.shelfie.core.ui.preview.CombinedPreviews

private const val MAX_DECODE_DIMENSION = 2048

@Composable
fun ImageUI(
    modifier: Modifier = Modifier,
    model: ImageModel? = null,
) {
    val bytes = (model as? ByteImageModel)?.image

    // produceState cancels the in-flight job when the source changes or leaves composition.
    // The bitmap is published only after a background decode completes.
    // Key the state holder itself by source identity, not just its coroutine.
    // Otherwise the old bitmap can remain visible while a new source decodes.
    val decodedBitmap = key(bytes) {
        produceState<Bitmap?>(initialValue = null, key1 = bytes) {
            value = bytes?.let { image ->
                withContext(Dispatchers.Default) {
                    decodeSampledBitmap(image)
                }
            }
        }.value
    }

    val bitmap = when (model) {
        is BitmapImageModel -> model.image
        is ByteImageModel -> decodedBitmap
        else -> null
    }

    bitmap?.let {
        Image(
            modifier = modifier,
            bitmap = it.asImageBitmap(),
            contentScale = ContentScale.FillWidth,
            contentDescription = null,
        )
    }
}

/**
 * Avoid allocating a full-resolution bitmap for oversized embedded book images.
 * Both the bounds probe and the actual decode run off the UI thread.
 */
internal fun decodeSampledBitmap(bytes: ByteArray): Bitmap? {
    if (bytes.isEmpty()) return null

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sampleSize = 1
    while (bounds.outWidth / sampleSize > MAX_DECODE_DIMENSION ||
        bounds.outHeight / sampleSize > MAX_DECODE_DIMENSION
    ) {
        sampleSize *= 2
    }

    return BitmapFactory.decodeByteArray(
        bytes,
        0,
        bytes.size,
        BitmapFactory.Options().apply { inSampleSize = sampleSize },
    )
}

@Composable
@CombinedPreviews
fun ImageUIPreview() {
    CombinedPreviews {
        Row {
            val context = LocalContext.current
            val img = getImages().random()
            val bytes = remember(img) {
                context.resources.openRawResource(img).use { it.readBytes() }
            }
            ImageUI(model = ByteImageModel(bytes))
        }
    }
}
