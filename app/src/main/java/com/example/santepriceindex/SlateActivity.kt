package com.example.santepriceindex

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.santepriceindex.adapter.SlateAdapter
import com.example.santepriceindex.databinding.ActivitySlateBinding
import com.example.santepriceindex.model.ProduceItem
import com.example.santepriceindex.model.PriceCalculation
import com.example.santepriceindex.repository.PriceRepository

class SlateActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySlateBinding
    private val repository = PriceRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySlateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Keep screen on for the vendor
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // Full screen immersive
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        or View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                )

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        val items = repository.getMockPrices()

        // Build slate items: use a default transport of 3.0 and margin of 20%
        val slateItems = items.map { item ->
            PriceCalculation(item, transportCost = 3.0, profitMarginPercent = 20.0)
        }

        val adapter = SlateAdapter(slateItems)
        binding.slateRecycler.layoutManager = GridLayoutManager(this, 2)
        binding.slateRecycler.adapter = adapter

        binding.tvSlateTitle.text = "🛒 Today's Prices"
        binding.tvSlateSubtitle.text = "Village Market · Fair Prices"

        binding.btnCloseSlate.setOnClickListener { finish() }

        Toast.makeText(this, "Tap anywhere to show/hide controls", Toast.LENGTH_SHORT).show()

        binding.slateRoot.setOnClickListener {
            val vis = binding.btnCloseSlate.visibility
            binding.btnCloseSlate.visibility = if (vis == View.VISIBLE) View.GONE else View.VISIBLE
            binding.tvSlateTitle.visibility  = if (vis == View.VISIBLE) View.GONE else View.VISIBLE
            binding.tvSlateSubtitle.visibility = if (vis == View.VISIBLE) View.GONE else View.VISIBLE
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            or View.SYSTEM_UI_FLAG_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    )
        }
    }
}