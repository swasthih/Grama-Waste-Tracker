package com.gramawaste.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.gramawaste.R
import com.gramawaste.databinding.ActivityMainBinding
import com.gramawaste.service.TractorLocationService
import com.gramawaste.utils.NotificationHelper

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // 🔐 Permission launcher
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->

        val locationGranted =
            perms[Manifest.permission.ACCESS_FINE_LOCATION] == true

        if (locationGranted) {

            Log.d("PERMISSION", "Location granted ✅")

            // ✅ Start background tracking ONLY after permission
            startTrackingService()

        } else {
            Toast.makeText(
                this,
                "Location permission required for tracking",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navController = findNavController(R.id.nav_host_fragment)

        val appBarConfig = AppBarConfiguration(
            setOf(
                R.id.homeFragment,
                R.id.mapFragment,
                R.id.blackspotFragment,
                R.id.guideFragment
            )
        )

        setupActionBarWithNavController(navController, appBarConfig)
        binding.bottomNavigation.setupWithNavController(navController)

        // 🔔 Notification channels
        NotificationHelper.createNotificationChannels(this)

        // 🔐 Check permissions
        checkAndRequestPermissions()
    }

    // 🔐 Check + request permissions
    private fun checkAndRequestPermissions() {

        val requiredPermissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.CAMERA
        )

        // Android 13+ notification permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requiredPermissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val notGranted = requiredPermissions.filter { permission ->
            ContextCompat.checkSelfPermission(
                this,
                permission
            ) != PackageManager.PERMISSION_GRANTED
        }

        if (notGranted.isNotEmpty()) {

            permissionLauncher.launch(notGranted.toTypedArray())

        } else {

            Log.d("PERMISSION", "All permissions already granted ✅")

            // ✅ Start service if already granted
            startTrackingService()
        }
    }

    // 🚀 Start Background Tracking Service
    private fun startTrackingService() {

        val intent = Intent(this, TractorLocationService::class.java)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }

        Log.d("SERVICE", "Background tracking started 🚀")
    }
}