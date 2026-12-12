package com.franco.whereisit.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.franco.whereisit.WhereIsItApp
import com.franco.whereisit.domain.model.LostItem
import com.franco.whereisit.domain.repository.IItemRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ItemViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: IItemRepository =
        (application as WhereIsItApp).itemRepository

    val items: StateFlow<List<LostItem>> = repository.getItems()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    suspend fun getItemById(id: String): LostItem? {
        return repository.getById(id)
    }

    // Exact title first, then the newest match
    suspend fun searchByTitle(query: String, authorId: String): LostItem? {
        val results = repository.searchByTitle(query, authorId)
        return results.firstOrNull { it.title.equals(query.trim(), ignoreCase = true) }
            ?: results.firstOrNull()
    }

    fun saveItem(item: LostItem, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.addItem(item)
            onComplete()
        }
    }

    fun updateItem(item: LostItem, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.updateItem(item)
            onComplete()
        }
    }

    fun removeItem(id: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteItem(id)
            onComplete()
        }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ItemViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ItemViewModel(application) as T
            } else {
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}