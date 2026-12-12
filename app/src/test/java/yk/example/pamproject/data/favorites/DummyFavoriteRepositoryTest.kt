package yk.example.pamproject.data.favorites

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DummyFavoriteRepositoryTest {

    @Test
    fun `seed favorites can be read and looked up by menu id`() = runTest {
        val repository = DummyFavoriteRepository()

        val list = repository.getFavoriteMenus().getOrThrow()
        assertEquals(2, list.size)
        assertTrue(repository.isFavorite("1").getOrThrow())
        assertNotNull(repository.getFavoriteMenuById("1").getOrThrow())
    }

    @Test
    fun `addFavorite inserts menu id once and removeFavorite deletes it`() = runTest {
        val repository = DummyFavoriteRepository(initialMenuIds = emptySet())

        repository.addFavorite("2").getOrThrow()
        repository.addFavorite("2").getOrThrow()

        val list = repository.getFavoriteMenus().getOrThrow()
        assertEquals(1, list.size)
        assertEquals("Mie ayam jamur", list.first().name)
        assertTrue(repository.isFavorite("2").getOrThrow())

        repository.removeFavorite("2").getOrThrow()

        assertTrue(repository.getFavoriteMenus().getOrThrow().isEmpty())
        assertFalse(repository.isFavorite("2").getOrThrow())
        assertNull(repository.getFavoriteMenuById("2").getOrThrow())
    }
}
