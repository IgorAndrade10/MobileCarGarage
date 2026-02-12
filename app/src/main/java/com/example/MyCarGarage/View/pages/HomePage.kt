package com.example.MyCarGarage.View.pages

import android.Manifest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.MyCarGarage.ViewModel.AuthViewModel
import com.example.MyCarGarage.R
import coil.compose.AsyncImage
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun HomePage(
    modifier: Modifier = Modifier,
    navController: NavController,
    authViewModel: AuthViewModel
) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.GALLERY) }
    val authState = authViewModel.authStateText.observeAsState()
    LaunchedEffect(authState.value) {
        when (authState.value) {
            "Unauthenticated" -> navController.navigate("login")
            else -> Unit
        }
    }
    val mySuiteItemColors = NavigationSuiteDefaults.itemColors(
        navigationBarItemColors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
            selectedTextColor = MaterialTheme.colorScheme.primary
        )
    )

    NavigationSuiteScaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onBackground,
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = { it.icon() },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it },
                    colors = mySuiteItemColors
                )
            }
        }
    ) {
        if (currentDestination == AppDestinations.GALLERY) {
            Gallery(navController = navController, authViewModel = authViewModel)
        } else if (currentDestination == AppDestinations.MAP) {
            Map(navController = navController, authViewModel = authViewModel)
        } else {
            Profile(navController = navController, authViewModel = authViewModel)
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: @Composable () -> Unit,
) {
    GALLERY(
        "Gallery",
        {
            Icon(
                painter = painterResource(R.drawable.grid_view_24dp_e3e3e3_fill0_wght400_grad0_opsz24),
                contentDescription = "Gallery"
            )
        }
    ),
    MAP(
        "Map",
        {
            Icon(
                painter = painterResource(R.drawable.map_24dp_e3e3e3_fill0_wght400_grad0_opsz24),
                contentDescription = "Map"
            )
        }
    ),
    PROFILE(
        "Profile",
        {
            Icon(
                imageVector = Icons.Default.AccountBox,
                contentDescription = "Profile"
            )
        }
    ),
}

@Composable
@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
fun Gallery(
    modifier: Modifier = Modifier,
    navController: NavController,
    authViewModel: AuthViewModel
){
    val authState = authViewModel.authStateText.observeAsState()
    var cameraPermissionState: PermissionState = rememberPermissionState(
        Manifest.permission.CAMERA
    )
    var locationPermissionState: PermissionState = rememberPermissionState(
        Manifest.permission.ACCESS_FINE_LOCATION
    )
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(
        state = rememberTopAppBarState()
    )
    LaunchedEffect(authState.value) {
        when (authState.value) {
            "Unauthenticated" -> navController.navigate("login")
            else -> Unit
        }
        authViewModel.getImages()
    }
    var expanded by remember { mutableStateOf(false) }
    val items = listOf(
        MiniFabItems(Icons.Filled.CameraAlt, "Camera"),
        //MiniFabItems(Icons.Filled.Image, "Gallery"),
    )
    val brandList = authViewModel.brands

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopBar(scrollBehavior = scrollBehavior, authViewModel = authViewModel)
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(bottom = 16.dp, end = 8.dp)) {
                AnimatedVisibility(
                    visible = expanded,
                    enter = fadeIn()+ slideInVertically(initialOffsetY = {it})+ expandVertically(),
                    exit = fadeOut()+slideOutVertically(targetOffsetY = {it})+ shrinkVertically()
                ) {
                    LazyColumn(modifier = Modifier.wrapContentSize(), contentPadding = PaddingValues(end = 4.dp)) {
                        items(items.size) {
                            SmallFloatingActionButton(
                                onClick = {
                                    if (items[it].title == "Gallery") {

                                    } else {
                                        if (cameraPermissionState.status.isGranted && locationPermissionState.status.isGranted) {
                                            navController.navigate("camera")
                                        } else {
                                            cameraPermissionState.launchPermissionRequest()
                                            locationPermissionState.launchPermissionRequest()
                                        }
                                    }
                                },
                                shape = CircleShape
                            ) {
                                Icon(imageVector = items[it].icon, contentDescription = "")
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
                val transition = updateTransition(targetState = expanded, label = "transition")
                val rotation by transition.animateFloat(label = "rotation") {
                    if (it) 45f else 0f
                }
                FloatingActionButton(onClick = {expanded = !expanded}, shape = CircleShape, containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = "", modifier = Modifier.rotate(rotation).size(32.dp))
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            items(brandList) { brand ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)), // Subtle metallic rim
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    onClick = {
                        authViewModel.setToClickedCar(brand)
                        navController.navigate("car")
                    },
                ) {
                    Box {
                        AsyncImage(
                            model = brand.gcs_path,
                            contentDescription = "Car Image",
                            modifier = Modifier.fillMaxWidth().height(220.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun Map(
    modifier: Modifier = Modifier,
    navController: NavController,
    authViewModel: AuthViewModel
){
    val authState = authViewModel.authStateText.observeAsState()
    val carList = authViewModel.brands
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(0.0, 0.0), 2f)
    }
    val locationPermissionState = rememberPermissionState(
        Manifest.permission.ACCESS_FINE_LOCATION
    )
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(
        state = rememberTopAppBarState()
    )
    LaunchedEffect(Unit) {
        locationPermissionState.launchPermissionRequest()
    }

    LaunchedEffect(authState.value) {
        if (authState.value == "Unauthenticated") {
            navController.navigate("login")
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopBar(scrollBehavior = scrollBehavior, authViewModel = authViewModel)
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    isMyLocationEnabled = locationPermissionState.status.isGranted
                ),
                uiSettings = MapUiSettings(
                    myLocationButtonEnabled = true,
                    zoomControlsEnabled = true
                )
            ) {
                carList.forEach { car ->
                    if (car.latitude != null && car.longitude != null) {
                        val position = LatLng(car.latitude, car.longitude)
                        val titleText = if (!car.vehicle_type.isNullOrBlank() || !car.model.isNullOrBlank()) {
                            "${car.vehicle_type.orEmpty()} ${car.model.orEmpty()}".trim()
                        } else {
                            "Unknown Car"
                        }

                        Marker(
                            state = MarkerState(position = position),
                            title = titleText,
                            snippet = "Tap for details",
                            onClick = {
                                authViewModel.setToClickedCar(car)
                                navController.navigate("car")
                                true
                            }
                        )
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Profile(
    modifier: Modifier = Modifier,
    navController: NavController,
    authViewModel: AuthViewModel
){
    val authState = authViewModel.authStateText.observeAsState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(
        state = rememberTopAppBarState()
    )
    LaunchedEffect(authState.value) {
        if (authState.value == "Unauthenticated") {
            navController.navigate("login")
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopBar(scrollBehavior = scrollBehavior, authViewModel = authViewModel)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Surface(
                modifier = Modifier.size(120.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile Picture",
                    modifier = Modifier.padding(24.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = authViewModel.currentUsername()?: "No Username Found",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = authViewModel.currentUserEmail() ?: "No Email Found",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))
            HorizontalDivider(thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(32.dp))

            /**
            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Edit Profile")
            }

            Spacer(modifier = Modifier.height(12.dp))**/
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior,
    authViewModel: AuthViewModel
) {
    CenterAlignedTopAppBar(
        modifier = modifier,
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.primary
        ),
        title = {
            Text("MY CAR GARAGE", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
        },
        actions = {
            IconButton(
                onClick = { authViewModel.signout() }
            ) {
                Icon(
                    painter = painterResource(R.drawable.logout_24dp_e3e3e3_fill0_wght400_grad0_opsz24),
                    contentDescription = "Logout",
                )
            }
        }
    )
}

data class MiniFabItems(
    val icon: ImageVector,
    val title: String
)