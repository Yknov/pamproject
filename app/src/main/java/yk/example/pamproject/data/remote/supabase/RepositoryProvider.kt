package yk.example.pamproject.data.remote.supabase

import yk.example.pamproject.data.auth.DummyAuthRepository
import yk.example.pamproject.data.auth.SupabaseAuthRepository
import yk.example.pamproject.data.catalog.DummyCatalogRepository
import yk.example.pamproject.data.catalog.SupabaseCatalogRepository
import yk.example.pamproject.data.reviews.DummyReviewRepository
import yk.example.pamproject.data.reviews.SupabaseReviewRepository
import yk.example.pamproject.data.stands.DummyStandRepository
import yk.example.pamproject.data.stands.SupabaseStandRepository
import yk.example.pamproject.domain.auth.repository.AuthRepository
import yk.example.pamproject.domain.catalog.repository.CatalogRepository
import yk.example.pamproject.domain.reviews.repository.ReviewRepository
import yk.example.pamproject.domain.stands.repository.StandRepository

/**
 * Menyediakan repository Supabase saat kredensial tersedia, dummy repository sebagai fallback.
 */
object RepositoryProvider {

    val authRepository: AuthRepository by lazy {
        if (SupabaseConfig.isConfigured) {
            SupabaseAuthRepository(SupabaseClientProvider.client)
        } else {
            DummyAuthRepository()
        }
    }

    val catalogRepository: CatalogRepository by lazy {
        if (SupabaseConfig.isConfigured) {
            SupabaseCatalogRepository(SupabaseClientProvider.client)
        } else {
            DummyCatalogRepository()
        }
    }

    val reviewRepository: ReviewRepository by lazy {
        if (SupabaseConfig.isConfigured) {
            SupabaseReviewRepository(SupabaseClientProvider.client)
        } else {
            DummyReviewRepository()
        }
    }

    val standRepository: StandRepository by lazy {
        if (SupabaseConfig.isConfigured) {
            SupabaseStandRepository(SupabaseClientProvider.client)
        } else {
            DummyStandRepository()
        }
    }
}
