package me.alexandervortex.shelfie.data.mapper

import me.alexandervortex.shelfie.domain.exception.UnsupportedBookFormatException
import me.alexandervortex.shelfie.domain.model.ParsedBookModel
import java.io.File
import java.io.InputStream
import javax.inject.Inject

class BookFormatMapper
@Inject constructor(
    private val fb2: Fb2Mapper,
    private val epub: EpubMapper,
) {

    companion object {
        val SUPPORTED_EXTENSIONS = setOf("fb2", "epub")
    }

    suspend fun map(
        stream: InputStream,
        extension: String,
    ): ParsedBookModel {
        return when (extension.lowercase()) {
            "fb2" -> fb2.map(stream)
            "epub" -> epub.map(stream)
            else -> throw UnsupportedBookFormatException()
        }
    }

    suspend fun map(file: File): ParsedBookModel {
        return when (file.extension.lowercase()) {
            "fb2" -> fb2.map(file)
            "epub" -> epub.map(file)
            else -> throw UnsupportedBookFormatException()
        }
    }
}
