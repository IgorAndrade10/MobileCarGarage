package com.example.MyCarGarage.ViewModel

import android.Manifest
import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.example.MyCarGarage.Model.AuthModel
import com.example.MyCarGarage.Model.AuthState
import com.example.MyCarGarage.Model.APICommunication
import android.graphics.Bitmap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.MyCarGarage.Model.toFile
import com.google.android.gms.location.LocationServices
import android.location.Location
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.MyCarGarage.Model.CarPhoto
import com.google.android.gms.location.Priority
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {

    private val authModel = AuthModel()
    private val apiModel = APICommunication()
    private val authState: LiveData<AuthState> = authModel.authState
    val authStateText: LiveData<String> = authState.map { state ->
        when (state) {
            is AuthState.Authenticated -> "Authenticated"
            is AuthState.Unauthenticated -> "Unauthenticated"
            is AuthState.Loading -> "Loading"
            is AuthState.Error -> state.message
        }
    }
    val brands = mutableStateListOf<CarPhoto>()
    var isLoading by mutableStateOf(false)

    var clickedCar: CarPhoto? = null

    fun login(email: String, password: String) {
        authModel.login(email, password)
    }

    fun signup(email: String, password: String, username: String?) {
        authModel.signup(email, password, username)
    }

    fun signout() {
        authModel.signout()
    }

    fun setToLoading(value: Boolean) {
        isLoading = value
    }

    fun setToClickedCar(value: CarPhoto) {
        clickedCar = value
    }

    fun clearToClickedCar() {
        clickedCar = null
    }

    fun checkAuthStatus() {
        authModel.signout()
    }

    fun currentUserEmail(): String? {
        return authModel.getEmail()
    }

    fun currentUsername(): String? {
        return authModel.getUsername()
    }

    fun getImages() {
        viewModelScope.launch {
            val list = apiModel.fetchUserCars()
            if (list != null) {
                brands.clear()
                brands.addAll(list)
            }
        }
    }

    fun sendPhoto(bitmap: Bitmap, context: Context, location: Location?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            val photoFile = bitmap.toFile(context)
            try {
                val carPhoto = apiModel.detectCar(photoFile, location)
                if (carPhoto != null) {
                    brands.add(0, carPhoto)
                }
                onSuccess()
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Upload error", e)
            } finally {
                isLoading = false
            }
        }
    }
}

class CameraViewModel : ViewModel() {

    private val _state = MutableStateFlow(CameraState())
    val state = _state.asStateFlow()
    private val apiModel = APICommunication()

    fun onPhotoCaptured(bitmap: Bitmap) {
        updateCapturedPhotoState(bitmap)
    }

    fun onCapturedPhotoConsumed() {
        updateCapturedPhotoState(null)
    }

    private fun updateCapturedPhotoState(updatedPhoto: Bitmap?) {
        val oldBitmap = _state.value.capturedImage
        _state.value = _state.value.copy(capturedImage = updatedPhoto)
        if (updatedPhoto != null && oldBitmap != null && oldBitmap != updatedPhoto) {
            oldBitmap.recycle()
        }
    }

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    suspend fun getLocation(context: Context): Location? {
        val fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)

        return try {
            fusedLocationProviderClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
            ).await()
        } catch (e: Exception) {
            null
        }
    }

    override fun onCleared() {
        _state.value.capturedImage?.recycle()
        super.onCleared()
    }
}

data class CameraState(
    val capturedImage: Bitmap? = null
)
