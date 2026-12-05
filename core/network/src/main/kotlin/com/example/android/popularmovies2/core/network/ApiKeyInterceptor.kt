package com.example.android.popularmovies2.core.network

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds TMDb's `api_key` query parameter to every request (a decorator in OkHttp's interceptor
 * chain), so authentication is one concern in one place instead of a parameter on every API call.
 */
internal class ApiKeyInterceptor(private val apiKey: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url.newBuilder().addQueryParameter(API_KEY_PARAMETER, apiKey).build()
        return chain.proceed(request.newBuilder().url(url).build())
    }

    private companion object {
        const val API_KEY_PARAMETER = "api_key"
    }
}
