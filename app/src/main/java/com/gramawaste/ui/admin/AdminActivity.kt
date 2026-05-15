package com.gramawaste.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.gramawaste.R
import com.gramawaste.data.model.BlackspotReport
import com.gramawaste.databinding.ActivityAdminBinding

class AdminActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityAdminBinding
    private val viewModel: AdminViewModel by viewModels()

    private var googleMap: GoogleMap? = null
    private val markerReportMap = mutableMapOf<Marker, BlackspotReport>()
    private var tractorMarker: Marker? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔐 ADMIN PROTECTION
        val ADMIN_PASSWORD = "admin123"
        val enteredPassword = intent.getStringExtra("admin_password")

        if (enteredPassword != ADMIN_PASSWORD) {
            Toast.makeText(this, "Unauthorized access", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.admin_map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        binding.btnUpdateLocation.setOnClickListener {
            viewModel.simulateTractorMovement()
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        map.uiSettings.isZoomControlsEnabled = true

        observeBlackspots()
        observeTractor()

        map.setOnMarkerClickListener { marker ->
            val report = markerReportMap[marker]
            report?.let { showBlackspotDetail(it) }
            true
        }
    }

    // 📍 BLACKSPOTS
    private fun observeBlackspots() {
        viewModel.allBlackspots.observe(this) { reports ->

            googleMap?.clear()
            markerReportMap.clear()

            reports.forEach { report ->

                val color =
                    if (report.status == BlackspotReport.STATUS_RESOLVED)
                        BitmapDescriptorFactory.HUE_GREEN
                    else
                        BitmapDescriptorFactory.HUE_RED

                val marker = googleMap?.addMarker(
                    MarkerOptions()
                        .position(LatLng(report.latitude, report.longitude))
                        .title(report.description.take(30))
                        .snippet("Reporter: ${report.reporterName}")
                        .icon(BitmapDescriptorFactory.defaultMarker(color))
                )

                marker?.let { markerReportMap[it] = report }
            }

            // Re-add tractor after clearing map
            observeTractor()

            if (reports.isNotEmpty()) {
                val first = reports.first()
                googleMap?.moveCamera(
                    CameraUpdateFactory.newLatLngZoom(
                        LatLng(first.latitude, first.longitude),
                        13f
                    )
                )
            }

            binding.tvReportCount.text =
                "Total: ${reports.size} | Pending: ${
                    reports.count { it.status == BlackspotReport.STATUS_PENDING }
                }"
        }
    }

    // 🚛 TRACTOR TRACKING
    private fun observeTractor() {
        viewModel.tractorLocation.observe(this) { loc ->

            loc ?: return@observe

            val position = LatLng(loc.latitude, loc.longitude)

            if (tractorMarker == null) {
                tractorMarker = googleMap?.addMarker(
                    MarkerOptions()
                        .position(position)
                        .title("Tractor")
                        .icon(
                            BitmapDescriptorFactory.defaultMarker(
                                BitmapDescriptorFactory.HUE_AZURE
                            )
                        )
                )
            } else {
                tractorMarker?.position = position
            }
        }
    }

    // 📋 DETAIL PANEL + IMAGE
    private fun showBlackspotDetail(report: BlackspotReport) {

        binding.layoutReportDetail.visibility = View.VISIBLE

        binding.tvDetailDescription.text = report.description
        binding.tvDetailReporter.text =
            "By: ${report.reporterName} | ${report.reporterPhone}"

        binding.tvDetailStatus.text =
            "Status: ${report.status.uppercase()}"

        // 🔥 IMAGE LOADING
        if (!report.imageUrl.isNullOrEmpty()) {

            binding.imgReport.visibility = View.VISIBLE

            Glide.with(this)
                .load(report.imageUrl)
                .placeholder(R.drawable.ic_home)
                .error(R.drawable.ic_home)
                .into(binding.imgReport)

        } else {
            binding.imgReport.visibility = View.GONE
        }

        // ✅ RESOLVE BUTTON
        binding.btnResolve.isEnabled =
            report.status == BlackspotReport.STATUS_PENDING

        binding.btnResolve.setOnClickListener {
            viewModel.resolveBlackspot(report.id)
            binding.layoutReportDetail.visibility = View.GONE
            Toast.makeText(this, "Marked as Resolved", Toast.LENGTH_SHORT).show()
        }

        binding.btnCloseDetail.setOnClickListener {
            binding.layoutReportDetail.visibility = View.GONE
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}