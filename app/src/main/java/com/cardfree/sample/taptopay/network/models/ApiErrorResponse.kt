package com.cardfree.sample.taptopay.network.models

import com.squareup.moshi.Json

data class ApiErrorResponse(
    @Json(name = "errors")
    val errors: List<ApiError>
)
