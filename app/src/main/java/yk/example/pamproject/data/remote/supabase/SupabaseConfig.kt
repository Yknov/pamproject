package yk.example.pamproject.data.remote.supabase

import yk.example.pamproject.BuildConfig

object SupabaseConfig {
    val url: String = BuildConfig.SUPABASE_URL
    val anonKey: String = BuildConfig.SUPABASE_ANON_KEY

    val isConfigured: Boolean
        get() = url.isNotBlank() &&
            anonKey.isNotBlank() &&
            !url.contains("YOUR_PROJECT") &&
            !anonKey.contains("YOUR_ANON_KEY")
}
