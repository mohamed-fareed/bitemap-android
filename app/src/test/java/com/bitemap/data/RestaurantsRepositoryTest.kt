package com.bitemap.data

import app.cash.turbine.test
import com.bitemap.data.dto.RestaurantDto
import com.bitemap.domain.Restaurant
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RestaurantsRepositoryTest {

    private val service: RestaurantsService = mockk()
    private val cache: RestaurantsCache = mockk(relaxed = true)
    private val repository = RestaurantsRepositoryImpl(service, cache)

    @After
    fun tearDown() { clearAllMocks() }

    @Test
    fun `getRestaurants emits empty then fresh when cache empty and remote success`() = runTest {
        val remote = listOf(RestaurantDto("1","Remote","RDesc","r.png"))
        coEvery { cache.getCachedRestaurants() } returns emptyList()
        coEvery { service.getRestaurants() } returns remote

        repository.getRestaurants().test {
            assertTrue(awaitItem().isEmpty())
            assertEquals(remote.map { it.toDomain() }, awaitItem())
            awaitComplete()
        }

        coVerify(exactly = 1) { cache.getCachedRestaurants() }
        coVerify(exactly = 1) { service.getRestaurants() }
        coVerify(exactly = 1) { cache.cacheRestaurants(remote) }
    }

    @Test
    fun `getRestaurants emits cached then fresh when cache not empty and remote success`() = runTest {
        val cachedDtos = listOf(RestaurantDto("1","Cached","CDesc","c.png"))
        val remote = listOf(RestaurantDto("2","New","NDesc","n.png"))
        coEvery { cache.getCachedRestaurants() } returns cachedDtos
        coEvery { service.getRestaurants() } returns remote

        repository.getRestaurants().test {
            assertEquals(cachedDtos.map { it.toDomain() }, awaitItem())
            assertEquals(remote.map { it.toDomain() }, awaitItem())
            awaitComplete()
        }

        coVerify { cache.cacheRestaurants(remote) }
    }

    @Test
    fun `getRestaurants emits cached only when cache not empty and remote fails`() = runTest {
        val cachedDtos = listOf(RestaurantDto("1","Cached","CDesc","c.png"))
        coEvery { cache.getCachedRestaurants() } returns cachedDtos
        coEvery { service.getRestaurants() } throws RuntimeException("net")

        repository.getRestaurants().test {
            assertEquals(cachedDtos.map { it.toDomain() }, awaitItem())
            awaitComplete() // error swallowed
        }
    }

    @Test
    fun `getRestaurants emits empty then throws when cache empty and remote fails`() = runTest {
        coEvery { cache.getCachedRestaurants() } returns emptyList()
        coEvery { service.getRestaurants() } throws RuntimeException("net")

        repository.getRestaurants().test {
            assertTrue(awaitItem().isEmpty())
            val err = awaitError()
            assertTrue(err is RuntimeException)
        }
    }
}

private fun RestaurantDto.toDomain() = Restaurant(id,name,shortDescription,imageUrl)
