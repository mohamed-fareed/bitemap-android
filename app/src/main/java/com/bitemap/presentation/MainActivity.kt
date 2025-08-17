package com.bitemap.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.bitemap.domain.Restaurant
import com.bitemap.ui.theme.BiteMapTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BiteMapTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RestaurantsScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MainActivityPreview() {
    val sample = listOf(
        Restaurant(
            id = "1",
            name = "Preview Pizza",
            description = "Tasty preview pizza description",
            imageUrl = "",
            estimateDeliveryTime = "25-35",
            rating = 4.7f,
            isFavorite = true
        ),
        Restaurant(
            id = "2",
            name = "Preview Burger",
            description = "Juicy burgers in preview",
            imageUrl = "",
            estimateDeliveryTime = "20-30",
            rating = 4.3f,
            isFavorite = false
        )
    )
    BiteMapTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            RestaurantsScreenContent(
                state = RestaurantsViewModel.State.Success(sample),
                onToggleFavorite = { _, _ -> },
                onRetry = {},
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
