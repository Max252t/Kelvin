package com.topit.kelvin

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.topit.kelvin.ui.WeatherViewModel
import com.topit.kelvin.ui.home.HomeScreen
import com.topit.kelvin.ui.permission.PermissionScreen
import com.topit.kelvin.ui.search.CitySearchScreen
import com.topit.kelvin.ui.theme.KelvinTheme
import dagger.hilt.android.AndroidEntryPoint

private enum class Screen { HOME, CITY_SEARCH }

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: WeatherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        setContent {
            KelvinTheme(dynamicColor = false) {
                KelvinApp()
            }
        }
    }

    @Composable
    private fun KelvinApp() {
        var permissionGranted by rememberSaveable { mutableStateOf(hasLocationPermission()) }
        var screen by rememberSaveable { mutableStateOf(Screen.HOME) }

        if (!permissionGranted) {
            PermissionScreen(onPermissionGranted = { permissionGranted = true })
            return
        }

        when (screen) {
            Screen.HOME -> {
                LaunchedEffect(Unit) { viewModel.loadWeather() }
                val uiState by viewModel.uiState.collectAsState()
                HomeScreen(
                    uiState = uiState,
                    onRefresh = viewModel::refresh,
                    onSearchCity = { screen = Screen.CITY_SEARCH },
                )
            }

            Screen.CITY_SEARCH -> {
                CitySearchScreen(
                    onBack = { screen = Screen.HOME },
                    onCitySelected = {
                        screen = Screen.HOME
                        viewModel.loadWeather()
                    },
                )
            }
        }
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
}
