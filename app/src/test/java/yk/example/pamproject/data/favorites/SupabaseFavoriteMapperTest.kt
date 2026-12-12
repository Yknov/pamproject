package yk.example.pamproject.data.favorites

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SupabaseFavoriteMapperTest {

    @Test
    fun `favorite row and catalog menu dto map to FavoriteMenu`() {
        val row = FavoriteRowDto(
            id = "fav-uuid-1",
            menuId = "menu-uuid-1",
            createdAt = "2026-12-01T10:00:00Z",
        )
        val menu = FavoriteCatalogMenuDto(
            id = "menu-uuid-1",
            name = "Nasi ayam sambal matah",
            stand = "Warung Bu Rini",
            price = "Rp18.000",
            category = "Makanan",
            description = "Pedas segar",
            imageUri = "https://example.com/nasi.jpg",
        )

        val domain = row.toDomain(menu)

        assertEquals("fav-uuid-1", domain.id)
        assertEquals("menu-uuid-1", domain.menuId)
        assertEquals("Nasi ayam sambal matah", domain.menuName)
        assertEquals("Warung Bu Rini", domain.standName)
        assertEquals("Rp18.000", domain.price)
        assertEquals("Makanan", domain.category)
        assertEquals("Pedas segar", domain.description)
        assertEquals("https://example.com/nasi.jpg", domain.imageUri)
        assertTrue(domain.isSubscribedStand)
    }
}
