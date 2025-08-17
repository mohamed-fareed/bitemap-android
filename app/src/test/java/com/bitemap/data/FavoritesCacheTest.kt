package com.bitemap.data

import android.content.SharedPreferences
import com.google.gson.Gson
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class RestaurantsCacheFavoritesTest {
    private val sharedPreferences: SharedPreferences = mockk(relaxed = true)
    private val editor: SharedPreferences.Editor = mockk(relaxed = true)
    private lateinit var cache: RestaurantsCache

    @Before
    fun setUp() {
        every { sharedPreferences.edit() } returns editor
        every { sharedPreferences.getString(any(), any()) } returns null
        every { sharedPreferences.getStringSet(any(), any()) } returns emptySet()
        cache = RestaurantsCacheImpl(sharedPreferences, Gson())
    }

    @Test
    fun `observeFavoriteIds emits empty initially`() = runTest {
        assertTrue(cache.observeFavoriteIds().first().isEmpty())
    }

    @Test
    fun `setFavorite adds id when true`() = runTest {
        cache.setFavorite("r1", true)
        val ids = cache.observeFavoriteIds().first()
        assertTrue("r1" in ids)
    }

    @Test
    fun `setFavorite removes id when false`() = runTest {
        cache.setFavorite("r1", true)
        cache.setFavorite("r1", false)
        val ids = cache.observeFavoriteIds().first()
        assertFalse("r1" in ids)
    }

    @Test
    fun `toggleFavorite toggles state`() = runTest {
        cache.toggleFavorite("r1")
        assertTrue(cache.isFavorite("r1"))
        cache.toggleFavorite("r1")
        assertFalse(cache.isFavorite("r1"))
    }
}
