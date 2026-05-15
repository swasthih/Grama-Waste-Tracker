package com.gramawaste.ui.blackspot

import android.net.Uri
import android.util.Log
import androidx.lifecycle.*
import com.gramawaste.data.model.BlackspotReport
import com.gramawaste.data.repository.FirebaseRepository
import kotlinx.coroutines.launch

class BlackspotViewModel : ViewModel() {

    private val repo = FirebaseRepository()

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _submitSuccess = MutableLiveData(false)
    val submitSuccess: LiveData<Boolean> = _submitSuccess

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun submitReport(report: BlackspotReport, imageUri: Uri?) {
        viewModelScope.launch {

            _isLoading.value = true
            _error.value = null
            _submitSuccess.value = false

            try {
                // ✅ NO Firebase Storage → just store local URI
                val imageUrl = imageUri?.toString() ?: ""

                Log.d("BLACKSPOT", "Image URI: $imageUrl")

                // ✅ Save report to Firebase DB
                val withImage = report.copy(imageUrl = imageUrl)
                repo.submitBlackspotReport(withImage)

                _submitSuccess.postValue(true)

            } catch (e: Exception) {
                Log.e("BLACKSPOT", "Submit error", e)
                _error.postValue("Error: ${e.localizedMessage ?: "Something went wrong"}")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}