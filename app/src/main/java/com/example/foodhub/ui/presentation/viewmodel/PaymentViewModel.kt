package com.example.foodhub.ui.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.foodhub.data.local.StripeKeys
import com.example.foodhub.data.remote.StripeApiService
import com.example.foodhub.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val stripeService: StripeApiService
) : BaseViewModel() {

    fun createPaymentIntent(
        amountInCents: Int,
        onSuccess: (String?) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = stripeService.createPaymentIntent(
                    amount = amountInCents.toString(),
                    currency = "usd",
                    paymentMethodTypes = "card",
                    authHeader = "Bearer ${StripeKeys.SECRET_KEY}"
                )

                withContext(Dispatchers.Main) {
                    // Use clientSecret from the response
                    onSuccess(response.clientSecret)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Optionally handle error callback
                withContext(Dispatchers.Main) {
                    onSuccess(null)
                }
            }
        }
    }
}