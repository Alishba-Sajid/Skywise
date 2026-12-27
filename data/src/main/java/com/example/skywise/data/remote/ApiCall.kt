package com.example.skywise.data.remote

import com.example.skywise.core.common.resultOf
import com.example.skywise.domain.model.AppException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

inline fun <T> apiCall(block: () -> T): Result<T> = resultOf {
    try {
        block()
    } catch (e: HttpException) {
        throw AppException("The weather service is not available right now. Please try again.", e)
    } catch (e: SerializationException) {
        throw AppException("The weather service sent an unexpected answer. Please try again.", e)
    }
}
