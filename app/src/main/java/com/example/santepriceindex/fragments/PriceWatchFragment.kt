package com.example.santepriceindex.fragments

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.santepriceindex.SlateActivity
import com.example.santepriceindex.adapter.PriceAdapter
import com.example.santepriceindex.databinding.DialogAddItemBinding
import com.example.santepriceindex.databinding.FragmentPriceWatchBinding
import com.example.santepriceindex.model.ProduceItem
import com.example.santepriceindex.repository.PriceRepository
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.*

class PriceWatchFragment : Fragment() {

    private var _binding: FragmentPriceWatchBinding? = null
    private val binding get() = _binding!!
    private val repository = PriceRepository()
    private lateinit var adapter: PriceAdapter
    private var dataLoaded = false
    private val timeoutHandler = Handler(Looper.getMainLooper())

    // Mutable list so custom items can be appended
    private val currentItems = mutableListOf<ProduceItem>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPriceWatchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sdf = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())
        binding.tvDate.text = sdf.format(Date())

        adapter = PriceAdapter(emptyList())
        binding.recyclerPrices.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerPrices.adapter = adapter

        binding.progressBar.visibility = View.VISIBLE

        binding.btnPriceBoard.setOnClickListener {
            startActivity(Intent(requireContext(), SlateActivity::class.java))
        }

        binding.btnAddItem.setOnClickListener {
            showAddItemDialog()
        }

        timeoutHandler.postDelayed({
            if (!dataLoaded && isAdded) loadMockData()
        }, 3000)

        try {
            val ref = FirebaseDatabase.getInstance().getReference("sante_prices")
            ref.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (dataLoaded || !isAdded) return
                    if (!snapshot.exists()) { loadMockData(); return }
                    val items = mutableListOf<ProduceItem>()
                    for (child in snapshot.children) {
                        val name     = child.child("name").value?.toString() ?: continue
                        val nameKn   = child.child("nameKannada").value?.toString() ?: ""
                        val price    = (child.child("mandiPrice").value as? Number)?.toDouble() ?: 0.0
                        val unit     = child.child("unit").value?.toString() ?: "kg"
                        val category = child.child("category").value?.toString() ?: "vegetable"
                        val trend    = child.child("trend").value?.toString() ?: "stable"
                        items.add(ProduceItem(child.key ?: "", name, nameKn, price, unit, category, trend))
                    }
                    showData(if (items.isEmpty()) repository.getMockPrices() else items, live = true)
                }
                override fun onCancelled(error: DatabaseError) {
                    if (!dataLoaded && isAdded) loadMockData()
                }
            })
        } catch (e: Exception) {
            loadMockData()
        }
    }

    private fun showAddItemDialog() {
        val dialog = Dialog(requireContext())
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        val dialogBinding = DialogAddItemBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.92).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }

        dialogBinding.btnAddItem.setOnClickListener {
            val name  = dialogBinding.etItemName.text.toString().trim()
            val kannada = dialogBinding.etItemKannada.text.toString().trim()
            val priceStr = dialogBinding.etItemPrice.text.toString().trim()

            if (name.isEmpty()) {
                dialogBinding.etItemName.error = "Enter a name"
                return@setOnClickListener
            }
            if (priceStr.isEmpty()) {
                dialogBinding.etItemPrice.error = "Enter a price"
                return@setOnClickListener
            }

            val price = priceStr.toDoubleOrNull()
            if (price == null || price <= 0) {
                dialogBinding.etItemPrice.error = "Enter a valid price"
                return@setOnClickListener
            }

            val unit = if (dialogBinding.rgUnit.checkedRadioButtonId == dialogBinding.rbDozen.id)
                "dozen" else "kg"
            val category = if (dialogBinding.rgCategory.checkedRadioButtonId == dialogBinding.rbFruit.id)
                "fruit" else "vegetable"

            val newItem = ProduceItem(
                id       = name.lowercase().replace(" ", "_"),
                name     = name,
                nameKannada = kannada,
                mandiPrice  = price,
                unit     = unit,
                category = category,
                trend    = "stable"
            )

            currentItems.add(newItem)
            adapter.updateItems(currentItems.toList())

            // Optionally push to Firebase too
            try {
                FirebaseDatabase.getInstance()
                    .getReference("sante_prices")
                    .child(newItem.id)
                    .setValue(mapOf(
                        "name"        to newItem.name,
                        "nameKannada" to newItem.nameKannada,
                        "mandiPrice"  to newItem.mandiPrice,
                        "unit"        to newItem.unit,
                        "category"    to newItem.category,
                        "trend"       to newItem.trend
                    ))
            } catch (e: Exception) { /* offline, skip */ }

            Toast.makeText(requireContext(), "✅ ${name} added!", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun loadMockData() = showData(repository.getMockPrices(), live = false)

    private fun showData(items: List<ProduceItem>, live: Boolean) {
        dataLoaded = true
        timeoutHandler.removeCallbacksAndMessages(null)
        activity?.runOnUiThread {
            if (!isAdded) return@runOnUiThread
            currentItems.clear()
            currentItems.addAll(items)
            binding.progressBar.visibility = View.GONE
            binding.tvDataSource.text =
                if (live) "🟢 Live from Firebase" else "🟡 Offline – showing mock data"
            adapter.updateItems(currentItems.toList())
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        timeoutHandler.removeCallbacksAndMessages(null)
        _binding = null
    }
}