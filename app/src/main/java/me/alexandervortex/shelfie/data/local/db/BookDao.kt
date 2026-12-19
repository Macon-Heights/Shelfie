package me.alexandervortex.shelfie.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

const val BOOK_TABLE = "book_table"

@Dao
interface BookDao {

    @Query("SELECT * FROM $BOOK_TABLE")
    fun getCatalogueItems(): Flow<List<BookEntity>>

    @Query("DELETE FROM $BOOK_TABLE WHERE id IN (:ids)")
    suspend fun removeCatalogueItems(ids: List<String>)

    @Query("SELECT * FROM $BOOK_TABLE WHERE id = :id LIMIT 1")
    suspend fun getPreviewById(id: String): BookEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addBook(book: BookEntity): Long

    @Query("UPDATE $BOOK_TABLE SET scrollIndex = :index, scrollOffset = :offset, elements = :elements WHERE id = :id")
    suspend fun updateProgress(
        id: String,
        index: Int,
        offset: Int,
        elements: Int
    )
}