package com.samad.critical.domain

sealed class ApiError : Throwable() {
    object Network : ApiError()
    object Unauthorized : ApiError()
    object NotFound : ApiError()
    data class Server(val code: Int, val msg: String) : ApiError()
    data class Unknown(val reason: Throwable) : ApiError()
}