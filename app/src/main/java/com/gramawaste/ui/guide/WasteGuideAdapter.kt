package com.gramawaste.ui.guide

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.gramawaste.data.model.WasteItem
import com.gramawaste.databinding.ItemWasteGuideBinding

class WasteGuideAdapter(private var items: List<WasteItem>) :
    RecyclerView.Adapter<WasteGuideAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemWasteGuideBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemWasteGuideBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            tvNameEn.text = item.nameEn
            tvNameKn.text = item.nameKn
            tvCategory.text = item.category.labelKn
            ivWasteIcon.setImageResource(item.iconRes)

            // Color code by category
            val color = android.graphics.Color.parseColor(item.category.colorHex)
            cardCategory.setCardBackgroundColor(color)
        }
    }

    override fun getItemCount() = items.size

    fun updateItems(newItems: List<WasteItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
