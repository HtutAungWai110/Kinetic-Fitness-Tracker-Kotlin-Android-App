package com.example.fitnessapp.data.remote.mapper

import com.example.fitnessapp.data.remote.dto.AuthResponseDto
import com.example.fitnessapp.data.remote.dto.ProfileDto
import com.example.fitnessapp.data.remote.dto.RegisterResponseDto
import com.example.fitnessapp.data.remote.dto.UserDto
import com.example.fitnessapp.domain.model.AuthSession
import com.example.fitnessapp.domain.model.HeightUnit
import com.example.fitnessapp.domain.model.Registration
import com.example.fitnessapp.domain.model.User
import com.example.fitnessapp.domain.model.UserProfile

internal fun UserDto.toDomain(): User = User(
    id = id,
    name = name,
    email = email,
    avatarUrl = avatar,
    emailVerified = emailVerified,
    profile = profile?.toDomain(),
)

internal fun ProfileDto.toDomain(): UserProfile = UserProfile(
    dateOfBirth = dateOfBirth,
    age = age,
    height = height,
    heightUnit = HeightUnit.fromWire(heightUnit),
    weight = weight,
)

internal fun AuthResponseDto.toDomain(): AuthSession = AuthSession(
    user = user.toDomain(),
    token = token,
)

internal fun RegisterResponseDto.toDomain(): Registration = Registration(
    user = user.toDomain(),
    message = message,
)
