package com.gramawaste.ui.map

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*
import com.gramawaste.R
import com.gramawaste.data.model.TractorLocation
import com.gramawaste.databinding.FragmentMapBinding

class MapFragment : Fragment(), OnMapReadyCallback {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    private var googleMap: GoogleMap? = null
    private var tractorMarker: Marker? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mapFragment = childFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment

        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        val defaultLocation = LatLng(13.3409, 74.7421)

        map.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 15f))

        // Enable location
        try {
            if (ActivityCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                map.isMyLocationEnabled = true
            }
        } catch (_: Exception) {}

        map.uiSettings.isZoomControlsEnabled = true
        map.uiSettings.isMyLocationButtonEnabled = true

        // 🚛 Start demo movement
        startDemoMovement()
    }

    // 🚛 DEMO MOVEMENT (WORKING)
    private fun startDemoMovement() {

        val path = listOf(
            LatLng(13.3409, 74.7421),
            LatLng(13.3415, 74.7430),
            LatLng(13.3422, 74.7440),
            LatLng(13.3430, 74.7450)
        )

        var index = 0

        val handler = Handler(Looper.getMainLooper())

        handler.post(object : Runnable {
            override fun run() {

                val newPos = path[index]

                updateTractorMarker(
                    TractorLocation(
                        latitude = newPos.latitude,
                        longitude = newPos.longitude,
                        driverName = "Demo Driver"
                    )
                )

                index = (index + 1) % path.size

                handler.postDelayed(this, 3000)
            }
        })
    }

    private fun updateTractorMarker(location: TractorLocation) {
        val map = googleMap ?: return
        val latLng = LatLng(location.latitude, location.longitude)

        if (tractorMarker == null) {
            val icon = getBitmapDescriptor(R.drawable.ic_tractor)

            tractorMarker = map.addMarker(
                MarkerOptions()
                    .position(latLng)
                    .title("Kachara Gaadi")
                    .snippet(location.driverName)
                    .icon(icon)
                    .anchor(0.5f, 0.5f)
            )

            map.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))

        } else {
            tractorMarker?.position = latLng
            map.animateCamera(CameraUpdateFactory.newLatLng(latLng))
        }
    }

    private fun getBitmapDescriptor(vectorResId: Int): BitmapDescriptor {
        val drawable = ContextCompat.getDrawable(requireContext(), vectorResId)!!
        drawable.setBounds(0, 0, drawable.intrinsicWidth, drawable.intrinsicHeight)

        val bitmap = Bitmap.createBitmap(
            drawable.intrinsicWidth,
            drawable.intrinsicHeight,
            Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(bitmap)
        drawable.draw(canvas)

        return BitmapDescriptorFactory.fromBitmap(bitmap)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}