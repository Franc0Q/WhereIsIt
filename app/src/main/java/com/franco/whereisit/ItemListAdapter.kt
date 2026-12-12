package com.franco.whereisit

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.franco.whereisit.domain.model.LostItem
import com.franco.whereisit.util.Util

class ItemListAdapter(
    private var items: List<LostItem>,
    private val itemClickListener: OnItemClickListener
) : RecyclerView.Adapter<ItemViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lost_item, parent, false)
        return ItemViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        holder.bind(items[position], itemClickListener)
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun updateItems(newItems: List<LostItem>) {
        this.items = newItems
        notifyDataSetChanged()
    }
}

class ItemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    private val tvStatus: TextView = view.findViewById(R.id.tvStatus_item)
    private val tvTitle: TextView = view.findViewById(R.id.tvTitle_item)
    private val tvSubtitle: TextView = view.findViewById(R.id.tvSubtitle_item)
    private val tvCategory: TextView = view.findViewById(R.id.tvCategory_item)

    fun bind(item: LostItem, itemClickListener: OnItemClickListener) {
        val context = itemView.context
        tvStatus.text = Util.statusLabel(context, item.status)
        tvTitle.text = item.title
        tvSubtitle.text = context.getString(
            R.string.item_info_format,
            Util.zoneLabel(context, item.zone),
            Util.getDateLabel(context, item.eventDate)
        )
        tvCategory.text = context.getString(
            R.string.item_category_format,
            Util.categoryLabel(context, item.category)
        )
        itemView.setOnClickListener {
            itemClickListener.onItemClick(item)
        }
    }
}