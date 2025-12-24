package com.cardfree.sample.taptopay.configuration

import com.cardfree.sample.taptopay.BuildConfig

enum class AppEnvironment(
    val displayName: String,
    val apiEndpoint: String,
    val apiKey: String,
    val universalLinkBase: String
) {
    DEVELOPMENT(
        displayName = "DEV",
        apiEndpoint = "https://dev-payments.cardfree.net/v1/payment/session",
        apiKey = BuildConfig.DEV_API_KEY,
        universalLinkBase = "https://dev-mobile.cardfree.net/pay/tap-to-pay"
    ),

    UAT(
        displayName = "UAT",
        apiEndpoint = "https://uat-payments.cardfree.net/v1/payment/session",
        apiKey = BuildConfig.UAT_API_KEY,
        universalLinkBase = "https://uat-mobile.cardfree.net/pay/tap-to-pay"
    ),

    PRODUCTION(
        displayName = "PROD",
        apiEndpoint = "https://payments.cardfree.com/v1/payment/session",
        apiKey = BuildConfig.PRD_API_KEY,
        universalLinkBase = "https://mobile.cardfree.com/pay/tap-to-pay"
    );
}
