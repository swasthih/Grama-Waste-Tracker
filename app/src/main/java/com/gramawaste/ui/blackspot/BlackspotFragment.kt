package com.gramawaste.ui.blackspot

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.gms.location.LocationServices
import com.gramawaste.data.model.BlackspotReport
import com.gramawaste.databinding.FragmentBlackspotBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class BlackspotFragment : Fragment() {

    private var _binding: FragmentBlackspotBinding? = null
    private val binding get() = _binding!!
    private val viewModel: BlackspotViewModel by viewModels()

    private var photoUri: Uri? = null
    private var currentLat = 0.0
    private var currentLng = 0.0

    // 📸 Camera
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && photoUri != null) {
            showImagePreview(photoUri!!)
        }
    }

    // 🖼 Gallery
    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            photoUri = it
            showImagePreview(it)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBlackspotBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        fetchCurrentLocation()
        setupClickListeners()
        observeViewModel()
    }

    // ✅ IMAGE PREVIEW
    private fun showImagePreview(uri: Uri) {
        binding.ivPhotoPreview.setImageURI(uri)
        binding.ivPhotoPreview.visibility = View.VISIBLE
    }

    // 📍 LOCATION (FIXED - NO CRASH)
    private fun fetchCurrentLocation() {

        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            binding.tvLocation.text = "Location permission not granted"
            return
        }

        val fusedClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        fusedClient.getCurrentLocation(
            com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
            null
        ).addOnSuccessListener { loc ->

            if (loc != null) {
                currentLat = loc.latitude
                currentLng = loc.longitude

                // ✅ SAFE FORMAT (NO CRASH)
                binding.tvLocation.text =
                    "Lat: ${"%.4f".format(loc.latitude)}, Lng: ${"%.4f".format(loc.longitude)}"

            } else {
                binding.tvLocation.text = "Unable to get location"
            }

        }.addOnFailureListener {
            binding.tvLocation.text = "Location error"
        }
    }

    private fun setupClickListeners() {
        binding.btnCamera.setOnClickListener { launchCamera() }
        binding.btnGallery.setOnClickListener { galleryLauncher.launch("image/*") }
        binding.btnSubmit.setOnClickListener { submitReport() }
    }

    private fun launchCamera() {
        val file = createImageFile()

        photoUri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            file
        )

        cameraLauncher.launch(photoUri)
    }

    private fun createImageFile(): File {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val dir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("BLACKSPOT_$timestamp", ".jpg", dir)
    }

    private fun submitReport() {

        val description = binding.etDescription.text.toString().trim()
        val name = binding.etName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()

        if (description.isEmpty()) {
            binding.etDescription.error = "Required"
            return
        }

        if (currentLat == 0.0 && currentLng == 0.0) {
            Toast.makeText(requireContext(), "Waiting for location...", Toast.LENGTH_SHORT).show()
            return
        }

        val report = BlackspotReport(
            latitude = currentLat,
            longitude = currentLng,
            description = description,
            reporterName = name,
            reporterPhone = phone
        )

        viewModel.submitReport(report, photoUri)
    }

    private fun observeViewModel() {

        viewModel.isLoading.observe(viewLifecycleOwner) {
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
        }

        viewModel.submitSuccess.observe(viewLifecycleOwner) {
            if (it) {
                Toast.makeText(requireContext(), "Report submitted successfully", Toast.LENGTH_LONG).show()
                clearForm()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) {
            it?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun clearForm() {
        binding.etDescription.text?.clear()
        binding.etName.text?.clear()
        binding.etPhone.text?.clear()
        binding.ivPhotoPreview.visibility = View.GONE
        photoUri = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}