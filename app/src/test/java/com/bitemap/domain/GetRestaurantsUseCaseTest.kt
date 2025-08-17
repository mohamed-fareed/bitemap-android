package com.bitemap.domain

import app.cash.turbine.test
import com.bitemap.data.RestaurantsRepository
import com.bitemap.data.dto.RestaurantDto
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetRestaurantsUseCaseTest {

    @Test
    fun `invoke returns mapped restaurants with isFavorite false when not favored`() = runTest {
        val repo = mockk<RestaurantsRepository>()
        val dtos = MutableSharedFlow<List<RestaurantDto>>()
        val favorites = MutableSharedFlow<Set<String>>()
        every { repo.streamRestaurantDtos() } returns dtos
        every { repo.observeFavoriteIds() } returns favorites
        val useCase = GetRestaurantsUseCase(repo)

        useCase().test {
            dtos.emit(listOf(RestaurantDto("1", "R1", "Desc1", "img1.png", "10-15 min", 4.5f)))
            favorites.emit(emptySet())
            val list = awaitItem()
            assertEquals(1, list.size)
            val r = list[0]
            assertEquals("1", r.id)
            assertEquals("R1", r.name)
            assertEquals("Desc1", r.description)
            assertEquals("img1.png", r.imageUrl)
            assertEquals("10-15 min", r.estimateDeliveryTime)
            assertEquals(4.5f, r.rating)
            assertTrue(!r.isFavorite)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `invoke updates isFavorite when favorites flow emits`() = runTest {
        val repo = mockk<RestaurantsRepository>()
        val dtos = MutableSharedFlow<List<RestaurantDto>>()
        val favorites = MutableSharedFlow<Set<String>>()
        every { repo.streamRestaurantDtos() } returns dtos
        every { repo.observeFavoriteIds() } returns favorites
        val useCase = GetRestaurantsUseCase(repo)

        useCase().test {
            dtos.emit(
                listOf(
                    RestaurantDto("1", "R1", "D1", "i1.png", "10-15 min", 4.0f),
                    RestaurantDto("2", "R2", "D2", "i2.png", "20-30 min", 4.7f)
                )
            )
            favorites.emit(emptySet())
            val initial = awaitItem()
            assertTrue(initial.none { it.isFavorite })
            favorites.emit(setOf("2"))
            val updated = awaitItem()
            assertTrue(updated.first { it.id == "2" }.isFavorite)
            assertTrue(!updated.first { it.id == "1" }.isFavorite)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `invoke propagates upstream error`() = runTest {
        val repo = mockk<RestaurantsRepository>()
        every { repo.streamRestaurantDtos() } returns flow { throw RuntimeException("boom") }
        every { repo.observeFavoriteIds() } returns flow { emit(emptySet<String>()) }
        val useCase = GetRestaurantsUseCase(repo)

        useCase().test {
            val err = awaitError()
            assertTrue(err is RuntimeException)
        }
    }
}
