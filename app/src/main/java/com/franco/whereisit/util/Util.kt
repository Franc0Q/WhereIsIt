package com.franco.whereisit.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.franco.whereisit.MainActivity
import com.franco.whereisit.MapActivity
import com.franco.whereisit.MyItemsActivity
import com.franco.whereisit.R
import com.franco.whereisit.domain.model.CampusZone
import com.franco.whereisit.domain.model.ItemCategory
import com.franco.whereisit.domain.model.ItemStatus
import com.franco.whereisit.domain.model.User
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

const val EXTRA_ITEM_ID = "com.franco.whereisit.ItemId"

object Util {

    // Placeholder: replace with the coordinates of your campus
    const val DEFAULT_LATITUDE = 9.9341
    const val DEFAULT_LONGITUDE = -84.0877

    const val MIN_TITLE_LENGTH = 3

    private const val PREFS_NAME = "whereisit_prefs"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_NAME = "user_name"

    fun openActivity(
        context: Context,
        objClass: Class<*>,
        extraName: String = "",
        value: String? = null
    ) {
        val intent = Intent(context, objClass).apply { putExtra(extraName, value) }
        context.startActivity(intent)
    }

    // Example: "Oct 23, 2026" (changes with the phone language)
    fun formatDate(date: LocalDate): String {
        return date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
    }

    // "Today", "Yesterday" or the formatted date
    fun getDateLabel(context: Context, date: LocalDate): String {
        val today = LocalDate.now()
        return when (date) {
            today -> context.getString(R.string.date_today)
            today.minusDays(1) -> context.getString(R.string.date_yesterday)
            else -> formatDate(date)
        }
    }

    fun getCurrentUser(context: Context): User? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val id = prefs.getString(KEY_USER_ID, null)
        val name = prefs.getString(KEY_USER_NAME, null)
        return if (id != null && name != null) User(id, name) else null
    }

    fun saveCurrentUser(context: Context, user: User) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_USER_ID, user.id)
            .putString(KEY_USER_NAME, user.name)
            .apply()
    }

    fun categoryLabel(context: Context, category: ItemCategory): String {
        return context.getString(
            when (category) {
                ItemCategory.BACKPACK -> R.string.category_backpack
                ItemCategory.KEYS -> R.string.category_keys
                ItemCategory.PHONE -> R.string.category_phone
                ItemCategory.DOCUMENTS -> R.string.category_documents
                ItemCategory.CLOTHES -> R.string.category_clothing
                ItemCategory.BOTTLES -> R.string.category_bottles
                ItemCategory.WALLET -> R.string.category_wallet
                ItemCategory.OTHER -> R.string.category_other
                ItemCategory.ELECTRONICS -> R.string.category_electronics
            }
        )
    }

    fun zoneLabel(context: Context, zone: CampusZone): String {
        return context.getString(
            when (zone) {
                CampusZone.LIBRARY -> R.string.zone_library
                CampusZone.CAFETERIA -> R.string.zone_cafeteria
                CampusZone.BUILDING_A -> R.string.zone_building_a
                CampusZone.BUILDING_B -> R.string.zone_building_b
                CampusZone.GYM -> R.string.zone_gym
                CampusZone.PARKING -> R.string.zone_parking
                CampusZone.OTHER -> R.string.zone_other
            }
        )
    }

    fun statusLabel(context: Context, status: ItemStatus): String {
        return context.getString(
            when (status) {
                ItemStatus.LOST -> R.string.status_lost
                ItemStatus.FOUND -> R.string.status_found
                ItemStatus.DELIVERED -> R.string.status_delivered
            }
        )
    }

    fun setupBottomNav(activity: Activity, bottomNav: BottomNavigationView, currentItemId: Int) {
        bottomNav.selectedItemId = currentItemId
        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId != currentItemId) {
                val target = when (item.itemId) {
                    R.id.nav_map -> MapActivity::class.java
                    R.id.nav_my_posts -> MyItemsActivity::class.java
                    else -> MainActivity::class.java
                }
                val intent = Intent(activity, target)
                if (target == MainActivity::class.java) {
                    // Go back to the existing main screen and close the others
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    activity.startActivity(intent)
                } else {
                    activity.startActivity(intent)
                    // Switching between Map and My posts does not stack screens
                    if (activity !is MainActivity) activity.finish()
                }
            }
            true
        }
    }
}