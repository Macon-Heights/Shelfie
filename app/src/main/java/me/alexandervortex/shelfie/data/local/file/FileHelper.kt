package me.alexandervortex.shelfie.data.local.file

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.io.IOException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

data class StoredBookFile(val id: String, val file: File, val isNew: Boolean)

@Singleton
class FileHelper
@Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val saveMutex = Mutex()

    private val booksDir: File
        get() = File(context.filesDir, "books").apply { if (!exists()) mkdirs() }

    suspend fun getFile(path: String): File? = withContext(Dispatchers.IO) {
        val file = File(path)
        if (file.exists()) file else null
    }

    suspend fun saveBookFileHashed(
        extension: String,
        stream: InputStream,
    ): StoredBookFile = withContext(Dispatchers.IO) {
        val temporary = File.createTempFile("book-", ".tmp", booksDir)
        try {
            val id = temporary.outputStream().use { stream.copyAndHash(it) }
            saveMutex.withLock {
                val existing = booksDir.listFiles()?.firstOrNull {
                    it.isFile && it.nameWithoutExtension == id
                }
                if (existing != null) {
                    StoredBookFile(id, existing, isNew = false)
                } else {
                    val target = File(booksDir, "$id.${extension.lowercase()}")
                    if (!temporary.renameTo(target)) {
                        throw IOException("Failed to save imported book")
                    }
                    StoredBookFile(id, target, isNew = true)
                }
            }
        } finally {
            temporary.delete()
        }
    }

    suspend fun deleteFiles(paths: List<String>) = withContext(Dispatchers.IO) {
        paths.forEach { path ->
            runCatching {
                File(path).takeIf(File::exists)?.delete()
            }
        }
    }
}
