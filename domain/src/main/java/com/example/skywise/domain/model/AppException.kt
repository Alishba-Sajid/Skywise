package com.example.skywise.domain.model

open class AppException(
    override val message: String,
    cause: Throwable? = null
) : Exception(message, cause)

class LocationPermissionException :
    AppException("Skywise needs location permission to find your city.")

class LocationServicesDisabledException :
    AppException("Location is turned off on this device.")
