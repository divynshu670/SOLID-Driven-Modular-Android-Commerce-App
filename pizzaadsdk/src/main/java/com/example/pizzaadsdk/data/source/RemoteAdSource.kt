package com.example.pizzaadsdk.data.source

import com.example.pizzaadsdk.domain.model.AdImage
import kotlinx.coroutines.delay

class RemoteAdSource {

    suspend fun loadAds(): List<AdImage> {
        delay(500) // simulate network

        return listOf(
            AdImage("1", "https://ik.imagekit.io/prexmq5fl/Image1.jpg"),
            AdImage("2", "https://ik.imagekit.io/prexmq5fl/image2.jpg"),
            AdImage("3", "https://ik.imagekit.io/prexmq5fl/image3.jpg"),

        )
    }
}
