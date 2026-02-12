package com.example.MyCarGarage

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.MyCarGarage.ViewModel.AuthViewModel
import com.example.MyCarGarage.ViewModel.CameraViewModel
import com.example.MyCarGarage.ViewModel.NavigationController
import com.example.MyCarGarage.ui.theme.MyCarGarageTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val authViewModel : AuthViewModel by viewModels()
        val cameraViewModel : CameraViewModel by viewModels()

        enableEdgeToEdge()
        setContent {
            MyCarGarageTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavigationController(Modifier.padding(innerPadding), authViewModel, cameraViewModel);
                }
            }
        }
    }
}