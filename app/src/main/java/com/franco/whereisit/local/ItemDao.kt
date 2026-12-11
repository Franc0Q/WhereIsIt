package com.franco.whereisit.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Query("SELECT * FROM items ORDER BY createdDate DESC, rowid DESC")
    fun getAllItems(): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE id = :idItem")
    suspend fun getItemById(idItem: String): ItemEntity?

    @Query("SELECT * FROM items WHERE authorId = :authorId AND title LIKE '%' || :query || '%' ORDER BY createdDate DESC, rowid DESC")
    suspend fun searchByTitle(query: String, authorId: String): List<ItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ItemEntity)

    @Update
    suspend fun updateItem(item: ItemEntity)

    @Query("DELETE FROM items WHERE id = :idItem")
    suspend fun deleteItemById(idItem: String)
}