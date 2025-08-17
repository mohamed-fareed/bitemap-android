package com.bitemap.data

import android.content.SharedPreferences
import com.bitemap.data.dto.RestaurantDto
import com.google.gson.Gson
import io.mockk.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class RestaurantsCacheTest {

    private val sharedPreferences: SharedPreferences = mockk(relaxed = true)
    private val editor: SharedPreferences.Editor = mockk(relaxed = true)
    private lateinit var cache: RestaurantsCache
    private val gson = Gson()

    @Before
    fun setUp() {
        every { sharedPreferences.edit() } returns editor
        cache = RestaurantsCacheImpl(sharedPreferences, gson)
    }

    @After
    fun tearDown() {
        clearAllMocks()
    }

    @Test
    fun `getCachedRestaurants returns empty list when cache entry missing`() {
        every { sharedPreferences.getString("key_restaurants", null) } returns null
        val result = cache.getCachedRestaurants()
        assertTrue(result.isEmpty())
    }

    @Test
    fun `getCachedRestaurants returns stored list when cache entry present`() {
        val list = listOf(RestaurantDto("1", "Name", "Desc", "img.png", "20-30 min", 4.5f))
        val jsonSlot = slot<String>()
        every { editor.putString("key_restaurants", capture(jsonSlot)) } returns editor
        every { editor.apply() } just Runs
        every { sharedPreferences.getString("key_restaurants", null) } answers { jsonSlot.captured }

        cache.cacheRestaurants(list)
        val retrieved = cache.getCachedRestaurants()
        assertEquals(list, retrieved)
        assertTrue(jsonSlot.isCaptured)
        verify(exactly = 1) { editor.putString("key_restaurants", any()) }
        verify(exactly = 1) { editor.apply() }
    }

    @Test
    fun `getCachedRestaurants returns empty list when cache json corrupt`() {
        every { sharedPreferences.getString("key_restaurants", null) } returns "not-json"
        every { editor.remove("key_restaurants") } returns editor
        every { editor.apply() } just Runs

        val result = cache.getCachedRestaurants()
        assertTrue(result.isEmpty())
        verify { editor.remove("key_restaurants") }
        verify(exactly = 1) { editor.apply() }
    }
}
