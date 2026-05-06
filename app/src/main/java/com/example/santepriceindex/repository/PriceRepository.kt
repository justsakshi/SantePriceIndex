package com.example.santepriceindex.repository

import com.example.santepriceindex.model.ProduceItem
import com.example.santepriceindex.model.TrendPoint
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class PriceRepository {

    private val database = FirebaseDatabase.getInstance().getReference("sante_prices")

    // Fallback mock data used when Firebase is unavailable or for offline mode
    private val mockPrices = listOf(
        ProduceItem("onion",   "Onion",   "ಈರುಳ್ಳಿ",   22.0, "kg", "vegetable", "up"),
        ProduceItem("tomato",  "Tomato",  "ಟೊಮ್ಯಾಟೊ",   18.0, "kg", "vegetable", "down"),
        ProduceItem("potato",  "Potato",  "ಆಲೂಗಡ್ಡೆ",   25.0, "kg", "vegetable", "stable"),
        ProduceItem("carrot",  "Carrot",  "ಕ್ಯಾರೆಟ್",    35.0, "kg", "vegetable", "up"),
        ProduceItem("cabbage", "Cabbage", "ಕ್ಯಾಬೇಜ್",   20.0, "kg", "vegetable", "stable"),
        ProduceItem("brinjal", "Brinjal", "ಬದನೆಕಾಯಿ",  28.0, "kg", "vegetable", "down"),
        ProduceItem("banana",  "Banana",  "ಬಾಳೆಹಣ್ಣು",  40.0, "dozen", "fruit",   "stable"),
        ProduceItem("lemon",   "Lemon",   "ನಿಂಬೆಹಣ್ಣು",  60.0, "dozen", "fruit",   "up")
    )

    fun fetchPrices(
        onSuccess: (List<ProduceItem>) -> Unit,
        onFallback: (List<ProduceItem>) -> Unit
    ) {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    // Seed Firebase with mock data & return it
                    seedFirebase()
                    onFallback(mockPrices)
                    return
                }
                val items = mutableListOf<ProduceItem>()
                for (child in snapshot.children) {
                    val name       = child.child("name").value?.toString() ?: continue
                    val nameKn     = child.child("nameKannada").value?.toString() ?: ""
                    val price      = (child.child("mandiPrice").value as? Number)?.toDouble() ?: 0.0
                    val unit       = child.child("unit").value?.toString() ?: "kg"
                    val category   = child.child("category").value?.toString() ?: "vegetable"
                    val trend      = child.child("trend").value?.toString() ?: "stable"
                    items.add(ProduceItem(child.key ?: "", name, nameKn, price, unit, category, trend))
                }
                onSuccess(if (items.isEmpty()) mockPrices else items)
            }

            override fun onCancelled(error: DatabaseError) {
                onFallback(mockPrices)
            }
        })
    }

    private fun seedFirebase() {
        mockPrices.forEach { item ->
            database.child(item.id).setValue(
                mapOf(
                    "name"        to item.name,
                    "nameKannada" to item.nameKannada,
                    "mandiPrice"  to item.mandiPrice,
                    "unit"        to item.unit,
                    "category"    to item.category,
                    "trend"       to item.trend
                )
            )
        }
    }

    fun getMockPrices(): List<ProduceItem> = mockPrices

    // Simulated 7-day trend data for a given produce item
    fun getTrendData(itemId: String): List<TrendPoint> {
        val base = mockPrices.find { it.id == itemId }?.mandiPrice ?: 20.0
        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val fluctuations = listOf(-2.0, 1.5, 3.0, -1.0, 2.5, 4.0, 0.0)
        return days.mapIndexed { i, day ->
            TrendPoint(day, (base + fluctuations[i]).coerceAtLeast(1.0))
        }
    }
}