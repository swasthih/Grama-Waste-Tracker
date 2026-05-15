package com.gramawaste.ui.map

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gramawaste.data.model.TractorLocation
import com.gramawaste.data.repository.FirebaseRepository
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class MapViewModel : ViewModel() {

    private val repo = FirebaseRepository()

    private val _tractorLocation = MutableLiveData<TractorLocation>()
    val tractorLocation: LiveData<TractorLocation> = _tractorLocation

    init {
        fetchTractorLocation()
    }

    private fun fetchTractorLocation() {
        viewModelScope.launch {
            repo.tractorLocationFlow()
                .catch { error ->
                    error.printStackTrace()

                    // ✅ fallback default location (Udupi)
                    _tractorLocation.postValue(
                        TractorLocation(
                            latitude = 13.3409,
                            longitude = 74.7421,
                            driverName = "Demo Driver"
                        )
                    )
                }
                .collect { location ->
                    location?.let {
                        _tractorLocation.postValue(it)
                    }
                }
        }
    }
}