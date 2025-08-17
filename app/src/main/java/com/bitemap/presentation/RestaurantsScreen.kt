package com.bitemap.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Lifecycle.State
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import coil3.compose.AsyncImage
import com.bitemap.R
import com.bitemap.domain.Restaurant
import com.bitemap.ui.UiText
import com.bitemap.ui.theme.BiteMapTheme
import kotlinx.coroutines.awaitCancellation
import java.util.Locale
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text // restored import

@Composable
fun RestaurantsScreen(
    modifier: Modifier = Modifier,
    viewModel: RestaurantsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(State.STARTED) {
            viewModel.intent(RestaurantsViewModel.ViewIntent.Start)
            awaitCancellation()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) viewModel.intent(RestaurantsViewModel.ViewIntent.Stop)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    RestaurantsScreenContent(
        state = state,
        onToggleFavorite = { id, isFavorite ->
            viewModel.intent(RestaurantsViewModel.ViewIntent.ToggleFavorite(id, isFavorite))
        },
        onRetry = { viewModel.intent(RestaurantsViewModel.ViewIntent.Retry) },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantsScreenContent(
    state: RestaurantsViewModel.State,
    onToggleFavorite: (String, Boolean) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedRestaurantId by remember { mutableStateOf<String?>(null) }

    val currentRestaurant = when (state) {
        is RestaurantsViewModel.State.Success -> selectedRestaurantId?.let { id ->
            state.restaurants.find { it.id == id }
        }
        else -> null
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when (state) {
            is RestaurantsViewModel.State.Loading -> {
                CircularProgressIndicator()
            }

            is RestaurantsViewModel.State.Error -> {
                RestaurantsScreenError(
                    errorMessage = state.message.asString(),
                    onRetry = onRetry,
                    modifier = Modifier.padding(16.dp)
                )
            }

            is RestaurantsViewModel.State.Success -> {
                RestaurantList(
                    restaurants = state.restaurants,
                    onToggleFavorite = onToggleFavorite,
                    onRestaurantClick = { selectedRestaurantId = it.id }
                )
            }
        }

        if (currentRestaurant != null) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { selectedRestaurantId = null },
                sheetState = sheetState
            ) {
                RestaurantDetailSheet(
                    restaurant = currentRestaurant,
                    onToggleFavorite = onToggleFavorite,
                    modifier = Modifier.fillMaxHeight(0.85f)
                )
            }
        } else if (selectedRestaurantId != null && state is RestaurantsViewModel.State.Success) {
            // clear selection
            selectedRestaurantId = null
        }
    }
}

@Composable
private fun RestaurantList(
    restaurants: List<Restaurant>,
    onToggleFavorite: (String, Boolean) -> Unit,
    onRestaurantClick: (Restaurant) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.title_restaurants),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(restaurants, key = { it.id }) { restaurant ->
            RestaurantItem(
                restaurant = restaurant,
                onToggleFavorite = onToggleFavorite,
                onClick = { onRestaurantClick(restaurant) },
                modifier = Modifier.animateItem()
            )
        }
    }
}

@Composable
private fun RestaurantItem(
    restaurant: Restaurant,
    onToggleFavorite: (String, Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        onClick = onClick
    ) {
        Box {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                ) {
                    AsyncImage(
                        model = restaurant.imageUrl,
                        contentDescription = restaurant.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(R.drawable.placeholder_image),
                        error = painterResource(R.drawable.placeholder_image)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.4f),
                                        Color.Transparent
                                    ),
                                    startY = 0f,
                                    endY = 150f
                                )
                            )
                    )
                }

                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = restaurant.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = restaurant.description,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Color.Gray
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f", restaurant.rating),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                        Text(
                            text = " • ${restaurant.estimateDeliveryTime}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                }
            }
            IconButton(
                onClick = { onToggleFavorite(restaurant.id, !restaurant.isFavorite) },
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(
                    imageVector = if (restaurant.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (restaurant.isFavorite) Color.Red else Color.White
                )
            }
        }
    }
}

@Composable
fun RestaurantsScreenError(
    errorMessage: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = errorMessage,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onRetry
        ) {
            Text(text = stringResource(R.string.action_retry))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RestaurantsScreenSuccessPreview() {
    val restaurants = listOf(
        Restaurant(
            id = "1",
            name = "Pizza Palace",
            description = "The best pizza in town, made with fresh ingredients.",
            imageUrl = "",
            isFavorite = true,
            rating = 9.2f,
            estimateDeliveryTime = "25-35"
        ),
        Restaurant(
            id = "2",
            name = "Burger Barn",
            description = "Juicy burgers and crispy fries.",
            imageUrl = "",
            isFavorite = false,
            rating = 8.5f,
            estimateDeliveryTime = "20-30"
        ),
        Restaurant(
            id = "3",
            name = "Sushi Station",
            description = "Fresh and delicious sushi.",
            imageUrl = "",
            isFavorite = true,
            rating = 9.5f,
            estimateDeliveryTime = "30-40"
        )
    )
    BiteMapTheme {
        RestaurantsScreenContent(
            state = RestaurantsViewModel.State.Success(restaurants),
            onToggleFavorite = { _, _ -> },
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RestaurantsScreenLoadingPreview() {
    BiteMapTheme {
        RestaurantsScreenContent(
            state = RestaurantsViewModel.State.Loading,
            onToggleFavorite = { _, _ -> },
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RestaurantsScreenErrorPreview() {
    BiteMapTheme {
        RestaurantsScreenContent(
            state = RestaurantsViewModel.State.Error(
                message = UiText.StringResource(R.string.error_no_network)
            ),
            onToggleFavorite = { _, _ -> },
            onRetry = {}
        )
    }
}