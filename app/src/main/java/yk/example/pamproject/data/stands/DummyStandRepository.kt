package yk.example.pamproject.data.stands

import yk.example.pamproject.domain.common.UserFacingException
import yk.example.pamproject.domain.stands.model.Stand
import yk.example.pamproject.domain.stands.repository.StandRepository

class DummyStandRepository : StandRepository {

    private val stands = initialStands().toMutableList()

    override suspend fun getStands(): Result<List<Stand>> = runCatching {
        stands.sortedBy { it.name }
    }

    override suspend fun getByName(name: String): Result<Stand?> = runCatching {
        val trimmed = name.trim()
        stands.firstOrNull { it.name.equals(trimmed, ignoreCase = true) }
    }

    override suspend fun getOrCreate(name: String): Result<Stand> = runCatching {
        val trimmed = name.trim().ifBlank { DEFAULT_STAND }
        getByName(trimmed).getOrNull()
            ?: Stand(id = nextId(), name = trimmed).also { stands.add(it) }
    }

    override suspend fun saveStand(stand: Stand): Result<Unit> = runCatching {
        val name = stand.name.trim().ifBlank { throw UserFacingException("Nama stand wajib diisi.") }
        val duplicate = stands.firstOrNull {
            it.name.equals(name, ignoreCase = true) && it.id != stand.id
        }
        if (duplicate != null) throw UserFacingException("Nama stand \"$name\" sudah digunakan.")

        val saved = Stand(
            id = stand.id.takeIf { it.isNotBlank() } ?: nextId(),
            name = name,
            description = stand.description.trim(),
        )
        val index = stands.indexOfFirst { it.id == saved.id }
        if (index == -1) {
            stands.add(saved)
        } else {
            stands[index] = saved
        }
        Unit
    }

    override suspend fun deleteStand(id: String): Result<Unit> = runCatching {
        if (id.isBlank() || stands.none { it.id == id }) throw UserFacingException("Stand tidak ditemukan.")
        stands.removeAll { it.id == id }
        Unit
    }

    private fun nextId(): String = (stands.mapNotNull { it.id.toIntOrNull() }.maxOrNull() ?: 0).plus(1).toString()

    private companion object {
        const val DEFAULT_STAND = "Stand"

        fun initialStands() = listOf(
            Stand(
                id = "1",
                name = "Warung Bu Rini",
                description = "Menyediakan aneka masakan rumahan, nasi campur, dan lauk pauk hangat."
            ),
            Stand(
                id = "2",
                name = "Mie Pak Darto",
                description = "Spesialis mie ayam, bakso urat, dan pangsit kuah."
            ),
            Stand(
                id = "3",
                name = "Kedai Segar",
                description = "Aneka minuman dingin, jus buah segar, dan camilan ringan."
            ),
        )
    }
}