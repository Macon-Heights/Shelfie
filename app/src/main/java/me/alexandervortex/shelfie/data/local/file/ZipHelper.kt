package me.alexandervortex.shelfie.data.local.file

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.alexandervortex.shelfie.domain.exception.UnsupportedBookFormatException
import java.io.File
import java.io.InputStream
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import javax.inject.Inject

class ZipHelper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun <T> useZipFile(inputStream: InputStream, block: suspend (ZipFile) -> T): T = withContext(Dispatchers.IO) {
        val tempFile = File.createTempFile("temp_book", ".zip", context.cacheDir)
        try {
            tempFile.outputStream().use { output ->
                inputStream.copyTo(output)
            }
            useZipFile(tempFile, block)
        } finally {
            tempFile.delete()
        }
    }

    suspend fun <T> useZipFile(file: File, block: suspend (ZipFile) -> T): T = withContext(Dispatchers.IO) {
        ZipFile(file).use { block(it) }
    }

    suspend fun <T> withBookEntry(
        stream: InputStream,
        supportedExtensions: Set<String>,
        contentAction: suspend (InputStream, String) -> T
    ): T = withContext(Dispatchers.IO) {
        ZipInputStream(stream).use { zipStream ->
            var entry = zipStream.nextEntry
            while (entry != null) {
                val extension = entry.name.substringAfterLast('.', "").lowercase()
                if (!entry.isDirectory && extension in supportedExtensions) {
                    return@withContext contentAction(zipStream, extension)
                }
                entry = zipStream.nextEntry
            }
        }
        throw UnsupportedBookFormatException()
    }
}
