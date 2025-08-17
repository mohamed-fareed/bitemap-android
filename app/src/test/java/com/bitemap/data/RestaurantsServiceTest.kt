package com.bitemap.data

import com.bitemap.data.api.RestaurantsApi
import com.bitemap.data.dto.RestaurantDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RestaurantsServiceTest {

    private val api: RestaurantsApi = mockk()

    @Test
    fun `getRestaurants returns api list when api succeeds`() = runTest {
        val expected = listOf(RestaurantDto("1", "A", "desc", "img", "10-20 min", 4.2f))
        coEvery { api.getRestaurants() } returns expected
        val service = RestaurantsServiceImpl(api)
        val result = service.getRestaurants()
        assertEquals(expected, result)
    }
}
