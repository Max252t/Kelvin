package com.topit.kelvin

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.topit.kelvin.notification.NotificationScheduler
import com.topit.kelvin.ui.WeatherViewModel
import com.topit.kelvin.ui.home.HomeScreen
import com.topit.kelvin.ui.permission.PermissionScreen
import com.topit.kelvin.ui.search.CitySearchScreen
import com.topit.kelvin.ui.settings.LANG_EN
import com.topit.kelvin.ui.settings.LANG_RU
import com.topit.kelvin.ui.settings.SettingsScreen
import com.topit.kelvin.ui.theme.KelvinTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

private const val PREFS_NAME = "kelvin_settings"
private const val KEY_LANGUAGE = "language"
private const val KEY_NOTIF_ENABLED = "notif_enabled"
private const val KEY_NOTIF_INTERVAL = "notif_interval_hours"
private const val DEFAULT_INTERVAL = 3

private enum class Screen { HOME, CITY_SEARCH, SETTINGS }

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: WeatherViewModel by viewModels()

    // ── Locale override: applies stored language before resources are resolved ──
    override fun attachBaseContext(newBase: Context) {
        val lang = newBase
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, "") ?: ""
        if (lang.isNotBlank()) {
            val locale = Locale.forLanguageTag(lang)
            Locale.setDefault(locale)
            val config = Configuration(newBase.resources.configuration)
            config.setLocale(locale)
            super.attachBaseContext(newBase.createConfigurationContext(config))
        } else {
            super.attachBaseContext(newBase)
        }
    }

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
                    onSettings = { screen = Screen.SETTINGS },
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

            Screen.SETTINGS -> {
                val prefs = remember {
                    getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                }
                val currentLanguage = remember {
                    prefs.getString(KEY_LANGUAGE, "") ?: ""
                }
                var notifEnabled by remember {
                    mutableStateOf(prefs.getBoolean(KEY_NOTIF_ENABLED, false))
                }
                var notifInterval by remember {
                    mutableStateOf(prefs.getInt(KEY_NOTIF_INTERVAL, DEFAULT_INTERVAL))
                }

                // Permission launcher for POST_NOTIFICATIONS (Android 13+)
                val notifPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { granted ->
                    if (granted) {
                        prefs.edit().putBoolean(KEY_NOTIF_ENABLED, true).apply()
                        notifEnabled = true
                        NotificationScheduler.schedule(this, notifInterval)
                    }
                }

                SettingsScreen(
                    currentLanguage = currentLanguage,
                    notificationsEnabled = notifEnabled,
                    notificationIntervalHours = notifInterval,
                    onLanguageSelected = { lang ->
                        prefs.edit().putString(KEY_LANGUAGE, lang).apply()
                        recreate()
                    },
                    onNotificationsToggled = { enabled ->
                        if (enabled) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    this,
                                    Manifest.permission.POST_NOTIFICATIONS,
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    prefs.edit().putBoolean(KEY_NOTIF_ENABLED, true).apply()
                                    notifEnabled = true
                                    NotificationScheduler.schedule(this, notifInterval)
                                } else {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                prefs.edit().putBoolean(KEY_NOTIF_ENABLED, true).apply()
                                notifEnabled = true
                                NotificationScheduler.schedule(this, notifInterval)
                            }
                        } else {
                            prefs.edit().putBoolean(KEY_NOTIF_ENABLED, false).apply()
                            notifEnabled = false
                            NotificationScheduler.cancel(this)
                        }
                    },
                    onNotificationIntervalSelected = { hours ->
                        prefs.edit().putInt(KEY_NOTIF_INTERVAL, hours).apply()
                        notifInterval = hours
                        if (notifEnabled) {
                            NotificationScheduler.schedule(this, hours)
                        }
                    },
                    onBack = { screen = Screen.HOME },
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
