package com.example.skywise.core.common

import com.example.skywise.domain.model.AppException
import java.io.IOException
import java.net.SocketTimeoutException

fun Throwable.userMessage(): String = when (this) {
    is AppException -> message
    is SocketTimeoutException -> "The request timed out. Please try again."
    is IOException -> "No internet connection."
    else -> "Something went wrong. Please try again."
}
