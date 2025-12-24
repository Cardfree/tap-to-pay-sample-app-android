package com.cardfree.sample.taptopay.network.errors

sealed class AppError(message: String? = null) : Exception(message) {

    object Unauthorized : AppError() {
        private fun readResolve(): Any = Unauthorized
    }

    object InvalidEndpoint : AppError() {
        private fun readResolve(): Any = InvalidEndpoint
    }

    object Unknown : AppError() {
        private fun readResolve(): Any = Unknown
    }

    data class Failure(val errorDescription: String?) : AppError(errorDescription)
    data class Server(val messages: List<String>) : AppError(messages.joinToString("\n"))

    override val message: String?
        get() = when (this) {
            Unauthorized ->
                "Authorization failed. Please check your API key."
            InvalidEndpoint ->
                "Invalid API endpoint."
            is Failure ->
                errorDescription ?: "There was an error! Please try again."
            is Server ->
                messages.joinToString("\n")
            Unknown ->
                "An unexpected error occurred."
        }
}
