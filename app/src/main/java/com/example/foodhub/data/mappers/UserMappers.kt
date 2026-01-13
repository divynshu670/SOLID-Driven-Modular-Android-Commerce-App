package com.example.foodhub.data.mappers

import com.example.foodhub.data.remote.User
import com.example.foodhub.domain.models.UserDomain

object UserMappers {
    fun User.toDomain(): UserDomain = UserDomain(
        uid = uid,
        name = name,
        email = email,
        address = address
    )

    fun UserDomain.toRemote(): User = User(
        uid = uid,
        name = name,
        email = email,
        address = address
    )
}
