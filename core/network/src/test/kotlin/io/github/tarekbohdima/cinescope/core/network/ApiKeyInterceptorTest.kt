package io.github.tarekbohdima.cinescope.core.network

import okhttp3.HttpUrl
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
        val url =
            intercept(
                ApiKeyInterceptor("api_key", "secret"),
                "https://example.test/3/movie/popular?page=2",
            )
        assertEquals("secret", url.queryParameter("api_key"))
        assertEquals("2", url.queryParameter("page"))
        assertEquals("/3/movie/popular", url.encodedPath)
    }

    @Test
    fun usesTheGivenParameterName() {
        val url = intercept(ApiKeyInterceptor("apikey", "omdb"), "https://example.test/?i=tt1")
        assertEquals("omdb", url.queryParameter("apikey"))
        assertEquals(null, url.queryParameter("api_key"))
        assertEquals("tt1", url.queryParameter("i"))
    }

    private fun intercept(interceptor: ApiKeyInterceptor, requestUrl: String): HttpUrl {
        val original = Request.Builder().url(requestUrl).build()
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

        interceptor.intercept(chain)

        verify(chain).proceed(captor.capture())
        return captor.firstValue.url
    }
}
