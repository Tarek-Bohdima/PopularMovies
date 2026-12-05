package com.example.android.popularmovies2.core.network

import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class ApiKeyInterceptorTest {
    @Test
    fun addsApiKeyQueryParameterAndKeepsTheRest() {
        val original = Request.Builder().url("https://example.test/3/movie/popular?page=2").build()
        val captor = argumentCaptor<Request>()
        val chain = mock<Interceptor.Chain> {
            on { request() } doAnswer { original }
        }
        whenever(chain.proceed(any())).thenAnswer { invocation ->
            Response.Builder()
                .request(invocation.getArgument(0))
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .build()
        }

        ApiKeyInterceptor("secret").intercept(chain)

        verify(chain).proceed(captor.capture())
        val url = captor.firstValue.url
        assertEquals("secret", url.queryParameter("api_key"))
        assertEquals("2", url.queryParameter("page"))
        assertEquals("/3/movie/popular", url.encodedPath)
    }
}
