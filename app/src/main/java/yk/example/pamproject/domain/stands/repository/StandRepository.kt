package yk.example.pamproject.domain.stands.repository

import yk.example.pamproject.domain.stands.model.Stand

interface StandRepository {
    suspend fun getStands(): Result<List<Stand>>
    suspend fun getByName(name: String): Result<Stand?>
    suspend fun getOrCreate(name: String): Result<Stand>
    suspend fun saveStand(stand: Stand): Result<Unit>
    suspend fun deleteStand(id: String): Result<Unit>
}
