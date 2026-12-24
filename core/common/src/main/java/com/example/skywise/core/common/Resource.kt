package com.example.skywise.core.common

sealed interface Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>
    data class Error(val message: String, val cached: Boolean = false) : Resource<Nothing>
    data object Loading : Resource<Nothing>
}

fun Throwable.userMessage(): String = when (this) {
    is java.net.UnknownHostException -> "No internet connection."
    is java.net.SocketTimeoutException -> "The request timed out. Please try again."
    else -> message?.takeIf { it.isNotBlank() } ?: "Something went wrong."
}
