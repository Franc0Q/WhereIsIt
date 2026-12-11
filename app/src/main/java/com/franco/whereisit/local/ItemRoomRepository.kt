package com.franco.whereisit.data.local

import com.franco.whereisit.domain.model.LostItem
import com.franco.whereisit.domain.repository.IItemRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class ItemRoomRepository(private val itemDao: ItemDao) : IItemRepository {

    override fun getItems(): Flow<List<LostItem>> {
        return itemDao.getAllItems().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getById(id: String): LostItem? {
        return itemDao.getItemById(id.trim())?.toDomain()
    }

    override suspend fun searchByTitle(query: String, authorId: String): List<LostItem> {
        return itemDao.searchByTitle(query.trim(), authorId).map { it.toDomain() }
    }

    override suspend fun addItem(item: LostItem) {
        val newItem = item.copy(id = UUID.randomUUID().toString())
        itemDao.insertItem(newItem.toEntity())
    }

    override suspend fun updateItem(item: LostItem) {
        itemDao.updateItem(item.toEntity())
    }

    override suspend fun deleteItem(id: String) {
        itemDao.deleteItemById(id.trim())
    }
}