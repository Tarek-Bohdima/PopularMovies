package io.github.tarekbohdima.cinescope.core.network

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds an API key query parameter to every request (a decorator in OkHttp's interceptor chain),
 * so authentication is one concern in one place instead of a parameter on every API call. TMDb
 * calls the parameter `api_key`, OMDb `apikey`.
 */
internal class ApiKeyInterceptor(private val parameterName: String, private val apiKey: String) :
    Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url.newBuilder().addQueryParameter(parameterName, apiKey).build()
        return chain.proceed(request.newBuilder().url(url).build())
    }
}
