package com.cardfree.sample.taptopay.network.models

import com.squareup.moshi.Json

data class PaymentSessionResponse(
    @Json(name = "type")
    val type: String,

    @Json(name = "merchantId")
    val merchantId: Int,

    @Json(name = "storeId")
    val storeId: Int,

    @Json(name = "paymentLocationId")
    val paymentLocationId: String,

    @Json(name = "clientIpAddress")
    val clientIpAddress: String,

    @Json(name = "key")
    val key: String,

    @Json(name = "validated")
    val validated: Boolean,

    @Json(name = "paymentMethod")
    val paymentMethod: String
)
