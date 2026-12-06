package com.example.fitnessapp.domain.repository

import com.example.fitnessapp.domain.model.NewRoutineItem
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.RoutineItem

interface RoutineRepository {
    suspend fun getRoutineItems(dayOfWeek: Int? = null): Outcome<List<RoutineItem>>
    suspend fun createRoutineItem(item: NewRoutineItem): Outcome<RoutineItem>
    suspend fun updateRoutineItem(id: Long, item: NewRoutineItem): Outcome<RoutineItem>
    suspend fun deleteRoutineItem(id: Long): Outcome<Unit>
}
