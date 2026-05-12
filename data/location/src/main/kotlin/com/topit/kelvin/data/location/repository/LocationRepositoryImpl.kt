package com.topit.kelvin.data.location.repository

import android.content.Context
import android.location.Geocoder
import android.os.Build
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.topit.kelvin.core.common.AppError
import com.topit.kelvin.core.common.DispatcherProvider
import com.topit.kelvin.domain.model.Coordinates
import com.topit.kelvin.domain.model.LocationInfo
import com.topit.kelvin.domain.repository.LocationRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import kotlin.coroutines.resume

class LocationRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fusedClient: FusedLocationProviderClient,
    private val dispatchers: DispatcherProvider,
) : LocationRepository {

    override suspend fun getCurrentLocation(): Result<LocationInfo> =
        withContext(dispatchers.io) {
            runCatching {
                val cancellationSource = CancellationTokenSource()
                val location = fusedClient
                    .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancellationSource.token)
                    .await()
                    ?: throw AppError.LocationError.Unavailable()

                val coords = Coordinates(location.latitude, location.longitude)
                val cityName = fetchCityName(location.latitude, location.longitude)
                LocationInfo(coords, cityName)
            }.fold(
                onSuccess = { Result.success(it) },
                onFailure = { ex ->
                    when (ex) {
                        is SecurityException -> Result.failure(AppError.LocationError.PermissionDenied())
                        else -> Result.failure(AppError.LocationError.Unavailable())
                    }
                },
            )
        }

    override fun observeLocation(): Flow<LocationInfo> = flow {
        emit(getCurrentLocation().getOrThrow())
    }.flowOn(dispatchers.io)

    @Suppress("DEPRECATION")
    private suspend fun fetchCityName(lat: Double, lon: Double): String? =
        withContext(dispatchers.io) {
            if (!Geocoder.isPresent()) return@withContext null
            val geocoder = Geocoder(context, Locale.getDefault())
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(lat, lon, 1) { addresses ->
                            cont.resume(addresses.firstOrNull()?.locality)
                        }
                    }
                } else {
                    geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()?.locality
                }
            }.getOrNull()
        }
}
