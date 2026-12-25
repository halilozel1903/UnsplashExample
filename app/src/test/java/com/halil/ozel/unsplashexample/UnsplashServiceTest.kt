package com.halil.ozel.unsplashexample

import com.halil.ozel.unsplashexample.data.UnsplashService
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class UnsplashServiceTest {
    private val server = MockWebServer()
    private lateinit var service: UnsplashService

    @Before
    fun start() {
        server.start()
        service = UnsplashService.create("test-key", server.url("/").toString())
    }

    @After
    fun stop() = server.close()

    private fun photo(description: String) = """{"id":"a","description":$description,"alt_description":"a cat",
        "width":3,"height":2,"color":"#fff","urls":{"small":"s","regular":"r","raw":"x"},
        "user":{"name":"Ada","id":"1"},"links":{"html":"https://unsplash.com/photos/a"}}"""

    @Test
    fun `sends the key in a header and reads photos without a description`() = runBlocking {
        server.enqueue(MockResponse(body = "[${photo("null")}]"))

        val photos = service.latest(page = 2)

        val request = server.takeRequest()
        assertEquals("Client-ID test-key", request.headers["Authorization"])
        assertEquals("2", request.url.queryParameter("page"))
        assertEquals("a cat", photos.single().title)
    }

    @Test
    fun `searches all of Unsplash`() = runBlocking {
        server.enqueue(MockResponse(body = """{"total":1,"total_pages":1,"results":[${photo("\"Cat\"")}]}"""))

        val result = service.search("cats & dogs", page = 1)

        assertEquals("cats & dogs", server.takeRequest().url.queryParameter("query"))
        assertEquals("Cat", result.results.single().title)
    }
}
