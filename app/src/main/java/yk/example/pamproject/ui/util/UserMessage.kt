package yk.example.pamproject.ui.util

import yk.example.pamproject.domain.common.UserFacingException

/**
 * Menampilkan pesan validasi yang memang ditujukan untuk pengguna.
 * Semua error teknis diganti dengan [fallback] agar detail Supabase/HTTP tidak bocor ke UI.
 * Kembalikan `null` jika tidak ada error, supaya state sukses-kosong tidak tampil sebagai error.
 */
fun userMessage(error: Throwable?, fallback: String): String =
    (error as? UserFacingException)?.message?.takeIf { it.isNotBlank() } ?: fallback

fun userMessage(errors: List<Throwable?>, fallback: String): String? {
    if (errors.none { it != null }) return null
    return errors.firstOrNull { it is UserFacingException }
        ?.message
        ?.takeIf { it.isNotBlank() }
        ?: fallback
}
