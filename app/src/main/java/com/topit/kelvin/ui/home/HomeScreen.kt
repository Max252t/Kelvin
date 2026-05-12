package com.topit.kelvin.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.topit.kelvin.R
import com.topit.kelvin.core.common.AppError
import com.topit.kelvin.domain.model.DailyForecast
import com.topit.kelvin.domain.model.LocationInfo
import com.topit.kelvin.domain.model.WeatherSnapshot
import com.topit.kelvin.ui.WeatherUiState
import com.topit.kelvin.ui.emoji
import com.topit.kelvin.ui.gradientColors
import com.topit.kelvin.ui.labelRes
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: WeatherUiState,
    onRefresh: () -> Unit,
    onSearchCity: () -> Unit,
    onSettings: () -> Unit,
) {
    when (uiState) {
        is WeatherUiState.Loading -> LoadingContent()
        is WeatherUiState.Error -> ErrorContent(uiState.error, onRetry = onRefresh)
        is WeatherUiState.Success -> WeatherContent(
            snapshot = uiState.snapshot,
            location = uiState.location,
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            onSearchCity = onSearchCity,
            onSettings = onSettings,
        )
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0369A1), Color(0xFF0EA5E9)))),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp)
            Text(stringResource(R.string.fetching_weather), color = Color.White, fontSize = 16.sp)
        }
    }
}

@Composable
private fun ErrorContent(error: AppError, onRetry: () -> Unit) {
    val message = when (error) {
        is AppError.LocationError.PermissionDenied -> stringResource(R.string.error_location_permission)
        is AppError.LocationError.Unavailable -> stringResource(R.string.error_location_unavailable)
        is AppError.NetworkError -> stringResource(R.string.error_no_internet)
        else -> stringResource(R.string.error_unknown)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF263238), Color(0xFF37474F)))),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(40.dp),
        ) {
            Text("⚠️", fontSize = 64.sp)
            Text(
                text = message,
                color = Color.White,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp,
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF263238),
                ),
                modifier = Modifier.padding(top = 8.dp),
            ) {
                Text(stringResource(R.string.try_again), fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeatherContent(
    snapshot: WeatherSnapshot,
    location: LocationInfo,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onSearchCity: () -> Unit,
    onSettings: () -> Unit,
) {
    val current = snapshot.current
    val gradient = current.condition.gradientColors(current.isDay)
    val pullState = rememberPullToRefreshState()

    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(gradient)),
    ) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            state = pullState,
            modifier = Modifier.fillMaxSize(),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = WindowInsets.safeDrawing.asPaddingValues(),
            ) {
                item {
                    Text(
                        text = location.cityName ?: stringResource(R.string.current_location),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        textAlign = TextAlign.Center,
                    )
                }

                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 4.dp),
                    ) {
                        Text(text = current.condition.emoji(), fontSize = 88.sp)
                        Text(
                            text = "${current.temperature.toInt()}°",
                            fontSize = 100.sp,
                            fontWeight = FontWeight.Thin,
                            color = Color.White,
                            lineHeight = 104.sp,
                        )
                        Text(
                            text = stringResource(current.condition.labelRes()),
                            fontSize = 20.sp,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                        Text(
                            text = stringResource(R.string.feels_like, current.feelsLike.toInt()),
                            fontSize = 15.sp,
                            color = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 48.dp, vertical = 20.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        MetricTile(
                            icon = Icons.Default.Air,
                            value = stringResource(R.string.wind_value, current.windSpeedMs.toInt()),
                            label = stringResource(R.string.wind),
                        )
                        MetricTile(
                            icon = Icons.Default.WaterDrop,
                            value = stringResource(R.string.humidity_value, current.humidityPct),
                            label = stringResource(R.string.humidity),
                        )
                    }
                }

                item {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 24.dp),
                        color = Color.White.copy(alpha = 0.25f),
                    )
                    Text(
                        text = stringResource(R.string.forecast_header),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.7f),
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    )
                }

                items(snapshot.daily) { day ->
                    DailyRow(day)
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 24.dp),
                        color = Color.White.copy(alpha = 0.12f),
                    )
                }
            }
        }

        // android/skills edge-to-edge: gradient Spacer over status bar
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(statusBarHeight + 16.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            gradient.first().copy(alpha = 0.9f),
                            Color.Transparent,
                        )
                    )
                ),
        )

        // Settings icon — top-start
        IconButton(
            onClick = onSettings,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = statusBarHeight + 4.dp, start = 8.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = stringResource(R.string.settings),
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(24.dp),
            )
        }

        // Search icon — top-end
        IconButton(
            onClick = onSearchCity,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = statusBarHeight + 4.dp, end = 8.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = stringResource(R.string.search_city_title),
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun MetricTile(icon: ImageVector, value: String, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Surface(
            shape = MaterialTheme.shapes.small,
            color = Color.White.copy(alpha = 0.18f),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier
                    .padding(10.dp)
                    .size(22.dp),
            )
        }
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(label, color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
    }
}

private val dayFormatter = DateTimeFormatter.ofPattern("EEE")

@Composable
private fun DailyRow(day: DailyForecast) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = day.date.format(dayFormatter),
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(52.dp),
        )
        Text(text = day.condition.emoji(), fontSize = 26.sp)
        Text(
            text = "${day.tempMax.toInt()}°  /  ${day.tempMin.toInt()}°",
            color = Color.White,
            fontSize = 16.sp,
        )
    }
}
