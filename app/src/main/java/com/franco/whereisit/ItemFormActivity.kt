package com.franco.whereisit

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.franco.whereisit.domain.model.CampusZone
import com.franco.whereisit.domain.model.Coordinates
import com.franco.whereisit.domain.model.ItemCategory
import com.franco.whereisit.domain.model.ItemStatus
import com.franco.whereisit.domain.model.LostItem
import com.franco.whereisit.util.EXTRA_ITEM_ID
import com.franco.whereisit.util.Util
import com.franco.whereisit.viewmodel.ItemViewModel
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.time.LocalDate

class ItemFormActivity : AppCompatActivity() {

    private val itemViewModel: ItemViewModel by viewModels {
        ItemViewModel.Factory(application)
    }

    private lateinit var toolbar: MaterialToolbar
    private lateinit var etSearch: TextInputEditText
    private lateinit var toggleType: MaterialButtonToggleGroup
    private lateinit var etTitle: TextInputEditText
    private lateinit var actCategory: MaterialAutoCompleteTextView
    private lateinit var actZone: MaterialAutoCompleteTextView
    private lateinit var etDescription: TextInputEditText
    private lateinit var etLocation: TextInputEditText
    private lateinit var etDate: TextInputEditText
    private lateinit var btnSave: MaterialButton
    private lateinit var btnDelete: MaterialButton

    // Not null when we are editing an existing post
    private var editingItem: LostItem? = null
    private var coordinates: Coordinates? = null
    private var photoUri: String? = null

    private var selectedCategory = ItemCategory.OTHER
    private var selectedZone = CampusZone.OTHER
    private var selectedDate: LocalDate = LocalDate.now()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_item_form)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        toolbar = findViewById(R.id.toolbar_form)
        etSearch = findViewById(R.id.etSearch_form)
        toggleType = findViewById(R.id.toggleType_form)
        etTitle = findViewById(R.id.etTitle_form)
        actCategory = findViewById(R.id.actCategory_form)
        actZone = findViewById(R.id.actZone_form)
        etDescription = findViewById(R.id.etDescription_form)
        etLocation = findViewById(R.id.etLocation_form)
        etDate = findViewById(R.id.etDate_form)
        btnSave = findViewById(R.id.btnSave_form)
        btnDelete = findViewById(R.id.btnDelete_form)
        val btnSearch = findViewById<ImageButton>(R.id.btnSearch_form)

        setupDropdowns()

        toolbar.setNavigationOnClickListener { finish() }
        btnSearch.setOnClickListener { searchItem(etSearch.text.toString()) }
        etDate.setOnClickListener { showDatePickerDialog() }
        etLocation.setOnClickListener { pickLocation() }
        btnSave.setOnClickListener { onSaveClicked() }
        btnDelete.setOnClickListener { confirmDelete() }

        cleanScreen()

        val itemId = intent.getStringExtra(EXTRA_ITEM_ID)
        if (!itemId.isNullOrBlank()) {
            loadItemById(itemId)
        }
    }

    // ---------- Dropdowns ----------

    private fun setupDropdowns() {
        val categories = ItemCategory.entries
        actCategory.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1,
                categories.map { Util.categoryLabel(this, it) })
        )
        actCategory.setOnItemClickListener { _, _, position, _ ->
            selectedCategory = categories[position]
        }

        val zones = CampusZone.entries
        actZone.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1,
                zones.map { Util.zoneLabel(this, it) })
        )
        actZone.setOnItemClickListener { _, _, position, _ ->
            selectedZone = zones[position]
        }
    }

    // ---------- Date and location ----------

    private fun showDatePickerDialog() {
        val dialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
                etDate.setText(Util.formatDate(selectedDate))
            },
            selectedDate.year,
            selectedDate.monthValue - 1,
            selectedDate.dayOfMonth
        )
        dialog.setTitle(R.string.form_date_picker_title)
        dialog.show()
    }

    private fun showLocation(location: Coordinates) {
        etLocation.setText(
            getString(
                R.string.form_location_value,
                location.latitude.toString(),
                location.longitude.toString()
            )
        )
    }

    // The map will not be implemented: the default campus coordinates are used
    private fun pickLocation() {
        val location = Coordinates(Util.DEFAULT_LATITUDE, Util.DEFAULT_LONGITUDE)
        coordinates = location
        showLocation(location)
    }

    // ---------- Search / Read ----------

    private fun searchItem(query: String) {
        if (query.isBlank()) return
        val user = Util.getCurrentUser(this) ?: return
        lifecycleScope.launch {
            val item = itemViewModel.searchByTitle(query, user.id)
            if (item == null) {
                Toast.makeText(this@ItemFormActivity, getString(R.string.detail_not_found),
                    Toast.LENGTH_LONG).show()
            } else {
                fillForm(item)
            }
        }
    }

    private fun loadItemById(id: String) {
        lifecycleScope.launch {
            val item = itemViewModel.getItemById(id)
            if (item == null) {
                Toast.makeText(this@ItemFormActivity, getString(R.string.detail_not_found),
                    Toast.LENGTH_LONG).show()
            } else {
                fillForm(item)
            }
        }
    }

    private fun fillForm(item: LostItem) {
        editingItem = item
        coordinates = item.coordinates
        photoUri = item.photoUri

        etTitle.setText(item.title)
        etDescription.setText(item.description)

        selectedCategory = item.category
        actCategory.setText(Util.categoryLabel(this, item.category), false)
        selectedZone = item.zone
        actZone.setText(Util.zoneLabel(this, item.zone), false)

        selectedDate = item.eventDate
        etDate.setText(Util.formatDate(selectedDate))
        showLocation(item.coordinates)

        toggleType.check(
            if (item.status == ItemStatus.FOUND) R.id.btnTypeFound_form
            else R.id.btnTypeLost_form
        )
        setEditMode(true)
    }

    // ---------- Create / Update ----------

    @StringRes
    private fun validate(title: String, description: String): Int? {
        return when {
            title.trim().length < Util.MIN_TITLE_LENGTH -> R.string.error_title_required
            description.isBlank() -> R.string.error_description_required
            coordinates == null -> R.string.error_location_required
            else -> null
        }
    }

    private fun currentStatus(): ItemStatus {
        val existing = editingItem
        if (existing != null && existing.status == ItemStatus.DELIVERED) {
            return ItemStatus.DELIVERED
        }
        return if (toggleType.checkedButtonId == R.id.btnTypeFound_form) ItemStatus.FOUND
        else ItemStatus.LOST
    }

    private fun onSaveClicked() {
        val title = etTitle.text.toString()
        val description = etDescription.text.toString()

        val error = validate(title, description)
        if (error != null) {
            Toast.makeText(this, getString(error), Toast.LENGTH_LONG).show()
            return
        }

        if (editingItem != null) {
            confirmUpdate(title, description)
        } else {
            saveItem(title, description)
        }
    }

    private fun confirmUpdate(title: String, description: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_update_title)
            .setMessage(R.string.dialog_update_message)
            .setPositiveButton(R.string.action_confirm) { _, _ -> saveItem(title, description) }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    private fun saveItem(title: String, description: String) {
        val user = Util.getCurrentUser(this)
        val location = coordinates
        if (user == null || location == null) {
            Toast.makeText(this, getString(R.string.error_name_required), Toast.LENGTH_LONG).show()
            return
        }

        val existing = editingItem
        if (existing == null) {
            val item = LostItem(
                title = title.trim(),
                description = description.trim(),
                category = selectedCategory,
                status = currentStatus(),
                zone = selectedZone,
                coordinates = location,
                photoUri = photoUri,
                eventDate = selectedDate,
                createdDate = LocalDate.now(),
                authorId = user.id,
                authorName = user.name
            )
            itemViewModel.saveItem(item) {
                Toast.makeText(this, getString(R.string.message_item_saved), Toast.LENGTH_LONG).show()
                cleanScreen()
            }
        } else {
            val updated = existing.copy(
                title = title.trim(),
                description = description.trim(),
                category = selectedCategory,
                status = currentStatus(),
                zone = selectedZone,
                coordinates = location,
                photoUri = photoUri,
                eventDate = selectedDate
            )
            itemViewModel.updateItem(updated) {
                Toast.makeText(this, getString(R.string.message_item_updated), Toast.LENGTH_LONG).show()
                cleanScreen()
            }
        }
    }

    // ---------- Delete ----------

    private fun confirmDelete() {
        val existing = editingItem ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_delete_title)
            .setMessage(R.string.dialog_delete_message)
            .setPositiveButton(R.string.action_delete) { _, _ ->
                itemViewModel.removeItem(existing.id) {
                    Toast.makeText(this, getString(R.string.message_item_deleted), Toast.LENGTH_LONG).show()
                    cleanScreen()
                }
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }

    // ---------- Screen state ----------

    private fun setEditMode(isEditMode: Boolean) {
        toolbar.title = getString(if (isEditMode) R.string.form_title_edit else R.string.form_title_new)
        btnSave.text = getString(if (isEditMode) R.string.action_save else R.string.action_publish)
        btnDelete.visibility = if (isEditMode) View.VISIBLE else View.GONE
    }

    private fun cleanScreen() {
        editingItem = null
        coordinates = null
        photoUri = null
        selectedCategory = ItemCategory.OTHER
        selectedZone = CampusZone.OTHER
        selectedDate = LocalDate.now()

        etSearch.setText("")
        etTitle.setText("")
        etDescription.setText("")
        etLocation.setText("")
        actCategory.setText(Util.categoryLabel(this, selectedCategory), false)
        actZone.setText(Util.zoneLabel(this, selectedZone), false)
        etDate.setText(Util.formatDate(selectedDate))
        toggleType.check(R.id.btnTypeLost_form)
        setEditMode(false)
    }
}