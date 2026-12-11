package yk.example.pamproject.data.remote.supabase

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseClientProvider {

    val client: SupabaseClient by lazy {
        check(SupabaseConfig.isConfigured) {
            "Supabase belum dikonfigurasi. Isi supabase.url dan supabase.anonKey di local.properties."
        }
        createSupabaseClient(
            supabaseUrl = SupabaseConfig.url,
            supabaseKey = SupabaseConfig.anonKey,
        ) {
            install(Auth)
            install(Postgrest)
            install(Storage)
        }
    }
}
