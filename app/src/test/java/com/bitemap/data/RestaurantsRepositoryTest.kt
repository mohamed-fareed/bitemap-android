package com.bitemap.data

import app.cash.turbine.test
import com.bitemap.data.dto.RestaurantDto
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class RestaurantsRepositoryTest {

    private val service: RestaurantsService = mockk()
    private val cache: RestaurantsCache = mockk(relaxed = true)
    private val repository = RestaurantsRepositoryImpl(service, cache)

    @After
    fun tearDown() { clearAllMocks() }

    @Test
    fun `streamRestaurantDtos emits empty then fresh when cache empty and remote success`() = runTest {
        val remote = listOf(RestaurantDto("1","Remote","RDesc","r.png","10-20 min",4.8f))
        coEvery { cache.getCachedRestaurants() } returns emptyList()
        coEvery { service.getRestaurants() } returns remote

        repository.streamRestaurantDtos().test {
            assertTrue(awaitItem().isEmpty())
            assertEquals(remote, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { cache.getCachedRestaurants() }
        coVerify(exactly = 1) { service.getRestaurants() }
        coVerify(exactly = 1) { cache.cacheRestaurants(remote) }
    }

    @Test
    fun `streamRestaurantDtos emits cached then fresh when cache not empty and remote success`() = runTest {
        val cachedDtos = listOf(RestaurantDto("1","Cached","CDesc","c.png","15-25 min",4.1f))
        val remote = listOf(RestaurantDto("2","New","NDesc","n.png","20-30 min",4.6f))
        coEvery { cache.getCachedRestaurants() } returns cachedDtos
        coEvery { service.getRestaurants() } returns remote

        repository.streamRestaurantDtos().test {
            assertEquals(cachedDtos, awaitItem())
            assertEquals(remote, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        coVerify { cache.cacheRestaurants(remote) }
    }

    @Test
    fun `streamRestaurantDtos emits cached only when cache not empty and remote fails`() = runTest {
        val cachedDtos = listOf(RestaurantDto("1","Cached","CDesc","c.png","15-25 min",3.9f))
        coEvery { cache.getCachedRestaurants() } returns cachedDtos
        coEvery { service.getRestaurants() } throws RuntimeException("net")

        repository.streamRestaurantDtos().test {
            assertEquals(cachedDtos, awaitItem())
            awaitComplete() // error swallowed
        }
    }

    @Test
    fun `streamRestaurantDtos emits empty then throws when cache empty and remote fails`() = runTest {
        coEvery { cache.getCachedRestaurants() } returns emptyList()
        coEvery { service.getRestaurants() } throws RuntimeException("net")

        repository.streamRestaurantDtos().test {
            assertTrue(awaitItem().isEmpty())
            assertTrue(awaitError() is RuntimeException)
        }
    }
}
