package com.example.santepriceindex

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.santepriceindex.databinding.ActivityMainBinding
import com.example.santepriceindex.fragments.PriceWatchFragment
import com.example.santepriceindex.fragments.ProfitCalcFragment
import com.example.santepriceindex.fragments.TrendsFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = Color.parseColor("#1E1E30")
        window.navigationBarColor = Color.parseColor("#1E1E30")

        // Push toolbar down by status bar height
        ViewCompat.setOnApplyWindowInsetsListener(binding.toolbar) { view, insets ->
            val statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            view.setPadding(
                view.paddingLeft, statusBarHeight,
                view.paddingRight, view.paddingBottom
            )
            insets
        }

        // Push bottom nav up by gesture/nav bar height so icons aren't cut off
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNav) { view, insets ->
            val navBarHeight = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            view.setPadding(
                view.paddingLeft, view.paddingTop,
                view.paddingRight, navBarHeight
            )
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Sante Price Index"

        setupBottomNavigation()

        if (savedInstanceState == null) {
            loadFragment(PriceWatchFragment())
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_price_watch -> loadFragment(PriceWatchFragment())
                R.id.nav_profit_calc -> loadFragment(ProfitCalcFragment())
                R.id.nav_trends      -> loadFragment(TrendsFragment())
            }
            true
        }
    }

    fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}