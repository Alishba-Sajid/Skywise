package com.example.skywise.core.common

import kotlin.coroutines.cancellation.CancellationException

inline fun <T> resultOf(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}
