package com.franco.whereisit.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.franco.whereisit.domain.model.CampusZone
import com.franco.whereisit.domain.model.Coordinates
import com.franco.whereisit.domain.model.DeliveryMethod
import com.franco.whereisit.domain.model.ItemCategory
import com.franco.whereisit.domain.model.ItemStatus
import com.franco.whereisit.domain.model.LostItem
import java.time.LocalDate

@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: ItemCategory,
    val status: ItemStatus,
    val zone: CampusZone,
    val latitude: Double,
    val longitude: Double,
    val photoUri: String?,
    val eventDate: LocalDate,
    val createdDate: LocalDate,
    val authorId: String,
    val authorName: String,
    val deliveryMethod: DeliveryMethod?
)

fun ItemEntity.toDomain(): LostItem {
    return LostItem(
        id = id,
        title = title,
        description = description,
        category = category,
        status = status,
        zone = zone,
        coordinates = Coordinates(latitude, longitude),
        photoUri = photoUri,
        eventDate = eventDate,
        createdDate = createdDate,
        authorId = authorId,
        authorName = authorName,
        deliveryMethod = deliveryMethod
    )
}

fun LostItem.toEntity(): ItemEntity {
    return ItemEntity(
        id = id,
        title = title,
        description = description,
        category = category,
        status = status,
        zone = zone,
        latitude = coordinates.latitude,
        longitude = coordinates.longitude,
        photoUri = photoUri,
        eventDate = eventDate,
        createdDate = createdDate,
        authorId = authorId,
        authorName = authorName,
        deliveryMethod = deliveryMethod
    )
}