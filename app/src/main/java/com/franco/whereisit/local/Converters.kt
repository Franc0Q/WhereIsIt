package com.franco.whereisit.data.local

import androidx.room.TypeConverter
import com.franco.whereisit.domain.model.CampusZone
import com.franco.whereisit.domain.model.DeliveryMethod
import com.franco.whereisit.domain.model.ItemCategory
import com.franco.whereisit.domain.model.ItemStatus
import java.time.LocalDate

class Converters {
    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? {
        return value?.toString()
    }

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? {
        return value?.let { LocalDate.parse(it) }
    }

    @TypeConverter
    fun fromItemCategory(value: ItemCategory?): String? {
        return value?.name
    }

    @TypeConverter
    fun toItemCategory(value: String?): ItemCategory? {
        return value?.let { ItemCategory.valueOf(it) }
    }

    @TypeConverter
    fun fromItemStatus(value: ItemStatus?): String? {
        return value?.name
    }

    @TypeConverter
    fun toItemStatus(value: String?): ItemStatus? {
        return value?.let { ItemStatus.valueOf(it) }
    }

    @TypeConverter
    fun fromCampusZone(value: CampusZone?): String? {
        return value?.name
    }

    @TypeConverter
    fun toCampusZone(value: String?): CampusZone? {
        return value?.let { CampusZone.valueOf(it) }
    }

    @TypeConverter
    fun fromDeliveryMethod(value: DeliveryMethod?): String? {
        return value?.name
    }

    @TypeConverter
    fun toDeliveryMethod(value: String?): DeliveryMethod? {
        return value?.let { DeliveryMethod.valueOf(it) }
    }
}