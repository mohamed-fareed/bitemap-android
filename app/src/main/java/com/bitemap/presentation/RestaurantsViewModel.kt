package com.bitemap.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bitemap.R
import com.bitemap.domain.GetRestaurantsUseCase
import com.bitemap.domain.Restaurant
import com.bitemap.domain.SetRestaurantFavoriteUseCase
import com.bitemap.ui.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class RestaurantsViewModel @Inject constructor(
    private val getRestaurants: GetRestaurantsUseCase,
    private val setRestaurantFavorite: SetRestaurantFavoriteUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<State>(State.Loading)
    val state: StateFlow<State> = _state.asStateFlow()

    private var loadJob: Job? = null

    fun intent(intent: ViewIntent) {
        when (intent) {
            ViewIntent.Start -> start()
            ViewIntent.Stop -> stop()
            ViewIntent.Retry -> retry()
            is ViewIntent.ToggleFavorite -> toggleFavorite(intent.restaurantId, intent.isFavorite)
        }
    }

    private fun start() {
        if (loadJob != null) return // already collecting
        collectRestaurants()
    }

    private fun retry() {
        loadJob?.cancel()
        loadJob = null
        collectRestaurants(force = true)
    }

    private fun stop() {
        loadJob?.cancel()
        loadJob = null
    }

    private fun toggleFavorite(id: String, isFavorite: Boolean) {
        // Local update so UI updates immediately
        val current = _state.value
        if (current is State.Success) {
            _state.value = current.copy(
                restaurants = current.restaurants.map { restaurant ->
                    if (restaurant.id == id) restaurant.copy(isFavorite = isFavorite) else restaurant
                }
            )
        }
        // Persist change
        viewModelScope.launch { setRestaurantFavorite(id, isFavorite) }
    }

    private fun collectRestaurants(force: Boolean = false) {
        loadJob = viewModelScope.launch {
            getRestaurants()
                .onStart { if (force || _state.value !is State.Success) _state.value = State.Loading }
                .catch { e -> _state.value = State.Error(mapError(e)) }
                .collect { list -> _state.value = State.Success(list) }
        }
    }

    private fun mapError(e: Throwable): UiText {
        return when (e) {
            is IOException -> UiText.StringResource(R.string.error_no_network)
            is HttpException -> {
                when (e.code()) {
                    401, 403 -> UiText.StringResource(R.string.error_unauthorized)
                    else -> UiText.StringResource(R.string.error_unknown)
                }
            }
            else -> e.message?.let { UiText.DynamicString(it) }
                ?: UiText.StringResource(R.string.error_unknown)
        }
    }

    sealed class State {
        data object Loading : State()
        data class Success(val restaurants: List<Restaurant>) : State()
        data class Error(val message: UiText) : State()
    }

    sealed class ViewIntent {
        data object Start : ViewIntent()
        data object Stop : ViewIntent()
        data object Retry : ViewIntent()
        data class ToggleFavorite(val restaurantId: String, val isFavorite: Boolean) : ViewIntent()
    }
}
