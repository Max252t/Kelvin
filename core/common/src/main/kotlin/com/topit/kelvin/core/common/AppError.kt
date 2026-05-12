package com.topit.kelvin.core.common

sealed class AppError(message: String, cause: Throwable? = null) : Exception(message, cause) {

    sealed class LocationError(message: String) : AppError(message) {
        class PermissionDenied : LocationError("Location permission denied")
        class Unavailable : LocationError("Location unavailable")
    }

    class NetworkError(cause: Throwable) : AppError("Network error: ${cause.message}", cause)

    class UnknownError(cause: Throwable) : AppError("Unknown error: ${cause.message}", cause)
}
