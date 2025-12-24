package com.cardfree.sample.taptopay.network.models

import com.squareup.moshi.Json

data class PaymentSessionRequest(
    @Json(name = "storeId")
    val storeId: String?,

    @Json(name = "clientIpAddress")
    val clientIpAddress: String
)
