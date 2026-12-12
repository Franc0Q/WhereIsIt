package com.franco.whereisit

import com.franco.whereisit.domain.model.LostItem

interface OnItemClickListener {
    fun onItemClick(item: LostItem)
}