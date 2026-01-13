package com.example.foodhub.ui.navigation

import com.stripe.android.paymentsheet.PaymentSheet

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.foodhub.ui.presentation.screens.CartScreen
import com.example.foodhub.ui.presentation.screens.HomeScreen
import com.example.foodhub.ui.presentation.screens.LoginScreen

import com.example.foodhub.ui.presentation.screens.OrderConfirmationScreen
import com.example.foodhub.ui.presentation.screens.PaymentScreen
import com.example.foodhub.ui.presentation.screens.ProfileScreen
import com.example.foodhub.ui.presentation.screens.SignupScreen
import com.example.foodhub.ui.presentation.viewmodel.AuthViewModel
import com.example.foodhub.ui.presentation.viewmodel.CartViewModel

@Composable
fun PizzaAppNavigation(
    paymentSheet: PaymentSheet,
    authViewModel: AuthViewModel? = null,
    cartViewModel: CartViewModel? = null
) {
    val authViewModelLocal: AuthViewModel = authViewModel ?: hiltViewModel()
    val cartViewModelLocal: CartViewModel = cartViewModel ?: hiltViewModel()
    val navController = rememberNavController()
    val currentUser by authViewModelLocal.currentUser.collectAsStateWithLifecycle()
    val isUserInitialized by authViewModelLocal.isUserInitialized.collectAsStateWithLifecycle()

    LaunchedEffect(isUserInitialized, currentUser) {
        // After initial user load completes, navigate to the correct screen
        if (isUserInitialized) {
            if (currentUser == null) {
                navController.navigate("login") {
                    popUpTo(navController.graph.startDestinationId) {
                        inclusive = true
                    }
                }
            } else {
                navController.navigate("home") {
                    popUpTo(navController.graph.startDestinationId) {
                        inclusive = true
                    }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (!isUserInitialized) "splash" else if (currentUser != null) "home" else "login"
    ) {

        composable("splash") {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        composable("login") {
            LoginScreen(
                onLoginSuccess = { navController.navigate("home") },
                onNavigateToSignup = { navController.navigate("signup") }
            )
        }

        composable("signup") {
            SignupScreen(
                onSignupSuccess = { navController.navigate("home") },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable("home") {
            HomeScreen(
                navController = navController,
                onLogout = {
                        authViewModelLocal.signOut()
                        cartViewModelLocal.clearCart()
                    navController.navigate("login") { popUpTo(0) }
                },
                    cartViewModel = cartViewModelLocal
            )
        }

        composable("cart") {
            CartScreen(
                onProceedToPayment = { totalPrice ->
                    navController.navigate("payment/${"%.2f".format(totalPrice)}")
                },
                cartViewModel = cartViewModelLocal,
                // OfferWall removed: leave defaults for offer navigation
            )
        }

        composable(
            "payment/{totalPrice}",
            arguments = listOf(navArgument("totalPrice") { type = NavType.StringType })
        ) { backStackEntry ->
            PaymentScreen(
                paymentSheet = paymentSheet,
                navToOrderConfirmation = {
                    navController.navigate("orderConfirmation") {
                        popUpTo("home") { inclusive = false }
                    }
                },
                totalPrice = backStackEntry.arguments?.getString("totalPrice")?.toDoubleOrNull() ?: 0.0
            )
        }

        composable("pizzaDetail/{pizzaId}") { backStackEntry ->
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text("Pizza Detail: ${backStackEntry.arguments?.getString("pizzaId")}")
            }
        }

        composable("orderConfirmation") {
            OrderConfirmationScreen {
                navController.navigate("home") { popUpTo(0) }
            }
        }

        composable("profile") {
            ProfileScreen(
                onLogout = {
                    authViewModelLocal.signOut()
                        cartViewModelLocal.clearCart()
                    navController.navigate("login") { popUpTo(0) }
                },
                // OfferWall navigation removed
            )
        }
    }
}