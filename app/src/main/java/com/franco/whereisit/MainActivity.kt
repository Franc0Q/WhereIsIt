package com.franco.whereisit

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.franco.whereisit.domain.model.LostItem
import com.franco.whereisit.domain.model.User
import com.franco.whereisit.util.EXTRA_ITEM_ID
import com.franco.whereisit.util.Util
import com.franco.whereisit.viewmodel.ItemViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.util.UUID
import com.franco.whereisit.domain.model.CampusZone
import com.franco.whereisit.domain.model.ItemCategory
import com.franco.whereisit.domain.model.ItemStatus
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.time.LocalDate

class MainActivity : AppCompatActivity(), OnItemClickListener {

    private val itemViewModel: ItemViewModel by viewModels {
        ItemViewModel.Factory(application)
    }

    private lateinit var itemAdapter: ItemListAdapter
    private lateinit var etSearch: TextInputEditText
    private lateinit var tvEmpty: TextView
    private var allItems: List<LostItem> = emptyList()
    private var selectedStatus: ItemStatus? = null
    private var selectedCategory: ItemCategory? = null
    private var selectedZone: CampusZone? = null
    private var selectedDays: Int? = null // null = any date, 0 = today, 7 or 30 = last days

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val recycler = findViewById<RecyclerView>(R.id.rvItems_main)
        tvEmpty = findViewById(R.id.tvEmpty_main)
        etSearch = findViewById(R.id.etSearch_main)

        itemAdapter = ItemListAdapter(emptyList(), this)
        recycler.layoutManager = LinearLayoutManager(applicationContext)
        recycler.adapter = itemAdapter

        etSearch.doAfterTextChanged { showItems() }

        setupFilters()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                itemViewModel.items.collect { items ->
                    allItems = items
                    showItems()
                }
            }
        }

        val fabPublish = findViewById<ExtendedFloatingActionButton>(R.id.fabPublish_main)
        fabPublish.setOnClickListener(View.OnClickListener { view ->
            Util.openActivity(this, ItemFormActivity::class.java)
        })

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav_main)
        Util.setupBottomNav(this, bottomNav, R.id.nav_home)

        askUserName()
    }

    override fun onResume() {
        super.onResume()
        findViewById<BottomNavigationView>(R.id.bottomNav_main).selectedItemId = R.id.nav_home
    }

    private fun showItems() {
        val query = etSearch.text.toString().trim()
        val status = selectedStatus
        val category = selectedCategory
        val zone = selectedZone
        val days = selectedDays

        val filtered = allItems.filter { item ->
            val matchesQuery = query.isEmpty() ||
                    item.title.contains(query, ignoreCase = true) ||
                    item.description.contains(query, ignoreCase = true)
            val matchesStatus = status == null || item.status == status
            val matchesCategory = category == null || item.category == category
            val matchesZone = zone == null || item.zone == zone
            val matchesDate = days == null ||
                    !item.eventDate.isBefore(LocalDate.now().minusDays(days.toLong()))

            matchesQuery && matchesStatus && matchesCategory && matchesZone && matchesDate
        }
        itemAdapter.updateItems(filtered)
        tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun setupFilters() {
        val groupStatus = findViewById<ChipGroup>(R.id.chipGroupStatus_main)
        groupStatus.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedStatus = when (checkedIds.firstOrNull()) {
                R.id.chipLost_main -> ItemStatus.LOST
                R.id.chipFound_main -> ItemStatus.FOUND
                R.id.chipDelivered_main -> ItemStatus.DELIVERED
                else -> null
            }
            showItems()
        }

        val chipCategory = findViewById<Chip>(R.id.chipCategory_main)
        chipCategory.setOnClickListener { showCategoryDialog(chipCategory) }

        val chipZone = findViewById<Chip>(R.id.chipZone_main)
        chipZone.setOnClickListener { showZoneDialog(chipZone) }

        val chipDate = findViewById<Chip>(R.id.chipDate_main)
        chipDate.setOnClickListener { showDateDialog(chipDate) }
    }

    private fun showCategoryDialog(chip: Chip) {
        val categories = ItemCategory.entries
        val labels = listOf(getString(R.string.filter_all)) +
                categories.map { Util.categoryLabel(this, it) }

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.filter_category)
            .setItems(labels.toTypedArray()) { _, which ->
                selectedCategory = if (which == 0) null else categories[which - 1]
                chip.text = if (which == 0) getString(R.string.filter_category) else labels[which]
                showItems()
            }
            .show()
    }

    private fun showZoneDialog(chip: Chip) {
        val zones = CampusZone.entries
        val labels = listOf(getString(R.string.filter_all)) +
                zones.map { Util.zoneLabel(this, it) }

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.filter_zone)
            .setItems(labels.toTypedArray()) { _, which ->
                selectedZone = if (which == 0) null else zones[which - 1]
                chip.text = if (which == 0) getString(R.string.filter_zone) else labels[which]
                showItems()
            }
            .show()
    }

    private fun showDateDialog(chip: Chip) {
        val days = listOf<Int?>(null, 0, 7, 30)
        val labels = listOf(
            getString(R.string.filter_all),
            getString(R.string.date_today),
            getString(R.string.filter_date_week),
            getString(R.string.filter_date_month)
        )

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.filter_date)
            .setItems(labels.toTypedArray()) { _, which ->
                selectedDays = days[which]
                chip.text = if (which == 0) getString(R.string.filter_date) else labels[which]
                showItems()
            }
            .show()
    }

    // Only the author can edit a post
    override fun onItemClick(item: LostItem) {
        val user = Util.getCurrentUser(this)
        if (user != null && item.authorId == user.id) {
            Util.openActivity(this, ItemFormActivity::class.java, EXTRA_ITEM_ID, item.id)
        }
    }

    private fun askUserName() {
        if (Util.getCurrentUser(this) != null) return

        val input = TextInputEditText(this)
        input.hint = getString(R.string.dialog_name_hint)

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_name_title)
            .setMessage(R.string.dialog_name_message)
            .setView(input)
            .setCancelable(false)
            .setPositiveButton(R.string.action_confirm, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val name = input.text.toString().trim()
                if (name.isEmpty()) {
                    input.error = getString(R.string.error_name_required)
                } else {
                    Util.saveCurrentUser(
                        this,
                        User(id = UUID.randomUUID().toString(), name = name)
                    )
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }
}