package com.example.santepriceindex.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import com.example.santepriceindex.databinding.FragmentProfitCalcBinding
import com.example.santepriceindex.model.PriceCalculation
import com.example.santepriceindex.model.ProduceItem
import com.example.santepriceindex.repository.PriceRepository

class ProfitCalcFragment : Fragment() {

    private var _binding: FragmentProfitCalcBinding? = null
    private val binding get() = _binding!!
    private val repository = PriceRepository()
    private var produceItems = listOf<ProduceItem>()
    private var selectedItem: ProduceItem? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfitCalcBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        produceItems = repository.getMockPrices()
        val names = produceItems.map { "${it.name} (₹${it.mandiPrice}/${it.unit})" }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerProduce.adapter = adapter

        binding.spinnerProduce.setOnItemSelectedListener(
            object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>,
                    v: View?, position: Int, id: Long
                ) {
                    selectedItem = produceItems[position]
                    binding.tvMandiPrice.text =
                        "Mandi Price: ₹${selectedItem!!.mandiPrice} / ${selectedItem!!.unit}"
                }
                override fun onNothingSelected(parent: android.widget.AdapterView<*>) {}
            }
        )

        binding.btnCalculate.setOnClickListener { calculate() }

        binding.sliderProfit.addOnChangeListener { _, value, _ ->
            binding.tvProfitLabel.text = "Profit Margin: ${value.toInt()}%"
        }
    }

    private fun calculate() {
        val item = selectedItem ?: return

        val transport = binding.etTransport.text.toString().toDoubleOrNull()
        if (transport == null) {
            binding.etTransport.error = "Enter valid transport cost"
            return
        }

        val quantity = binding.etQuantity.text.toString().toDoubleOrNull() ?: 1.0
        val margin   = binding.sliderProfit.value.toDouble()

        // Waste defaults to 5% if left blank — vendor is always warned about spoilage
        val waste = binding.etWaste.text.toString().toDoubleOrNull() ?: 5.0

        val calc = PriceCalculation(
            produceItem          = item,
            transportCost        = transport,
            profitMarginPercent  = margin,
            quantityKg           = quantity,
            wastePercent         = waste
        )

        binding.cardResult.visibility  = View.VISIBLE
        binding.tvRRP.text             = calc.formattedRRP()
        binding.tvBreakEven.text       = "Break-even: ${calc.formattedBreakEven()} / ${item.unit}"
        binding.tvProfitEarned.text    = "Profit per ${item.unit}: ${calc.formattedProfit()}"
        binding.tvWasteLoss.text       =
            "Waste loss (${waste.toInt()}% of ${quantity.toInt()} ${item.unit}): " +
                    "${calc.formattedWasteLoss()} lost"
        binding.tvMathBreakdown.text   =
            "Mandi ₹${item.mandiPrice} × ${quantity.toInt()} ${item.unit}" +
                    " + Transport ₹${"%.0f".format(transport)}" +
                    " + Waste ${waste.toInt()}%" +
                    " + Margin ${margin.toInt()}% = ${calc.formattedRRP()} / ${item.unit}"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}