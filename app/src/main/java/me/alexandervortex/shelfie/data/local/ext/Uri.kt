package me.alexandervortex.shelfie.data.local.ext

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

fun Uri.safeGetFileExtension(context: Context): String? {
    val name = if (scheme == ContentResolver.SCHEME_FILE) {
        lastPathSegment
    } else {
        context.contentResolver.query(
            this, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null
        )?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex != -1 && cursor.moveToFirst()) {
                cursor.getString(nameIndex)
            } else null
        }
    }

    val extension = name?.substringAfterLast('.', "")?.lowercase()
    if (!extension.isNullOrBlank()) return extension

    return when (context.contentResolver.getType(this)) {
        "application/x-fictionbook+xml" -> "fb2"
        "application/epub+zip" -> "epub"
        "application/zip", "application/x-zip-compressed" -> "zip"
        else -> null
    }
}
