package com.gramawaste.ui.home

import android.app.Application
import android.location.Location
import android.os.Looper
import androidx.lifecycle.*
import com.google.android.gms.location.*
import com.gramawaste.R
import com.gramawaste.data.model.TractorLocation
import com.gramawaste.data.repository.FirebaseRepository
import com.gramawaste.utils.NotificationHelper
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = FirebaseRepository()

    private val fusedLocation =
        LocationServices.getFusedLocationProviderClient(application)

    private var locationCallback: LocationCallback? = null

    private var hasNotified = false // 🔔 prevent spam notifications

    // 🚛 Tractor
    private val _tractorLocation = MutableLiveData<TractorLocation?>()
    val tractorLocation: LiveData<TractorLocation?> = _tractorLocation

    // ⏱ ETA
    private val _estimatedEta = MutableLiveData<String>("--")
    val estimatedEta: LiveData<String> = _estimatedEta

    // 📍 Blackspots
    private val _pendingBlackspots = MutableLiveData<Int>(0)
    val pendingBlackspots: LiveData<Int> = _pendingBlackspots

    // 📅 Schedule
    private val _schedule = MutableLiveData<String>()
    val schedule: LiveData<String> = _schedule

    init {
        observeTractorLocation()
        observeBlackspots()
        observeSchedule()
    }

    // 🚛 Tractor location from Firebase
    private fun observeTractorLocation() {
        viewModelScope.launch {
            repo.tractorLocationFlow()
                .catch { _tractorLocation.postValue(null) }
                .collect { loc ->
                    _tractorLocation.postValue(loc)
                    loc?.let { startLocationUpdates(it) }
                }
        }
    }

    // 📍 Blackspot count
    private fun observeBlackspots() {
        viewModelScope.launch {
            repo.allBlackspotsFlow()
                .catch { }
                .collect { list ->
                    _pendingBlackspots.postValue(
                        list.count {
                            it.status ==
                                    com.gramawaste.data.model.BlackspotReport.STATUS_PENDING
                        }
                    )
                }
        }
    }

    // 📅 Schedule from Firebase
    private fun observeSchedule() {
        viewModelScope.launch {
            repo.scheduleFlow()
                .catch {
                    _schedule.postValue("Mon – Fri\n7:00 AM – 9:00 AM")
                }
                .collect { value ->
                    _schedule.postValue(value)
                }
        }
    }

    // 📍 Continuous user location updates
    private fun startLocationUpdates(tractor: TractorLocation) {

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            3000
        ).build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val userLoc = result.lastLocation ?: return
                calculateEta(userLoc, tractor)
            }
        }

        try {
            fusedLocation.requestLocationUpdates(
                locationRequest,
                locationCallback!!,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            _estimatedEta.postValue("--")
        }
    }

    // 🧠 ETA calculation + 🔔 Notification
    private fun calculateEta(userLoc: Location, tractor: TractorLocation) {

        val results = FloatArray(1)

        Location.distanceBetween(
            userLoc.latitude, userLoc.longitude,
            tractor.latitude, tractor.longitude,
            results
        )

        val distanceMeters = results[0]

        // 🚨 Ignore unrealistic distance
        if (distanceMeters > 20000) {
            _estimatedEta.postValue("--")
            return
        }

        val speedMps = if (tractor.speed > 0) tractor.speed else 3f

        val etaSeconds = (distanceMeters / speedMps).toInt()
        val etaMinutes = etaSeconds / 60

        val context = getApplication<Application>()

        val etaText = when {
            etaMinutes <= 1 ->
                context.getString(R.string.arriving_now)

            etaMinutes < 60 ->
                "$etaMinutes ${context.getString(R.string.minute)}"

            else ->
                "${etaMinutes / 60}h ${etaMinutes % 60}m"
        }

        _estimatedEta.postValue(etaText)

        // 🔔 Notify when tractor is near (≤200m)
        if (distanceMeters <= 200 && !hasNotified) {

            NotificationHelper.sendArrivalAlert(
                context,
                context.getString(R.string.tractor_nearby_title),
                context.getString(
                    R.string.tractor_nearby_message,
                    etaMinutes
                )
            )

            hasNotified = true
        }

        // 🔁 Reset notification when tractor moves away
        if (distanceMeters > 500) {
            hasNotified = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        locationCallback?.let {
            fusedLocation.removeLocationUpdates(it)
        }
    }
}