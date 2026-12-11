package com.franco.whereisit

import android.app.Application
import com.franco.whereisit.data.local.AppDatabase
import com.franco.whereisit.data.local.ItemRoomRepository
import com.franco.whereisit.domain.repository.IItemRepository

class WhereIsItApp : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(this)
    }

    val itemRepository: IItemRepository by lazy {
        ItemRoomRepository(database.itemDao())
    }
}