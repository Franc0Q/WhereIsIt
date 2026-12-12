package com.franco.whereisit

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.franco.whereisit.domain.model.LostItem
import com.franco.whereisit.util.EXTRA_ITEM_ID
import com.franco.whereisit.util.Util
import com.franco.whereisit.viewmodel.ItemViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class MyItemsActivity : AppCompatActivity() {

    private val itemViewModel: ItemViewModel by viewModels {
        ItemViewModel.Factory(application)
    }

    private lateinit var itemAdapter: MyItemListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_my_items)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav_myItems)
        Util.setupBottomNav(this, bottomNav, R.id.nav_my_posts)

        val recycler = findViewById<RecyclerView>(R.id.rvMyItems_myItems)
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty_myItems)
        itemAdapter = MyItemListAdapter(
            emptyList(),
            { item -> openEdit(item) },
            { item -> confirmDelete(item) }
        )
        recycler.layoutManager = LinearLayoutManager(applicationContext)
        recycler.adapter = itemAdapter

        val userId = Util.getCurrentUser(this)?.id

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                itemViewModel.items.collect { items ->
                    val myItems = items.filter { it.authorId == userId }
                    itemAdapter.updateItems(myItems)
                    tvEmpty.visibility = if (myItems.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun openEdit(item: LostItem) {
        Util.openActivity(this, ItemFormActivity::class.java, EXTRA_ITEM_ID, item.id)
    }

    private fun confirmDelete(item: LostItem) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_delete_title)
            .setMessage(R.string.dialog_delete_message)
            .setPositiveButton(R.string.action_delete) { _, _ ->
                itemViewModel.removeItem(item.id) {
                    Toast.makeText(this, getString(R.string.message_item_deleted),
                        Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }
}