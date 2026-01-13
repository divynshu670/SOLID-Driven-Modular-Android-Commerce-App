package com.example.foodhub

import com.stripe.android.paymentsheet.PaymentSheetResult

object PaymentSheetHolder {
    var callback: ((PaymentSheetResult) -> Unit)? = null
}
