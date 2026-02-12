package com.example.MyCarGarage.ViewModel

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.MyCarGarage.View.pages.CameraPage
import com.example.MyCarGarage.View.pages.CarPage
import com.example.MyCarGarage.View.pages.HomePage
import com.example.MyCarGarage.View.pages.LoginPage
import com.example.MyCarGarage.View.pages.SignupPage


@Composable
fun NavigationController(modifier: Modifier = Modifier, authViewModel: AuthViewModel, cameraViewModel : CameraViewModel) {
    val navController = rememberNavController()

    NavHost(navController, startDestination = "login") {
        composable("login") {
            LoginPage(modifier,navController, authViewModel)
        }
        composable("signup") {
            SignupPage(modifier,navController, authViewModel)
        }
        composable("home") {
            HomePage(modifier,navController, authViewModel)
        }
        composable("camera") {
            CameraPage(modifier,navController, authViewModel, cameraViewModel)
        }
        composable("car") {
            CarPage(modifier,navController, authViewModel)
        }
    }
}