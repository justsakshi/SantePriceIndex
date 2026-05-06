package com.example.santepriceindex.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.santepriceindex.databinding.ItemSlateCardBinding
import com.example.santepriceindex.model.PriceCalculation

class SlateAdapter(private val items: List<PriceCalculation>) :
    RecyclerView.Adapter<SlateAdapter.SlateViewHolder>() {

    inner class SlateViewHolder(val binding: ItemSlateCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlateViewHolder {
        val binding = ItemSlateCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SlateViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SlateViewHolder, position: Int) {
        val calc = items[position]
        val item = calc.produceItem
        with(holder.binding) {
            tvSlateName.text   = item.name
            tvSlateKannada.text = item.nameKannada
            tvSlatePrice.text  = calc.formattedRRP()
            tvSlateUnit.text   = "/ ${item.unit}"
            tvSlateEmoji.text  = when (item.category) {
                "fruit" -> when (item.id) {
                    "banana" -> "🍌"; "lemon" -> "🍋"; else -> "🍎"
                }
                else -> when (item.id) {
                    "onion" -> "🧅"; "tomato" -> "🍅"; "potato" -> "🥔"
                    "carrot" -> "🥕"; "cabbage" -> "🥬"; "brinjal" -> "🍆"; else -> "🥦"
                }
            }
        }
    }

    override fun getItemCount() = items.size
}