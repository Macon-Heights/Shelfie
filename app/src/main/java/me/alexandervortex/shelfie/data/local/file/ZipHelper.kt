package me.alexandervortex.shelfie.data.local.file

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.alexandervortex.shelfie.data.local.ext.safeGetFileExtension
import me.alexandervortex.shelfie.domain.exception.UnsupportedBookFormatException
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import javax.inject.Inject

private const val ZIP_EXT = "zip"

class ZipHelper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun <T> processUriContent(
        uri: Uri,
        supportedExtensions: Set<String>,
        contentAction: suspend (InputStream, String) -> T
    ): T = withContext(Dispatchers.IO) {
        val extension = uri.safeGetFileExtension(context)
            ?: throw UnsupportedBookFormatException()
        if (extension != ZIP_EXT && extension !in supportedExtensions) {
            throw UnsupportedBookFormatException()
        }

        val stream = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Unable to open book file")

        stream.use {
            if (extension == ZIP_EXT) {
                processZipContent(it, supportedExtensions, contentAction)
            } else {
                contentAction(it, extension)
            }
        }
    }

    suspend fun <T> useZipFile(inputStream: InputStream, block: suspend (ZipFile) -> T): T = withContext(Dispatchers.IO) {
        val tempFile = File.createTempFile("temp_book", ".zip", context.cacheDir)
        try {
            tempFile.outputStream().use { output ->
                inputStream.copyTo(output)
            }
            ZipFile(tempFile).use { zipFile ->
                block(zipFile)
            }
        } finally {
            tempFile.delete()
        }
    }

    private suspend fun <T> processZipContent(
        stream: InputStream,
        supportedExtensions: Set<String>,
        contentAction: suspend (InputStream, String) -> T
    ): T {
        ZipInputStream(stream).use { zipStream ->
            var entry = zipStream.nextEntry
            while (entry != null) {
                val extension = entry.name.substringAfterLast('.', "").lowercase()
                if (!entry.isDirectory && extension in supportedExtensions) {
                    return contentAction(zipStream, extension)
                }
                entry = zipStream.nextEntry
            }
        }
        throw UnsupportedBookFormatException()
    }
}
