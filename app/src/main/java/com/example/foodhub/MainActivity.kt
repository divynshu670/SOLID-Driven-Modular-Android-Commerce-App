package com.example.foodhub

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.foodhub.data.local.StripeKeys
import com.example.foodhub.ui.navigation.PizzaAppNavigation
import com.example.foodhub.ui.theme.PizzaAppTheme
import com.google.firebase.FirebaseApp
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    lateinit var paymentSheet: PaymentSheet

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)

        // Initialize Stripe SDK with publishable key before composing UI
        try {
            PaymentConfiguration.init(this, StripeKeys.PUBLISHABLE_KEY)
        } catch (e: Exception) {
            Log.e("StripeInit", "Failed to init PaymentConfiguration", e)
        }

        paymentSheet = PaymentSheet(this) { result ->
            PaymentSheetHolder.callback?.invoke(result)
        }

        setContent {
            PizzaAppTheme {
                PizzaAppNavigation(paymentSheet)
            }
        }
    }
}