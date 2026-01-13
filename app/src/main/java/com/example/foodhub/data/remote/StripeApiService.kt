package com.example.foodhub.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.POST

interface StripeApiService {
    @FormUrlEncoded
    @POST("payment_intents")
    suspend fun createPaymentIntent(
        @Field("amount") amount: String,  // Fixed: Use @Field instead of @SafeParcelable.Field
        @Field("currency") currency: String,
        @Field("payment_method_types[]") paymentMethodTypes: String,
        @Header("Authorization") authHeader: String
    ): CreatePaymentIntentResponse
}

data class CreatePaymentIntentResponse(
    val id: String,
    @SerializedName("client_secret")
    val clientSecret: String
)