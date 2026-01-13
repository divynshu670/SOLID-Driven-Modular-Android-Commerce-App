package com.example.foodhub.ui.presentation.screens


import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.foodhub.data.remote.NativeAdsDataSource
import com.example.foodhub.domain.models.PizzaDomain
import com.example.foodhub.ui.base.UiState
import com.example.foodhub.ui.presentation.components.NativeAdCard
import com.example.foodhub.ui.presentation.viewmodel.CartViewModel
import com.example.foodhub.ui.presentation.viewmodel.PizzaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PizzaMenuScreen(
    navController: NavHostController,
    cartViewModel: CartViewModel
) {
    val pizzaViewModel: PizzaViewModel = hiltViewModel()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Text(
                        text = data.visuals.message,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    ) { padding ->
        PizzaListContent(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            cartViewModel = cartViewModel,
            pizzaViewModel = pizzaViewModel,
            onShowSnackbar = { message ->
                coroutineScope.launch {
                    // Show snackbar indefinitely but auto-dismiss quickly (industry-standard ~1.5s)
                    val QUICK_MS = 1500L
                    // launch the snackbar display (suspends until dismissed)
                    launch {
                        snackbarHostState.showSnackbar(
                            message = message,
                            duration = SnackbarDuration.Indefinite
                        )
                    }
                    // schedule dismiss after QUICK_MS
                    launch {
                        kotlinx.coroutines.delay(QUICK_MS)
                        snackbarHostState.currentSnackbarData?.dismiss()
                    }
                }
            }
        )
    }
}

@Composable
fun PizzaListContent(
    modifier: Modifier = Modifier,
    cartViewModel: CartViewModel,
    pizzaViewModel: PizzaViewModel,
    onShowSnackbar: (String) -> Unit
) {
    val pizzasState by pizzaViewModel.pizzasState.collectAsState()
    val pizzas = (pizzasState as? UiState.Success)?.data ?: emptyList()
    val isLoading = pizzasState is UiState.Loading

    if (isLoading) {
        Box(modifier = modifier) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
        return
    }

    if (pizzas.isEmpty()) {
        Box(modifier = modifier) {
            Text(
                text = "No pizzas available",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        return
    }

    var query by remember { mutableStateOf("") }
    var sortOption by remember { mutableStateOf("None") }

    val filtered = remember(pizzas, query, sortOption) {
        pizzas
            .filter { it.name.contains(query, ignoreCase = true) }
            .let {
                when (sortOption) {
                    "Price: Low to High" -> it.sortedBy { p -> p.price }
                    "Price: High to Low" -> it.sortedByDescending { p -> p.price }
                    "Name: A-Z" -> it.sortedBy { p -> p.name }
                    else -> it
                }
            }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 16.dp,
            bottom = 24.dp
        )
    ) {

        item(span = { GridItemSpan(2) }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                Text(
                    text = "Sponsored",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(NativeAdsDataSource.getAds()) { ad ->
                        NativeAdCard(ad = ad) {
                            onShowSnackbar(ad.title)
                        }
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search pizza") },
                    modifier = Modifier.fillMaxWidth()
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val filters = listOf("All", "Name: A-Z", "Price: Low to High", "Price: High to Low")
                    items(filters) { f ->
                        val selected = if (f == "All") sortOption == "None" else sortOption == f

                        Card(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    sortOption = if (f == "All") "None" else f
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = f,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected)
                                        MaterialTheme.colorScheme.onPrimary
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Menu",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        items(filtered.size) { index ->
            val pizza = filtered[index]
            PizzaItem(
                pizza = pizza,
                onAddToCart = {
                    cartViewModel.addToCart(pizza)
                    onShowSnackbar("${pizza.name} added to cart!")
                },
                onClick = {}
            )
        }
    }
}

@Composable
fun PizzaItem(
    pizza: PizzaDomain,
    onAddToCart: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Image(
                painter = rememberAsyncImagePainter(pizza.imageUrl),
                contentDescription = pizza.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = pizza.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = pizza.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$${"%.2f".format(pizza.price)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                AddToCartButton(onClick = onAddToCart)
            }
        }
    }
}

@Composable
fun AddToCartButton(onClick: () -> Unit) {
    androidx.compose.material3.Button(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 6.dp, horizontal = 12.dp)
    ) {
        Text(
            text = "Add",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

