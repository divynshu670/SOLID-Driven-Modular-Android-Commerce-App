package com.example.foodhub.ui.presentation.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.foodhub.ui.presentation.components.AppTopBar
import com.example.foodhub.ui.presentation.viewmodel.CartViewModel
import com.example.pizzaadsdk.AdPopupSdk


sealed class HomeDestination(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Pizza : HomeDestination("pizza", "Menu", Icons.Default.LocalPizza)
    object Profile : HomeDestination("profile", "Profile", Icons.Default.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    onLogout: () -> Unit,
    cartViewModel: CartViewModel
) {
    var currentDestination by rememberSaveable {
        mutableStateOf(HomeDestination.Pizza.route)
    }

    Scaffold(
        topBar = {
            AppTopBar(title = "FoodHub") {
                if (currentDestination == HomeDestination.Pizza.route) {
                    IconButton(
                        onClick = { navController.navigate("cart") },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Filled.ShoppingCart,
                            contentDescription = "Cart"
                        )
                    }
                }
            }
        },
        bottomBar = {
            BottomAppBar(
                modifier = Modifier.height(64.dp)
            ) {
                listOf(
                    HomeDestination.Pizza,
                    HomeDestination.Profile
                ).forEach { destination ->
                    NavigationBarItem(
                        icon = {
                            Icon(
                                destination.icon,
                                contentDescription = destination.title
                            )
                        },
                        label = {
                            Text(
                                text = destination.title,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        selected = currentDestination == destination.route,
                        onClick = {
                            currentDestination = destination.route
                        }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when (currentDestination) {
                HomeDestination.Pizza.route -> PizzaMenuScreen(
                    navController = navController,
                    cartViewModel = cartViewModel
                )

                HomeDestination.Profile.route -> ProfileScreen(
                    onLogout = onLogout
                )
            }

            AdPopupSdk.Show()
        }
    }
}
