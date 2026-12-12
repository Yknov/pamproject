package yk.example.pamproject.data.favorites

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import yk.example.pamproject.domain.catalog.model.Menu

class DummyFavoriteRepositoryTest {

    @Test
    fun `seed favorites can be read and looked up by menu id`() = runTest {
        val repository = DummyFavoriteRepository()

        val list = repository.getFavorites().getOrThrow()
        assertEquals(2, list.size)
        assertTrue(repository.isFavorite("1").getOrThrow())
        assertNotNull(repository.getFavoriteByMenuId("1").getOrThrow())
    }

    @Test
    fun `addFavorite inserts menu once and removeFavorite deletes it`() = runTest {
        val repository = DummyFavoriteRepository(initialFavorites = emptyList())
        val menu = Menu(
            id = "2",
            name = "Mie ayam jamur",
            stand = "Mie Pak Darto",
            price = "Rp15.000",
            category = "Makanan",
        )

        repository.addFavorite(menu).getOrThrow()
        repository.addFavorite(menu).getOrThrow()

        assertEquals(1, repository.getFavorites().getOrThrow().size)
        assertTrue(repository.isFavorite("2").getOrThrow())

        repository.removeFavorite("2").getOrThrow()

        assertTrue(repository.getFavorites().getOrThrow().isEmpty())
        assertFalse(repository.isFavorite("2").getOrThrow())
        assertNull(repository.getFavoriteByMenuId("2").getOrThrow())
    }
}
