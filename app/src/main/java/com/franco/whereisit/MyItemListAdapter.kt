package com.franco.whereisit

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.franco.whereisit.domain.model.LostItem
import com.franco.whereisit.util.Util

class MyItemListAdapter(
    private var items: List<LostItem>,
    private val onEdit: (LostItem) -> Unit,
    private val onDelete: (LostItem) -> Unit
) : RecyclerView.Adapter<MyItemViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyItemViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_my_item, parent, false)
        return MyItemViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: MyItemViewHolder, position: Int) {
        holder.bind(items[position], onEdit, onDelete)
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun updateItems(newItems: List<LostItem>) {
        this.items = newItems
        notifyDataSetChanged()
    }
}

class MyItemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    private val tvStatus: TextView = view.findViewById(R.id.tvStatus_myItem)
    private val tvTitle: TextView = view.findViewById(R.id.tvTitle_myItem)
    private val tvDate: TextView = view.findViewById(R.id.tvDate_myItem)
    private val btnEdit: Button = view.findViewById(R.id.btnEdit_myItem)
    private val btnDelete: Button = view.findViewById(R.id.btnDelete_myItem)

    fun bind(item: LostItem, onEdit: (LostItem) -> Unit, onDelete: (LostItem) -> Unit) {
        val context = itemView.context
        tvStatus.text = Util.statusLabel(context, item.status)
        tvTitle.text = item.title
        tvDate.text = Util.getDateLabel(context, item.eventDate)
        btnEdit.setOnClickListener { onEdit(item) }
        btnDelete.setOnClickListener { onDelete(item) }
        itemView.setOnClickListener { onEdit(item) }
    }
}