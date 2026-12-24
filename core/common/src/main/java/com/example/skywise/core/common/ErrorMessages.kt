package com.example.skywise.core.common

fun Throwable.userMessage(): String = when (this) {
    is java.net.UnknownHostException -> "No internet connection."
    is java.net.SocketTimeoutException -> "The request timed out. Please try again."
    else -> message?.takeIf { it.isNotBlank() } ?: "Something went wrong."
}
