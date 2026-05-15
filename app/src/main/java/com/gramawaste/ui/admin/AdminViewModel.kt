package com.gramawaste.ui.admin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gramawaste.data.model.BlackspotReport
import com.gramawaste.data.model.TractorLocation
import com.gramawaste.data.repository.FirebaseRepository
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class AdminViewModel : ViewModel() {

    private val repo = FirebaseRepository()

    // 📍 All Blackspots
    private val _allBlackspots = MutableLiveData<List<BlackspotReport>>()
    val allBlackspots: LiveData<List<BlackspotReport>> = _allBlackspots

    // 🚛 Tractor Location
    private val _tractorLocation = MutableLiveData<TractorLocation?>()
    val tractorLocation: LiveData<TractorLocation?> = _tractorLocation

    // 🚨 Error state (optional but good for demo)
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    // Demo route (Udupi)
    private val demoRoute = listOf(
        Pair(13.3409, 74.7421),
        Pair(13.3415, 74.7430),
        Pair(13.3422, 74.7445),
        Pair(13.3430, 74.7460),
        Pair(13.3440, 74.7475)
    )
    private var routeIndex = 0

    init {
        observeBlackspots()
        observeTractor()
    }

    // 📍 Observe blackspots (sorted: pending first)
    private fun observeBlackspots() {
        viewModelScope.launch {
            repo.allBlackspotsFlow()
                .catch {
                    _error.postValue("Failed to load reports")
                }
                .collect { list ->

                    val sorted = list.sortedBy {
                        it.status != BlackspotReport.STATUS_PENDING
                    }

                    _allBlackspots.postValue(sorted)
                }
        }
    }

    // 🚛 Observe tractor
    private fun observeTractor() {
        viewModelScope.launch {
            repo.tractorLocationFlow()
                .catch {
                    _error.postValue("Failed to load tractor data")
                }
                .collect {
                    _tractorLocation.postValue(it)
                }
        }
    }

    // ✅ Resolve report
    fun resolveBlackspot(id: String) {
        viewModelScope.launch {
            try {
                repo.resolveBlackspot(id)
            } catch (e: Exception) {
                _error.postValue("Failed to resolve report")
            }
        }
    }

    // 🚛 Simulate movement (for demo)
    fun simulateTractorMovement() {
        viewModelScope.launch {
            val coord = demoRoute[routeIndex % demoRoute.size]
            routeIndex++

            val loc = TractorLocation(
                latitude = coord.first,
                longitude = coord.second,
                speed = 5f,
                driverName = "Ramu",
                wardNumber = 3,
                isActive = true
            )

            try {
                repo.updateTractorLocation(loc)
            } catch (e: Exception) {
                _error.postValue("Failed to update tractor")
            }
        }
    }
}