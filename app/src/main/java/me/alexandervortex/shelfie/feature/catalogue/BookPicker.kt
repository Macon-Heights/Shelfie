package me.alexandervortex.shelfie.feature.catalogue

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val BOOK_MIME_TYPES = arrayOf(
    "application/epub+zip",
    "application/x-fictionbook+xml",
    "application/zip",
    "application/x-zip-compressed",
    "text/xml",
    "application/xml",
    "application/octet-stream"
)

@Composable
internal fun rememberBookPicker(onBookSelected: (Uri) -> Unit): () -> Unit {
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri ?: return@rememberLauncherForActivityResult

        try {
            context.contentResolver.takePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // The provider may only grant temporary access.
        }
        onBookSelected(uri)
    }

    return { picker.launch(BOOK_MIME_TYPES) }
}
