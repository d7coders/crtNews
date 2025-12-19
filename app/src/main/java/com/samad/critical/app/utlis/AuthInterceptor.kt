package com.samad.critical.app.utlis

import com.samad.critical.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor() : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val requestBuilder = chain.request().newBuilder()
        requestBuilder.addHeader("X-Api-Key", BuildConfig.API_KEY)
        return chain.proceed(requestBuilder.build())
    }
}