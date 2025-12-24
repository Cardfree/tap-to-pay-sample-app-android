package com.cardfree.sample.taptopay.network.models

import com.squareup.moshi.Json

data class IPResponse(
    @Json(name = "ip")
    val ip: String
)
