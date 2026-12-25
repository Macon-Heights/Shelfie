package me.alexandervortex.shelfie.data.parser

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.alexandervortex.shelfie.data.local.file.FileHelper
import me.alexandervortex.shelfie.data.local.file.ZipHelper
import me.alexandervortex.shelfie.domain.model.ParsedBookModel
import me.alexandervortex.shelfie.domain.model.ProgressBookModel
import me.alexandervortex.shelfie.domain.model.ProgressModel
import me.alexandervortex.shelfie.domain.exception.UnsupportedBookFormatException
import java.io.InputStream
import java.util.zip.ZipFile
import javax.inject.Inject

class UniversalFileParser
@Inject constructor(
    private val fb2: Fb2Parser,
    private val epub: EpubParser,
    private val zipHelper: ZipHelper,
    private val fileHelper: FileHelper,
) {

    companion object {
        val SUPPORTED_EXTENSIONS = setOf("fb2", "epub")
    }

    suspend fun bookParser(
        stream: InputStream,
        extension: String
    ): ParsedBookModel {
        return when (extension.lowercase()) {
            "fb2" -> fb2.parse(stream)
            "epub" -> zipHelper.useZipFile(stream) { epub.parse(it) }
            else -> throw UnsupportedBookFormatException()
        }
    }

    suspend fun getBookModelById(
        id: String,
        localPath: String,
        progress: ProgressModel
    ): ProgressBookModel? {
        return withContext(Dispatchers.IO) {
            val file = fileHelper.getFile(localPath) ?: return@withContext null
            val extension = file.extension
            val parsed = when (extension.lowercase()) {
                "fb2" -> fb2.parse(file.inputStream())
                "epub" -> ZipFile(file).use { epub.parse(it) }
                else -> null
            } ?: return@withContext null

            ProgressBookModel(
                id = id,
                localPath = localPath,
                progress = progress,
                book = parsed
            )
        }
    }
}
