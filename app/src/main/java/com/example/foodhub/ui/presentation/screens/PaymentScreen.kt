package com.example.foodhub.ui.presentation.screens

import android.widget.Toast
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.ComponentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.foodhub.PaymentSheetHolder
import com.example.foodhub.ui.presentation.viewmodel.PaymentViewModel
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    paymentSheet: PaymentSheet,
    navToOrderConfirmation: () -> Unit,
    totalPrice: Double,
    viewModel: PaymentViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val isProcessing = remember { mutableStateOf(false) }
    val stripeInitialized = remember { mutableStateOf(true) }

    val paymentSheetCallback: (PaymentSheetResult) -> Unit = remember {
        { result ->
            when (result) {
                is PaymentSheetResult.Completed -> {
                    isProcessing.value = false
                    navToOrderConfirmation()
                    Toast.makeText(context, "Payment successful", Toast.LENGTH_SHORT).show()
                }
                is PaymentSheetResult.Canceled -> {
                    isProcessing.value = false
                    Toast.makeText(context, "Payment canceled", Toast.LENGTH_SHORT).show()
                }
                is PaymentSheetResult.Failed -> {
                    isProcessing.value = false
                    Toast.makeText(
                        context,
                        "Payment failed: ${result.error.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    DisposableEffect(Unit) {
        PaymentSheetHolder.callback = paymentSheetCallback
        onDispose { PaymentSheetHolder.callback = null }
    }

    Scaffold(
        topBar = {
            com.example.foodhub.ui.presentation.components.AppTopBar(
                title = "Checkout"
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            /** Order Summary */
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Total Amount",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )

                    Text(
                        text = "$${"%.2f".format(totalPrice)}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            /** Primary Action */
            Button(
                onClick = {
                    if (!isProcessing.value) {
                        isProcessing.value = true
                        scope.launch {
                            viewModel.createPaymentIntent(
                                (totalPrice * 100).toInt()
                            ) { clientSecret ->
                                if (clientSecret.isNullOrBlank()) {
                                    isProcessing.value = false
                                    Toast.makeText(
                                        context,
                                        "Invalid payment client secret",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@createPaymentIntent
                                }

                                paymentSheet.presentWithPaymentIntent(
                                    clientSecret,
                                    PaymentSheet.Configuration(
                                        merchantDisplayName = "Pizza Shop"
                                    )
                                )
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !isProcessing.value,
                shape = MaterialTheme.shapes.medium
            ) {
                if (isProcessing.value) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = "Pay",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
