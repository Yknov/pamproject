package yk.example.pamproject.ui.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import yk.example.pamproject.domain.common.UserFacingException

class UserMessageTest {

    @Test
    fun `technical exception uses fallback`() {
        assertEquals(
            "Gagal memuat data.",
            userMessage(RuntimeException("HTTP 500: postgrest error"), "Gagal memuat data."),
        )
    }

    @Test
    fun `user facing exception passes its message`() {
        assertEquals(
            "Nama menu wajib diisi.",
            userMessage(UserFacingException("Nama menu wajib diisi."), "Gagal menyimpan."),
        )
    }

    @Test
    fun `list prefers first user facing exception`() {
        val message = userMessage(
            listOf(RuntimeException("technical"), UserFacingException("Stand belum dipilih.")),
            "Gagal menyimpan.",
        )
        assertEquals("Stand belum dipilih.", message)
    }

    @Test
    fun `list without any error returns null`() {
        assertNull(userMessage(listOf(null, null), "Gagal memuat data."))
    }

    @Test
    fun `list with technical error uses fallback`() {
        assertEquals(
            "Gagal memuat data.",
            userMessage(listOf(RuntimeException("HTTP 500"), null), "Gagal memuat data."),
        )
    }
}
