package com.cardfree.sample.taptopay

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardfree.sample.taptopay.configuration.AppEnvironment
import com.cardfree.sample.taptopay.network.ApiClient
import com.cardfree.sample.taptopay.network.errors.AppError
import com.cardfree.sample.taptopay.network.models.PaymentSessionRequest
import com.cardfree.sample.taptopay.network.models.PaymentSessionResponse
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import androidx.core.net.toUri


enum class ResultCode(val rawValue: String) {
    FAILED("failed"),
    USER_CANCELED("user_canceled"),
    SYSTEM_CANCELED("system_canceled"),
    BAD_REQUEST("bad_request"),
    SUCCESS("success");

    companion object {
        fun fromRawValue(raw: String): ResultCode {
            return ResultCode.entries.find { it.rawValue == raw } ?: FAILED
        }
    }
}

enum class CacheKey(val key: String) {
    AMOUNT("amount"),
    STORE_ID("store_id"),
    ORDER_ID("order_id"),
    ENVIRONMENT("environment")
}

class ContentViewModel(private val apiClient: ApiClient) : ViewModel() {
    private val CACHE_NAME = "input_cache";

    // Inputs
    var amount by mutableStateOf("")
    var storeId by mutableStateOf("")
    var orderId by mutableStateOf("")
    var selectedEnvironment by mutableStateOf(AppEnvironment.DEVELOPMENT)

    // Outputs
    var resultText by mutableStateOf("")
    var isResultError by mutableStateOf(true)
    var isLoading by mutableStateOf(false)

    private var ipAddress: String? = null

    // IP Address
    fun initIpAddress() {
        viewModelScope.launch {
            fetchIpAddress()
        }
    }

    private suspend fun fetchIpAddress() {
        val ip = apiClient.fetchExternalIP()
        if (!ip.isNullOrEmpty()) {
            ipAddress = ip
        }
    }

    // Submit Action
    fun submit(context: Context) {
        // Validate return URL
        val returnUrl = "${context.getString(R.string.deeplink_scheme)}://${context.getString(R.string.deeplink_host)}"
        val uri = try {
            returnUrl.toUri()
        } catch (_: Exception) {
            null
        }
        if (uri == null) {
            resultText = "Invalid return URL"
            isResultError = true
            return
        }

        // Validate amount
        if (!isValidCurrency(amount)) {
            resultText = "Invalid amount"
            isResultError = true
            return
        }

        // Validate store ID
        if (storeId.isEmpty()) {
            resultText = "Store ID is required"
            isResultError = true
            return
        }

        // Save selected input to cache
        saveToCache(context)

        isLoading = true
        resultText = ""

        viewModelScope.launch {
            try {
                val ipAddress = apiClient.fetchExternalIP()
                if (ipAddress?.isEmpty() == true) {
                    isResultError = true
                    resultText = "Failed to get IP address"
                    return@launch
                }
                val request = PaymentSessionRequest(
                    storeId = storeId,
                    clientIpAddress = ipAddress!!
                )
                val response = apiClient.createPaymentSession(
                    request = request,
                    environment = selectedEnvironment,
                )

                handlePaymentSessionResponse(
                    context = context,
                    response = response,
                    error = null
                )
            } catch (e: AppError) {
                isResultError = true
                handlePaymentSessionResponse(
                    context = context,
                    response = null,
                    error = e
                )
            } finally {
                isLoading = false
            }
        }
    }

    // Handle create session API response
    fun handlePaymentSessionResponse(
        context: Context,
        response: List<PaymentSessionResponse>?,
        error: AppError?
    ) {
        if (error != null) {
            isResultError = true
            resultText = error.message ?: "Unknown error"
            return
        }

        if (response.isNullOrEmpty()) {
            isResultError = true
            resultText = "No payment session returned"
            return
        }

        // Take the first session (Swift took array first element)
        val session = response.first()

        // Build universal link
        val orderIdParam = if (orderId.isBlank()) "" else "&orderId=$orderId"

        val returnUrl = "${context.getString(R.string.deeplink_scheme)}://${context.getString(R.string.deeplink_host)}"
        val link = selectedEnvironment.universalLinkBase +
                "?paymentSessionId=${session.key}" +
                "&storeId=${session.storeId}" +
                "&amount=$amount" +
                "&returnUrl=${returnUrl}" +
                orderIdParam

        try {
            val intent = Intent(Intent.ACTION_VIEW, link.toUri())
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            // Failed to open link
            isResultError = true
            resultText = "Failed to open universal link"
        }
    }

    // MARK: - Deeplink handler
    fun handleDeepLinkResults(intent: Intent?) {
        val data: Uri? = intent?.data
        data?.let { uri ->
            // Parse query parameters
            val queryMap = uri.queryParameterNames.associateWith { uri.getQueryParameter(it) ?: "" }

            queryMap["result"]?.let { result ->
                val code = ResultCode.fromRawValue(result)
                val builder = StringBuilder()
                when (code) {
                    ResultCode.SUCCESS -> {
                        isResultError = false
                        builder.append("Result: Success\n")
                    }
                    ResultCode.BAD_REQUEST -> {
                        isResultError = true
                        builder.append("Result: Bad Request\n")
                    }
                    ResultCode.USER_CANCELED -> {
                        isResultError = true
                        builder.append("Result: User Canceled\n")
                    }
                    ResultCode.SYSTEM_CANCELED -> {
                        isResultError = true
                        builder.append("Result: System Canceled. Possibly network issues\n")
                    }
                    ResultCode.FAILED -> {
                        isResultError = true
                        builder.append("Result: Card transaction failed\n")
                    }
                }
                resultText = builder.toString()
            } ?: run {
                isResultError = true
                resultText = "Result: Unknown"
            }
        }
    }

    // Validator
    fun isValidCurrency(input: String): Boolean {
        return try {
            val format = NumberFormat.getNumberInstance(Locale.getDefault())
            format.isParseIntegerOnly = false
            format.parse(input) != null
        } catch (_: Exception) {
            false
        }
    }

    // Cache
    fun saveToCache(context: Context) {
        val prefs = context.getSharedPreferences(CACHE_NAME, Context.MODE_PRIVATE)
        with(prefs.edit()) {
            putString(CacheKey.AMOUNT.key, amount)
            putString(CacheKey.ORDER_ID.key, orderId)
            putString(CacheKey.STORE_ID.key, storeId)
            putString(CacheKey.ENVIRONMENT.key, selectedEnvironment.displayName)
            apply()
        }
    }

    fun loadFromCache(context: Context) {
        val prefs = context.getSharedPreferences(CACHE_NAME, Context.MODE_PRIVATE)
        amount = prefs.getString(CacheKey.AMOUNT.key, "")!!
        orderId = prefs.getString(CacheKey.ORDER_ID.key, "")!!
        storeId = prefs.getString(CacheKey.STORE_ID.key, "")!!
        val envName = prefs.getString(CacheKey.ENVIRONMENT.key, "")!!
        val environment = AppEnvironment.entries
            .firstOrNull { it.displayName == envName }
        if (environment != null) {
            this.selectedEnvironment = environment
        }
    }
}

