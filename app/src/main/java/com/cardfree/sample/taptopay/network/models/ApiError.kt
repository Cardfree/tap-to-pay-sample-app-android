package com.cardfree.sample.taptopay.network.models

import com.squareup.moshi.Json

data class ApiError(
    @Json(name = "code")
    val code: String,

    @Json(name = "message")
    val message: String
)
