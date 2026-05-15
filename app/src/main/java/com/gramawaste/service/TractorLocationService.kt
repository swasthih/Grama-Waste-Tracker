package com.gramawaste.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.location.Location
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.google.firebase.database.*
import com.gramawaste.R
import com.gramawaste.data.model.TractorLocation
import com.gramawaste.ui.MainActivity
import com.gramawaste.utils.NotificationHelper

class TractorLocationService : Service() {

    private val db = FirebaseDatabase.getInstance(
        "https://gramawastetracker-53290-default-rtdb.asia-southeast1.firebasedatabase.app/"
    )

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var userLocation: Location? = null

    private var hasAlertedNearby = false

    private var locationCallback: LocationCallback? = null

    private val tractorListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            val tractor = snapshot.getValue(TractorLocation::class.java) ?: return
            if (!tractor.isActive) return

            checkProximity(tractor)
        }

        override fun onCancelled(error: DatabaseError) {}
    }

    override fun onCreate() {
        super.onCreate()

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        startForeground(NOTIFICATION_ID, buildForegroundNotification())

        startTrackingUserLocation()

        // ✅ Move listener here (IMPORTANT FIX)
        db.getReference("tractor/location").addValueEventListener(tractorListener)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    private fun startTrackingUserLocation() {

        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            5000L
        ).setMinUpdateIntervalMillis(3000L)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                userLocation = result.lastLocation
            }
        }

        try {
            fusedLocationClient.requestLocationUpdates(
                request,
                locationCallback!!,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    private fun checkProximity(tractor: TractorLocation) {

        val user = userLocation ?: return

        val results = FloatArray(1)

        Location.distanceBetween(
            user.latitude, user.longitude,
            tractor.latitude, tractor.longitude,
            results
        )

        val distanceMeters = results[0]

        // 🔔 Trigger alert when near (~200m)
        if (distanceMeters <= 200f && !hasAlertedNearby) {

            hasAlertedNearby = true

            val etaMinutes = ((distanceMeters / 3) / 60).toInt().coerceAtLeast(1)

            NotificationHelper.sendArrivalAlert(
                this,
                getString(R.string.tractor_nearby_title),
                getString(R.string.tractor_nearby_message, etaMinutes)
            )
        }

        // 🔁 Reset when far
        if (distanceMeters > 500f) {
            hasAlertedNearby = false
        }
    }

    private fun buildForegroundNotification(): Notification {

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, NotificationHelper.CHANNEL_TRACKING)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.tracking_tractor))
            .setSmallIcon(R.drawable.ic_tractor_small)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()

        // ✅ remove firebase listener
        db.getReference("tractor/location").removeEventListener(tractorListener)

        // ✅ remove location updates
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val NOTIFICATION_ID = 1001
    }
}