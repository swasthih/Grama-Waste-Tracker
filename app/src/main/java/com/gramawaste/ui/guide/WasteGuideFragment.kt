package com.gramawaste.ui.guide

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.gramawaste.R
import com.gramawaste.data.model.WasteCategory
import com.gramawaste.data.model.WasteItem
import com.gramawaste.databinding.FragmentGuideBinding

class WasteGuideFragment : Fragment() {

    private var _binding: FragmentGuideBinding? = null
    private val binding get() = _binding!!

    private val wasteItems = listOf(
        // Dry waste
        WasteItem("Plastic Bottle", "ಪ್ಲಾಸ್ಟಿಕ್ ಬಾಟಲ್", WasteCategory.DRY, R.drawable.ic_plastic),
        WasteItem("Newspaper", "ಪತ್ರಿಕೆ", WasteCategory.DRY, R.drawable.ic_paper),
        WasteItem("Glass Bottle", "ಗಾಜಿನ ಬಾಟಲ್", WasteCategory.DRY, R.drawable.ic_glass),
        WasteItem("Metal Can", "ಲೋಹದ ಡಬ್ಬ", WasteCategory.DRY, R.drawable.ic_metal),
        WasteItem("Cardboard", "ಕಾರ್ಡ್ ಬೋರ್ಡ್", WasteCategory.DRY, R.drawable.ic_cardboard),
        WasteItem("Cloth", "ಬಟ್ಟೆ", WasteCategory.DRY, R.drawable.ic_cloth),
        // Wet waste
        WasteItem("Vegetable Peel", "ತರಕಾರಿ ಸಿಪ್ಪೆ", WasteCategory.WET, R.drawable.ic_vegetable),
        WasteItem("Food Scraps", "ಆಹಾರ ತ್ಯಾಜ್ಯ", WasteCategory.WET, R.drawable.ic_food),
        WasteItem("Fruit Waste", "ಹಣ್ಣಿನ ತ್ಯಾಜ್ಯ", WasteCategory.WET, R.drawable.ic_fruit),
        WasteItem("Leaves", "ಎಲೆಗಳು", WasteCategory.WET, R.drawable.ic_leaves),
        WasteItem("Flower Waste", "ಹೂವಿನ ತ್ಯಾಜ್ಯ", WasteCategory.WET, R.drawable.ic_flower),
        // Hazardous
        WasteItem("Battery", "ಬ್ಯಾಟರಿ", WasteCategory.HAZARDOUS, R.drawable.ic_battery),
        WasteItem("Medicine", "ಔಷಧ", WasteCategory.HAZARDOUS, R.drawable.ic_medicine),
        WasteItem("Paint Can", "ಬಣ್ಣದ ಡಬ್ಬ", WasteCategory.HAZARDOUS, R.drawable.ic_paint)
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGuideBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = WasteGuideAdapter(wasteItems)
        binding.rvWasteItems.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvWasteItems.adapter = adapter

        // Tab filter
        binding.tabLayout.addOnTabSelectedListener(object :
            com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab) {
                val filtered = when (tab.position) {
                    0 -> wasteItems
                    1 -> wasteItems.filter { it.category == WasteCategory.DRY }
                    2 -> wasteItems.filter { it.category == WasteCategory.WET }
                    3 -> wasteItems.filter { it.category == WasteCategory.HAZARDOUS }
                    else -> wasteItems
                }
                adapter.updateItems(filtered)
            }
            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab) {}
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab) {}
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
