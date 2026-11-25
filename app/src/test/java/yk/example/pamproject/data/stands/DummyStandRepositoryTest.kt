package yk.example.pamproject.data.stands

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import yk.example.pamproject.domain.stands.model.Stand

class DummyStandRepositoryTest {

    @Test
    fun `save update and delete stand`() = runTest {
        val repository = DummyStandRepository()

        repository.saveStand(Stand(id = "", name = "Kedai Bu Sari", description = "Jajanan"))
        val saved = repository.getByName("Kedai Bu Sari").getOrThrow()!!
        assertEquals("Jajanan", saved.description)

        repository.saveStand(saved.copy(description = "Jajanan dan minuman"))
        assertEquals("Jajanan dan minuman", repository.getByName("Kedai Bu Sari").getOrThrow()?.description)

        repository.deleteStand(saved.id)
        assertEquals(null, repository.getByName("Kedai Bu Sari").getOrThrow())
    }

    @Test
    fun `duplicate name is rejected with user facing message`() = runTest {
        val repository = DummyStandRepository()

        val result = repository.saveStand(Stand(id = "", name = "Warung Bu Rini"))

        assertTrue(result.isFailure)
        assertEquals(
            "Nama stand \"Warung Bu Rini\" sudah digunakan.",
            result.exceptionOrNull()?.message,
        )
    }

    @Test
    fun `blank name and unknown id are rejected`() = runTest {
        val repository = DummyStandRepository()

        assertEquals("Nama stand wajib diisi.", repository.saveStand(Stand(id = "", name = "  ")).exceptionOrNull()?.message)
        assertEquals("Stand tidak ditemukan.", repository.deleteStand("tidak-ada").exceptionOrNull()?.message)
    }
}
