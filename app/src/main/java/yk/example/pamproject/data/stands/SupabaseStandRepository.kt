package yk.example.pamproject.data.stands

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable
import yk.example.pamproject.domain.stands.model.Stand
import yk.example.pamproject.domain.stands.repository.StandRepository
import yk.example.pamproject.domain.common.UserFacingException

class SupabaseStandRepository(
    private val client: SupabaseClient,
) : StandRepository {

    override suspend fun getStands(): Result<List<Stand>> = runCatching {
        client.from(STANDS_TABLE)
            .select()
            .decodeList<StandDto>()
            .map { it.toDomain() }
            .filter { it.name.isNotBlank() }
            .sortedBy { it.name }
    }

    override suspend fun getByName(name: String): Result<Stand?> = runCatching {
        client.from(STANDS_TABLE)
            .select {
                filter {
                    eq("name", name.trim())
                }
            }
            .decodeList<StandDto>()
            .firstOrNull()
            ?.toDomain()
    }

    override suspend fun getOrCreate(name: String): Result<Stand> = runCatching {
        val trimmed = name.trim().ifBlank { DEFAULT_STAND }
        getByName(trimmed).getOrNull()
            ?: client.from(STANDS_TABLE)
                .insert(StandWriteDto(trimmed)) { select() }
                .decodeList<StandDto>()
                .firstOrNull()
                ?.toDomain()
            ?: error("Gagal membuat stand \"$trimmed\".")
    }

    override suspend fun saveStand(stand: Stand): Result<Unit> = runCatching {
        val name = stand.name.trim().ifBlank { throw UserFacingException("Nama stand wajib diisi.") }
        val body = StandWriteDto(name = name, description = stand.description.trim())
        val id = stand.id.takeIf { it.isNotBlank() }
        if (id == null) {
            client.from(STANDS_TABLE).insert(body)
        } else {
            client.from(STANDS_TABLE).update(body) {
                filter {
                    eq("id", id)
                }
            }
        }
        Unit
    }

    override suspend fun deleteStand(id: String): Result<Unit> = runCatching {
        if (id.isBlank()) throw UserFacingException("Stand tidak ditemukan.")
        client.from(STANDS_TABLE).delete {
            filter {
                eq("id", id)
            }
        }
        Unit
    }

    private companion object {
        const val STANDS_TABLE = "stands"
        const val DEFAULT_STAND = "Stand"
    }
}

@Serializable
private data class StandDto(
    val id: String,
    val name: String,
    val description: String = "",
) {
    fun toDomain() = Stand(
        id = id,
        name = name,
        description = description,
    )
}

@Serializable
private data class StandWriteDto(
    val name: String,
    val description: String = "",
)
