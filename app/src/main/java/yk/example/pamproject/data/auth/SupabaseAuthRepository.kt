package yk.example.pamproject.data.auth

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import yk.example.pamproject.domain.auth.model.UserSession
import yk.example.pamproject.domain.auth.repository.AuthRepository

/**
 * Implementasi AuthRepository memakai Supabase Auth.
 *
 * Nama dan role dibaca dari tabel public.profiles yang dibuat otomatis
 * oleh trigger handle_new_user() saat user mendaftar.
 */
class SupabaseAuthRepository(
    private val client: SupabaseClient,
) : AuthRepository {

    override suspend fun signIn(email: String, password: String): Result<UserSession> =
        runCatching {
            val trimmedEmail = email.trim()
            client.auth.signInWith(Email) {
                this.email = trimmedEmail
                this.password = password
            }
            buildSession(trimmedEmail)
        }.recoverCatching { throw it.localized() }

    override suspend fun signUp(name: String, email: String, password: String): Result<Unit> =
        runCatching {
            client.auth.signUpWith(Email) {
                this.email = email.trim()
                this.password = password
                data = buildJsonObject {
                    put("name", name.trim())
                }
            }
            Unit
        }.recoverCatching { throw it.localized() }

    override suspend fun currentSession(): Result<UserSession?> = runCatching {
        client.auth.awaitInitialization()
        val email = client.auth.currentUserOrNull()?.email?.takeIf { it.isNotBlank() }
            ?: return@runCatching null
        buildSession(email)
    }.recoverCatching { throw it.localized() }

    override suspend fun signOut(): Result<Unit> = runCatching {
        client.auth.signOut()
    }

    private suspend fun buildSession(email: String): UserSession {
        val user = client.auth.currentUserOrNull()
        val canonicalEmail = user?.email?.takeIf { it.isNotBlank() } ?: email
        val profile = client.from(PROFILES_TABLE)
            .select {
                filter {
                    val userId = user?.id
                    if (userId != null) {
                        eq("id", userId)
                    } else {
                        eq("email", canonicalEmail.trim().lowercase())
                    }
                }
            }
            .decodeList<ProfileDto>()
            .firstOrNull()

        return UserSession(
            email = canonicalEmail,
            name = profile?.name?.takeIf { it.isNotBlank() }
                ?: user?.metadataName()
                ?: canonicalEmail.substringBefore('@').ifBlank { "Pengguna" },
            isAdmin = profile?.role.equals("admin", ignoreCase = true),
        )
    }

    private fun Throwable.localized(): Throwable {
        val message = message.orEmpty()
        return when {
            message.contains("Invalid login credentials", ignoreCase = true) ->
                IllegalStateException("Email atau kata sandi salah.", this)
            message.contains("User already registered", ignoreCase = true) ->
                IllegalStateException("Email ini sudah terdaftar.", this)
            message.contains("Password should be at least", ignoreCase = true) ->
                IllegalStateException("Kata sandi minimal 6 karakter.", this)
            message.contains("Email not confirmed", ignoreCase = true) ->
                IllegalStateException("Email belum dikonfirmasi. Silakan cek inbox Anda.", this)
            else -> this
        }
    }

    private companion object {
        const val PROFILES_TABLE = "profiles"
    }
}

@Serializable
private data class ProfileDto(
    val name: String,
    val role: String = "user",
)

private fun UserInfo.metadataName(): String? =
    userMetadata?.get("name")
        ?.let { it as? JsonPrimitive }
        ?.content
        ?.takeIf { it.isNotBlank() }
