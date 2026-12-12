package yk.example.pamproject.data.favorites

import org.junit.Assert.assertEquals
import org.junit.Test

class SupabaseFavoriteMapperTest {

    @Test
    fun `catalog menu dto maps to Menu domain model`() {
        val dto = CatalogMenuDto(
            id = "menu-uuid-1",
            name = "Nasi ayam sambal matah",
            stand = "Warung Bu Rini",
            price = "Rp18.000",
            category = "Makanan",
            description = "Pedas segar",
            imageUri = "https://example.com/nasi.jpg",
        )

        val domain = dto.toDomain()

        assertEquals("menu-uuid-1", domain.id)
        assertEquals("Nasi ayam sambal matah", domain.name)
        assertEquals("Warung Bu Rini", domain.stand)
        assertEquals("Rp18.000", domain.price)
        assertEquals("Makanan", domain.category)
        assertEquals("Pedas segar", domain.description)
        assertEquals("https://example.com/nasi.jpg", domain.imageUri)
    }
}
