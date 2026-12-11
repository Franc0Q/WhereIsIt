package com.franco.whereisit.domain.repository

import com.franco.whereisit.domain.model.LostItem
import kotlinx.coroutines.flow.Flow

interface IItemRepository {
    fun getItems(): Flow<List<LostItem>>
    suspend fun getById(id: String): LostItem?
    suspend fun searchByTitle(query: String, authorId: String): List<LostItem>
    suspend fun addItem(item: LostItem)
    suspend fun updateItem(item: LostItem)
    suspend fun deleteItem(id: String)
}