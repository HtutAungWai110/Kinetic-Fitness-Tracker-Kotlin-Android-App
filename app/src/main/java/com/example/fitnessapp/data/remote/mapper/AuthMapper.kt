package com.example.fitnessapp.data.remote.mapper

import com.example.fitnessapp.data.remote.dto.AuthResponseDto
import com.example.fitnessapp.data.remote.dto.RegisterResponseDto
import com.example.fitnessapp.data.remote.dto.UserDto
import com.example.fitnessapp.domain.model.AuthSession
import com.example.fitnessapp.domain.model.Registration
import com.example.fitnessapp.domain.model.User

internal fun UserDto.toDomain(): User = User(
    id = id,
    name = name,
    email = email,
    avatarUrl = avatar,
    emailVerified = emailVerified,
)

internal fun AuthResponseDto.toDomain(): AuthSession = AuthSession(
    user = user.toDomain(),
    token = token,
)

internal fun RegisterResponseDto.toDomain(): Registration = Registration(
    user = user.toDomain(),
    message = message,
)
