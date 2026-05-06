package com.example.santepriceindex.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.santepriceindex.databinding.ItemPriceCardBinding
import com.example.santepriceindex.model.ProduceItem

class PriceAdapter(private var items: List<ProduceItem>) :
    RecyclerView.Adapter<PriceAdapter.PriceViewHolder>() {

    inner class PriceViewHolder(val binding: ItemPriceCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PriceViewHolder {
        val binding = ItemPriceCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PriceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PriceViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            tvProduce.text   = item.name
            tvKannada.text   = item.nameKannada
            tvPrice.text     = "₹${item.mandiPrice}"
            tvUnit.text      = "per ${item.unit}"
            tvCategory.text  = item.category.replaceFirstChar { it.uppercase() }

            // Correct emoji per item id
            tvEmoji.text = when (item.id) {
                "onion"   -> "🧅"
                "tomato"  -> "🍅"
                "potato"  -> "🥔"
                "carrot"  -> "🥕"
                "cabbage" -> "🥬"
                "brinjal" -> "🍆"
                "banana"  -> "🍌"
                "lemon"   -> "🍋"
                else      -> if (item.category == "fruit") "🍎" else "🥦"
            }

            // Trend arrow + colour
            val (arrow, color) = when (item.trend) {
                "up"   -> Pair("▲", "#4CAF50")
                "down" -> Pair("▼", "#F44336")
                else   -> Pair("—", "#FFC107")
            }
            tvTrend.text = arrow
            tvTrend.setTextColor(Color.parseColor(color))
        }
    }

    override fun getItemCount() = items.size

    fun updateItems(newItems: List<ProduceItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}