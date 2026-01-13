package com.example.pizzaadsdk.data.repository

import com.example.pizzaadsdk.data.source.RemoteAdSource
import com.example.pizzaadsdk.domain.repository.AdRepository

class AdRepositoryImpl(
    private val remoteSource: RemoteAdSource
) : AdRepository {

    override suspend fun fetchAdImages() =
        remoteSource.loadAds()
}
