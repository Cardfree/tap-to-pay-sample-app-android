package com.cardfree.sample.taptopay.network

import android.content.Context
import android.os.Build
import android.provider.Settings
import com.cardfree.sample.taptopay.configuration.AppEnvironment
import com.cardfree.sample.taptopay.network.errors.ApiErrorMapper
import com.cardfree.sample.taptopay.network.models.IPResponse
import com.cardfree.sample.taptopay.network.models.PaymentSessionRequest
import com.cardfree.sample.taptopay.network.models.PaymentSessionResponse
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID

class ApiClient(private val context: Context) {

    private val client = OkHttpClient()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val jsonMediaType = "application/json".toMediaType()

    // Create Payment Session
    suspend fun createPaymentSession(
        request: PaymentSessionRequest,
        environment: AppEnvironment
    ): List<PaymentSessionResponse> = withContext(Dispatchers.IO) {

        val url = environment.apiEndpoint

        val requestJson = moshi.adapter(PaymentSessionRequest::class.java)
            .toJson(request)

        val httpRequest = Request.Builder()
            .url(url)
            .post(requestJson.toRequestBody(jsonMediaType))
            .addHeader("Content-Type", "application/json")
            .addHeader("Authorization", "client ${environment.apiKey}")
            .addHeader("Source", "ExternalApp")
            .addHeader("Device-OS", "Android")
            .addHeader("Correlation-ID", UUID.randomUUID().toString())
            .addHeader("Device-Model", deviceModel())
            .addHeader("Device-OS-Version", Build.VERSION.RELEASE ?: "unknown")
            .addHeader("Device-Identifier", deviceIdentifier())
            .build()

        val response = client.newCall(httpRequest).execute()

        val body = response.body.string()

        if (response.isSuccessful) {
            val adapter: JsonAdapter<List<PaymentSessionResponse>> = moshi.adapter(
                Types.newParameterizedType(
                    List::class.java,
                    PaymentSessionResponse::class.java
                )
            )
            return@withContext adapter.fromJson(body) ?: emptyList()
        } else {
            throw ApiErrorMapper.map(
                statusCode = response.code,
                data = body
            )
        }
    }

    // Fetch External IP
    suspend fun fetchExternalIP(): String? = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("https://api.ipify.org?format=json")
            .get()
            .build()

        try {
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) return@withContext null

            val body = response.body.string()
            val adapter = moshi.adapter(IPResponse::class.java)
            adapter.fromJson(body)?.ip
        } catch (_: Exception) {
            null
        }
    }

    // Device Info
    private fun deviceModel(): String =
        "${Build.MANUFACTURER} ${Build.MODEL}"

    private fun deviceIdentifier(): String =
        Settings.System.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
}
