package com.example.foodhub.data.mappers

import com.example.foodhub.data.local.PizzaEntity
import com.example.foodhub.data.remote.Pizza
import com.example.foodhub.domain.models.PizzaDomain

object PizzaMappers {
    fun Pizza.toDomain(): PizzaDomain = PizzaDomain(
        id = id,
        name = name,
        description = description,
        price = price,
        imageUrl = imageUrl
    )

    fun PizzaDomain.toRemote(): Pizza = Pizza(
        id = id,
        name = name,
        description = description,
        price = price,
        imageUrl = imageUrl
    )

    fun Pizza.toEntity(): PizzaEntity = PizzaEntity(
        id = id,
        name = name,
        description = description,
        price = price,
        imageUrl = imageUrl
    )

    fun PizzaEntity.toDomain(): PizzaDomain = PizzaDomain(
        id = id,
        name = name,
        description = description,
        price = price,
        imageUrl = imageUrl
    )
}
