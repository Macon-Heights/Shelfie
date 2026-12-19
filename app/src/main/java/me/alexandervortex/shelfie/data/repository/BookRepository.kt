package me.alexandervortex.shelfie.data.repository

import android.net.Uri
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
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
import javax.inject.Singleton

private val supportedBooks = setOf("fb2", "epub", "txt", "pdf")

@Singleton
class BookRepository
@Inject constructor(
    private val dao: BookDao,
    private val mapper: BookEntityMapper,
    private val parser: UniversalFileParser,
    private val fileHelper: FileHelper,
    private val zipHelper: ZipHelper
) {

    private val importMutex = Mutex()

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

    suspend fun addBook(uri: Uri) = importMutex.withLock {
        zipHelper.processUriContent(uri, supportedBooks) { stream, extension ->
            val stored = fileHelper.saveBookFileHashed(extension, stream)

            // Importing the same bytes twice must not reset reading progress.
            if (dao.getPreviewById(stored.id) != null) return@processUriContent

            try {
                val parsed = stored.file.inputStream().use { savedStream ->
                    parser.bookParser(savedStream, stored.file.extension)
                } ?: error("Book not supported")

                dao.addBook(
                    mapper.initFirstEntity(stored.id, stored.file.path, parsed)
                )
            } catch (error: Exception) {
                if (stored.isNew) stored.file.delete()
                throw error
            }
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