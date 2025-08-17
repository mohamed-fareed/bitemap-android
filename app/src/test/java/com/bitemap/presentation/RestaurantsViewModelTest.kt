package com.bitemap.presentation

import com.bitemap.R
import com.bitemap.domain.GetRestaurantsUseCase
import com.bitemap.domain.Restaurant
import com.bitemap.domain.SetRestaurantFavoriteUseCase
import com.bitemap.presentation.RestaurantsViewModel.State
import com.bitemap.presentation.RestaurantsViewModel.ViewIntent
import com.bitemap.ui.UiText
import io.mockk.MockKAnnotations
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.just
import io.mockk.runs
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class RestaurantsViewModelTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    @MockK(relaxed = true)
    lateinit var setFavorite: SetRestaurantFavoriteUseCase

    @MockK
    lateinit var getRestaurants: GetRestaurantsUseCase

    @Before
    fun setup() {
        MockKAnnotations.init(this)
    }

    private fun buildViewModel(): RestaurantsViewModel =
        RestaurantsViewModel(getRestaurants, setFavorite)

    @Test
    fun `start emits Loading then Success on first list`() = runTest {
        val shared = MutableSharedFlow<List<Restaurant>>()
        every { getRestaurants() } returns shared
        val viewModel = buildViewModel()

        viewModel.intent(ViewIntent.Start)

        advanceUntilIdle()
        assertTrue(viewModel.state.value is State.Loading)

        val list = listOf(Restaurant("1", "Name", "Desc", "img", "10-20", 4.5f, false))
        shared.emit(list)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state is State.Success)
        state as State.Success
        assertEquals(list, state.restaurants)
        verify(exactly = 1) { getRestaurants() }
        confirmVerified(getRestaurants)
    }

    @Test
    fun `start is idempotent while collecting`() = runTest {
        val shared = MutableSharedFlow<List<Restaurant>>()
        every { getRestaurants() } returns shared
        val viewmodel = buildViewModel()

        viewmodel.intent(ViewIntent.Start)
        advanceUntilIdle()
        viewmodel.intent(ViewIntent.Start)
        shared.emit(emptyList())
        advanceUntilIdle()
        verify(exactly = 1) { getRestaurants() }
    }

    @Test
    fun `retry forces Loading even after Success`() = runTest {
        val shared = MutableSharedFlow<List<Restaurant>>()
        every { getRestaurants() } returns shared
        val viewmodel = buildViewModel()

        viewmodel.intent(ViewIntent.Start)
        advanceUntilIdle()
        shared.emit(listOf(Restaurant("1", "A", "", "", "", 3.0f, false)))
        advanceUntilIdle()
        assertTrue(viewmodel.state.value is State.Success)

        viewmodel.intent(ViewIntent.Retry)
        advanceUntilIdle()
        assertTrue(viewmodel.state.value is State.Loading)
    }

    @Test
    fun `toggleFavorite updates state immediately and calls usecase`() = runTest {
        val shared = MutableSharedFlow<List<Restaurant>>()
        every { getRestaurants() } returns shared
        every { setFavorite(any(), any()) } just runs
        val viewmodel = buildViewModel()

        viewmodel.intent(ViewIntent.Start)
        advanceUntilIdle()
        val initial = listOf(
            Restaurant("1", "A", "", "", "", 3.0f, false),
            Restaurant("2", "B", "", "", "", 4.0f, false)
        )
        shared.emit(initial)
        advanceUntilIdle()
        assertTrue(viewmodel.state.value is State.Success)

        viewmodel.intent(ViewIntent.ToggleFavorite("2", true))
        advanceUntilIdle()
        val updated = viewmodel.state.value as State.Success
        val target = updated.restaurants.first { it.id == "2" }
        assertTrue(
            "Expected favorite true but was false. Restaurants: ${updated.restaurants}",
            target.isFavorite
        )
        verify { setFavorite("2", true) }
    }

    @Test
    fun `stop cancels collection - further emissions ignored`() = runTest {
        val shared = MutableSharedFlow<List<Restaurant>>()
        every { getRestaurants() } returns shared
        val viewmodel = buildViewModel()

        viewmodel.intent(ViewIntent.Start)
        advanceUntilIdle()
        val first = listOf(Restaurant("1", "A", "", "", "", 3.0f, false))
        shared.emit(first)
        advanceUntilIdle()
        assertEquals(first, (viewmodel.state.value as State.Success).restaurants)

        viewmodel.intent(ViewIntent.Stop)
        advanceUntilIdle()
        val second = listOf(Restaurant("1", "A", "", "", "", 3.0f, true))
        shared.emit(second)
        advanceUntilIdle()

        assertEquals(first, (viewmodel.state.value as State.Success).restaurants)
    }

    @Test
    fun `io exception maps to no network error`() = runTest {
        every { getRestaurants() } returns flow { throw IOException("broken pipe") }
        val viewmodel = buildViewModel()

        viewmodel.intent(ViewIntent.Start)
        advanceUntilIdle()

        val state = viewmodel.state.value
        assertTrue(state is State.Error)

        state as State.Error
        assertTrue(state.message is UiText.StringResource)

        state.message as UiText.StringResource
        assertEquals(R.string.error_no_network, (state.message as UiText.StringResource).resId)
    }

    @Test
    fun `http 401 maps to unauthorized`() = runTest {
        val errorResponse: Response<Any> =
            Response.error(401, "".toResponseBody("text/plain".toMediaTypeOrNull()))
        val httpEx = HttpException(errorResponse)

        every { getRestaurants() } returns flow { throw httpEx }

        val viewmodel = buildViewModel()
        viewmodel.intent(ViewIntent.Start)
        advanceUntilIdle()

        val state = viewmodel.state.value as State.Error
        val msg = state.message as UiText.StringResource
        assertEquals(R.string.error_unauthorized, msg.resId)
    }

    @Test
    fun `generic exception with message maps to dynamic string`() = runTest {
        every { getRestaurants() } returns flow { throw IllegalStateException("Boom") }

        val viewmodel = buildViewModel()
        viewmodel.intent(ViewIntent.Start)
        advanceUntilIdle()

        val state = viewmodel.state.value as State.Error
        assertTrue(state.message is UiText.DynamicString)

        val msg = state.message as UiText.DynamicString
        assertEquals("Boom", msg.value)
    }
}
