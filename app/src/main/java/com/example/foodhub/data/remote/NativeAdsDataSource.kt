package com.example.foodhub.data.remote

import com.example.foodhub.domain.models.NativeAd

/**
 * Mock native ads data source
 * These ads will be displayed every 4th item in the pizza grid
 */
object NativeAdsDataSource {
    
    fun getAds(): List<NativeAd> = listOf(
        NativeAd(
            id = "ad_1",
            title = "Upgrade to Premium",
            description = "Get extra mozzarella ",
            sponsorName = "Sponsored by CheeseCo",
            backgroundColor = "#FFFBEB",
            iconEmoji = "🧀"
        ),
        NativeAd(
            id = "ad_2",
            title = "Free Delivery ",
            description = "Use code: FIRST50 for 50% off",
            sponsorName = "Sponsored by DeliveryPartner",
            backgroundColor = "#F0FDF4",
            iconEmoji = "🚚"
        ),
        NativeAd(
            id = "ad_3",
            title = "Join Our  Program",
            description = "Earn points ",
            sponsorName = "Sponsored by PizzaHub",
            backgroundColor = "#EFF6FF",
            iconEmoji = "⭐"
        ),
        NativeAd(
            id = "ad_4",
            title = "Order Party Combos",
            description = "Save up to 40% ",
            sponsorName = "Sponsored by FoodHub",
            backgroundColor = "#FCE7F3",
            iconEmoji = "🎉"
        ),
        NativeAd(
            id = "ad_5",
            title = "Hot & Fresh Guarantee",
            description = "30-minute delivery",
            sponsorName = "Sponsored by Delivery Express",
            backgroundColor = "#FEF2F2",
            iconEmoji = "🔥"
        )
    )
}
