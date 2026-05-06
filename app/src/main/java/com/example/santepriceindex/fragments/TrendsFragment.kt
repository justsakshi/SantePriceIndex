package com.example.santepriceindex.fragments

import android.graphics.*
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.santepriceindex.R
import com.example.santepriceindex.databinding.FragmentTrendsBinding
import com.example.santepriceindex.model.TrendPoint
import com.example.santepriceindex.repository.PriceRepository

class TrendsFragment : Fragment() {

    private var _binding: FragmentTrendsBinding? = null
    private val binding get() = _binding!!
    private val repository = PriceRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTrendsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val items = repository.getMockPrices()

        // Custom adapter so spinner text is white on dark background
        val names = items.map { "${it.name}  (₹${it.mandiPrice}/${it.unit})" }
        val adapter = object : ArrayAdapter<String>(
            requireContext(),
            android.R.layout.simple_spinner_item,
            names
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent)
                (v as? TextView)?.setTextColor(Color.parseColor("#F0F0F0"))
                return v
            }
            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getDropDownView(position, convertView, parent)
                (v as? TextView)?.apply {
                    setTextColor(Color.parseColor("#F0F0F0"))
                    setBackgroundColor(Color.parseColor("#1E1E30"))
                    setPadding(32, 24, 32, 24)
                }
                return v
            }
        }
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerTrendItem.adapter = adapter

        binding.spinnerTrendItem.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>, v: View?, position: Int, id: Long
                ) {
                    val selected = items[position]
                    val trendData = repository.getTrendData(selected.id)
                    drawChart(trendData, selected.name)
                    updateTrendSummary(selected.name, selected.trend, trendData)
                }
                override fun onNothingSelected(parent: AdapterView<*>) {}
            }
    }

    private fun drawChart(data: List<TrendPoint>, itemName: String) {
        val width  = 800
        val height = 400
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.drawColor(Color.parseColor("#1A1A2E"))

        val pL = 80f; val pR = 40f; val pT = 50f; val pB = 60f
        val cW = width - pL - pR
        val cH = height - pT - pB

        val prices = data.map { it.price }
        val minP = prices.min() * 0.9
        val maxP = prices.max() * 1.1
        val range = maxP - minP

        val gridPaint = Paint().apply { color = Color.parseColor("#2A2A4A"); strokeWidth = 1f }
        for (i in 0..4) {
            val y = pT + cH - (i / 4f) * cH
            canvas.drawLine(pL, y, pL + cW, y, gridPaint)
        }

        val linePaint = Paint().apply {
            color = Color.parseColor("#F0A500"); strokeWidth = 4f
            style = Paint.Style.STROKE; isAntiAlias = true
        }
        val fillPaint = Paint().apply {
            isAntiAlias = true
            shader = LinearGradient(
                0f, pT, 0f, pT + cH,
                Color.parseColor("#80F0A500"), Color.TRANSPARENT, Shader.TileMode.CLAMP
            )
        }

        val path = Path(); val fillPath = Path()
        data.forEachIndexed { i, point ->
            val x = pL + (i.toFloat() / (data.size - 1)) * cW
            val y = pT + cH - ((point.price - minP) / range * cH).toFloat()
            if (i == 0) { path.moveTo(x, y); fillPath.moveTo(x, pT + cH) }
            path.lineTo(x, y); fillPath.lineTo(x, y)
        }
        fillPath.lineTo(pL + cW, pT + cH); fillPath.close()
        canvas.drawPath(fillPath, fillPaint)
        canvas.drawPath(path, linePaint)

        val dotPaint    = Paint().apply { color = Color.parseColor("#F0A500"); isAntiAlias = true }
        val dayPaint    = Paint().apply { color = Color.WHITE; textSize = 28f; isAntiAlias = true; textAlign = Paint.Align.CENTER }
        val pricePaint  = Paint().apply { color = Color.parseColor("#F0A500"); textSize = 24f; isAntiAlias = true; textAlign = Paint.Align.CENTER }

        data.forEachIndexed { i, point ->
            val x = pL + (i.toFloat() / (data.size - 1)) * cW
            val y = pT + cH - ((point.price - minP) / range * cH).toFloat()
            canvas.drawCircle(x, y, 8f, dotPaint)
            canvas.drawText(point.day, x, pT + cH + 40f, dayPaint)
            canvas.drawText("₹${point.price.toInt()}", x, y - 16f, pricePaint)
        }

        binding.chartImageView.setImageBitmap(bitmap)
    }

    private fun updateTrendSummary(name: String, trend: String, data: List<TrendPoint>) {
        val arrow = when (trend) { "up" -> "📈"; "down" -> "📉"; else -> "➡️" }
        val msg   = when (trend) {
            "up"   -> "Prices rising — sell quickly or hold stock!"
            "down" -> "Prices falling — buy more now while Mandi is cheap."
            else   -> "Prices stable — good time to plan your weekly stock."
        }
        binding.tvTrendArrow.text   = "$arrow $name"
        binding.tvTrendMessage.text = msg

        val first  = data.first().price
        val last   = data.last().price
        val change = (last - first) / first * 100
        binding.tvTrendChange.text = "7-day change: ${"%.1f".format(change)}%"
        binding.tvTrendChange.setTextColor(
            Color.parseColor(if (change >= 0) "#4CAF50" else "#F44336")
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}