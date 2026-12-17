package me.alexandervortex.shelfie.data.repository

import android.net.Uri
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.alexandervortex.shelfie.data.local.db.BookDao
import me.alexandervortex.shelfie.data.mapper.BookEntityMapper
import me.alexandervortex.shelfie.data.local.file.FileHelper
import me.alexandervortex.shelfie.data.parser.UniversalFileParser
import me.alexandervortex.shelfie.data.local.file.ZipHelper
import me.alexandervortex.shelfie.domain.model.CatalogueItemModel
import me.alexandervortex.shelfie.domain.model.PreviewBookModel
import me.alexandervortex.shelfie.domain.model.ProgressBookModel
import me.alexandervortex.shelfie.domain.model.ProgressModel
import me.alexandervortex.shelfie.domain.model.ReadingPosition
import javax.inject.Inject

private val supportedBooks = setOf("fb2", "epub", "txt", "pdf")

class BookRepository
@Inject constructor(
    private val dao: BookDao,
    private val mapper: BookEntityMapper,
    private val parser: UniversalFileParser,
    private val fileHelper: FileHelper,
    private val zipHelper: ZipHelper
) {

    suspend fun previewBook(uri: Uri): PreviewBookModel? {
        return zipHelper.processUriContent(uri, supportedBooks) { stream, extension ->
            parser.bookParser(stream, extension)?.titleInfo
        }
    }

    fun getCatalogueItems(): Flow<List<CatalogueItemModel>> {
        return dao.getCatalogueItems().map { entities ->
            entities.map { mapper.toModel(it) }
        }
    }

    suspend fun removeCatalogueItems(
        books: List<CatalogueItemModel>
    ) {
        dao.removeCatalogueItems(books.map { it.id })
        fileHelper.deleteFiles(books.map { it.localPath })
    }

    suspend fun addBook(uri: Uri) {
        zipHelper.processUriContent(uri, supportedBooks) { stream, extension ->
            val id = System.currentTimeMillis().toString()
            val file = fileHelper.saveBookFile(
                id = id,
                extension = extension,
                stream = stream,
            )

            val model = file.inputStream().use { savedStream ->
                parser.bookParser(savedStream, extension)
            } ?: throw Exception("Book not supported")

            mapper.initFirstEntity(
                id = id,
                localPath = file.path,
                model = model,
            )
        }?.let { entity ->
            dao.addBook(entity)
        }
    }

    suspend fun updateProgress(
        id: String,
        position: ReadingPosition,
        elements: Int,
    ) {
        dao.updateProgress(id, position.index, position.offsetPx, elements)
    }

    suspend fun getBookModelById(id: String): ProgressBookModel? {
        val entity = dao.getPreviewById(id)

        val progressBookModel = entity?.let {
            val progress = ProgressModel(
                position = ReadingPosition(entity.scrollIndex, entity.scrollOffset),
                elements = entity.elements,
            )

            parser.getBookModelById(
                id = entity.id,
                localPath = entity.localPath,
                progress = progress
            )
        }
        return progressBookModel
    }
}