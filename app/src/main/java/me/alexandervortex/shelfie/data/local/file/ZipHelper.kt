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
        if (extension == null || (extension != ZIP_EXT && extension !in supportedExtensions)) {
            throw UnsupportedBookFormatException()
        }
        openStream(uri) { stream ->
            if (extension == ZIP_EXT) {
                ZipInputStream(stream).use { zipStream ->
                    var entry = zipStream.nextEntry
                    while (entry != null) {
                        if (!entry.isDirectory && isSupportedContent(entry.name, supportedExtensions)) {
                            val innerExt = entry.name.substringAfterLast('.', "").lowercase()
                            return@use contentAction.invoke(zipStream, innerExt)
                        }
                        entry = zipStream.nextEntry
                    }
                    throw UnsupportedBookFormatException()
                }
            } else {
                contentAction.invoke(stream, extension)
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

    private fun isSupportedContent(fileName: String, supportedExtensions: Set<String>): Boolean {
        return supportedExtensions.any { fileName.endsWith(".$it", ignoreCase = true) }
    }

    private suspend fun <T> openStream(
        uri: Uri, block: suspend (InputStream) -> T
    ): T {
        val stream = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Unable to open book file")
        return stream.use { block(it) }
    }
}
