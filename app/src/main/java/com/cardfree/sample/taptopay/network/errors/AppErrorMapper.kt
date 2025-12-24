package com.cardfree.sample.taptopay.network.errors

import com.cardfree.sample.taptopay.network.models.ApiErrorResponse
import com.squareup.moshi.Moshi

object ApiErrorMapper {

    private val moshi = Moshi.Builder().build()
    private val adapter = moshi.adapter(ApiErrorResponse::class.java)

    fun map(
        statusCode: Int,
        data: String?
    ): AppError {
        if (statusCode == 401) {
            return AppError.Unauthorized
        }

        if (data.isNullOrBlank()) {
            return AppError.Unknown
        }

        val errorResponse = try {
            adapter.fromJson(data)
        } catch (e: Exception) {
            return AppError.Failure(e.localizedMessage)
        }

        if (errorResponse == null || errorResponse.errors.isEmpty()) {
            return AppError.Unknown
        }

        for (error in errorResponse.errors) {
            when (error.code) {
                "unauthorized-error" -> return AppError.Unauthorized
            }
        }

        // Show server error
        val messages = errorResponse.errors.map { it.message }
        return AppError.Server(messages)
    }
}
