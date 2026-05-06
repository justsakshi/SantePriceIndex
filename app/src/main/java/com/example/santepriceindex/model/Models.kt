package com.example.santepriceindex.model

data class ProduceItem(
    val id: String = "",
    val name: String = "",
    val nameKannada: String = "",
    val mandiPrice: Double = 0.0,
    val unit: String = "kg",
    val category: String = "vegetable",
    val trend: String = "stable" // "up", "down", "stable"
)

data class PriceCalculation(
    val produceItem: ProduceItem,
    val transportCost: Double,
    val profitMarginPercent: Double = 20.0,
    val quantityKg: Double = 1.0,
    val wastePercent: Double = 5.0   // NEW: % of stock expected to spoil / be unsellable
) {
    val mandiPrice: Double get() = produceItem.mandiPrice

    // Effective quantity after waste is removed
    val effectiveQuantity: Double get() = quantityKg * (1.0 - wastePercent / 100.0)

    // Total cost of the trip split across only the sellable units
    val costPerUnit: Double
        get() = if (effectiveQuantity > 0)
            (mandiPrice * quantityKg + transportCost) / effectiveQuantity
        else 0.0

    val profitAmount: Double get() = costPerUnit * (profitMarginPercent / 100.0)
    val recommendedRetailPrice: Double get() = costPerUnit + profitAmount
    val breakEvenPrice: Double get() = costPerUnit

    // Quantity lost to waste in real units
    val wasteUnits: Double get() = quantityKg * (wastePercent / 100.0)

    // Cost of the wasted stock in rupees (useful for showing the vendor real loss)
    val wasteCostRupees: Double get() = wasteUnits * mandiPrice

    fun formattedRRP(): String = "₹%.2f".format(recommendedRetailPrice)
    fun formattedBreakEven(): String = "₹%.2f".format(breakEvenPrice)
    fun formattedProfit(): String = "₹%.2f".format(profitAmount)
    fun formattedWasteLoss(): String = "₹%.2f".format(wasteCostRupees)
}

data class TrendPoint(
    val day: String,
    val price: Double
)