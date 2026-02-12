package com.example.MyCarGarage.Model

import android.content.Context
import android.graphics.Bitmap
import android.location.Location
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.http.*
import java.io.File
import kotlinx.coroutines.tasks.await
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.Response
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.RequestBody
import java.io.FileOutputStream
import okhttp3.RequestBody.Companion.toRequestBody

class AuthModel {
    private val auth : FirebaseAuth = FirebaseAuth.getInstance()
    private val _authState = MutableLiveData<AuthState>()
    val authState : LiveData<AuthState> = _authState

    init {
        _authState.value = AuthState.Loading
        checkAuthStatus()
    }

    fun checkAuthStatus() {
        if (auth.currentUser == null) {
            _authState.value = AuthState.Unauthenticated
        }else{
            _authState.value = AuthState.Authenticated
        }
    }

    fun login(email : String, password : String) {
        if (email.isEmpty() || password.isEmpty()) {
            _authState.value = AuthState.Error("Email or password cannot be empty")
            return
        }
        _authState.value = AuthState.Loading
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    _authState.value = AuthState.Authenticated
                }else{
                    _authState.value = AuthState.Error(it.exception?.message ?: "Something went wrong")
                }
            }
    }

    fun signup(email : String, password : String, username: String?) {
        if (email.isEmpty() || password.isEmpty()) {
            _authState.value = AuthState.Error("Email or password cannot be empty")
            return
        }
        _authState.value = AuthState.Loading
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    val user = auth.currentUser

                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(username?:"User")
                        .build()

                    user?.updateProfile(profileUpdates)
                        ?.addOnCompleteListener { profileTask ->
                            if (profileTask.isSuccessful) {
                                _authState.value = AuthState.Authenticated
                            } else {
                                _authState.value = AuthState.Error("Account created, but failed to set username.")
                            }
                        }
                }else{
                    _authState.value = AuthState.Error(it.exception?.message ?: "Something went wrong")
                }
            }
    }

    fun signout(){
        auth.signOut()
        _authState.value = AuthState.Unauthenticated
    }

    fun getEmail(): String? {
        return FirebaseAuth.getInstance().currentUser?.email
    }

    fun getUsername(): String? {
        return auth.currentUser?.displayName
    }
}

sealed class AuthState{
    object Authenticated : AuthState()
    object Unauthenticated : AuthState()
    object Loading : AuthState()
    data class Error(val message : String) : AuthState()
}

interface CarApiService {
    @Multipart
    @POST("detect_car")
    suspend fun detectCar(
        @Header("Authorization") token: String,
        @Part file: MultipartBody.Part,
        @Part("latitude") lat: RequestBody,
        @Part("longitude") lng: RequestBody
    ): Response<CarPhoto>

    @GET("user_photos/{user_id}")
    suspend fun getUserCars(
        @Path("user_id") userId: String
    ): Response<UserPhotosResponse>
}

data class UserPhotosResponse(
    val photos: List<CarPhoto>
)

data class CarPhoto(
    val gcs_path: String,
    val vehicle_type: String?,
    val model: String?,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timestamp: Any?
)

class APICommunication {
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://34.55.10.175:8000/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val carApiService = retrofit.create(CarApiService::class.java)

    suspend fun detectCar(file: File, location: Location?): CarPhoto? = withContext(Dispatchers.IO) {
        try {
            val latBody: RequestBody
            val lngBody: RequestBody
            if (location !== null){
                latBody = location.latitude.toString().toRequestBody("text/plain".toMediaTypeOrNull())
                lngBody = location.longitude.toString().toRequestBody("text/plain".toMediaTypeOrNull())
            } else {
                latBody = "unknown".toRequestBody("text/plain".toMediaTypeOrNull())
                lngBody = "unknown".toRequestBody("text/plain".toMediaTypeOrNull())
            }


            val result = Firebase.auth.currentUser?.getIdToken(true)?.await()
            val idToken = result?.token ?: return@withContext null

            val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData("file", file.name, requestFile)

            val response = carApiService.detectCar(idToken, body, latBody, lngBody)

            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun fetchUserCars(): List<CarPhoto>? = withContext(Dispatchers.IO) {
        try {
            val user = Firebase.auth.currentUser
            val userId = user?.uid ?: return@withContext null

            val response = carApiService.getUserCars(userId)

            if (response.isSuccessful) {
                response.body()?.photos
            } else {
                android.util.Log.e("API", "Error: ${response.errorBody()?.string()}")
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

suspend fun Bitmap.toFile(context: Context): File = withContext(Dispatchers.IO) {
    // Create a file name (e.g., car_detection_12345.jpg)
    val file = File(context.cacheDir, "temp_photo_${System.currentTimeMillis()}.jpg")

    FileOutputStream(file).use { out ->
        // Compress the bitmap into the file. 100 is max quality.
        this@toFile.compress(Bitmap.CompressFormat.JPEG, 100, out)
    }

    return@withContext file
}