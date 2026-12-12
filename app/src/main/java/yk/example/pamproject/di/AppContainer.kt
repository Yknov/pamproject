package yk.example.pamproject.di

import yk.example.pamproject.data.auth.DummyAuthRepository
import yk.example.pamproject.data.auth.SupabaseAuthRepository
import yk.example.pamproject.data.canteen_pay.DummyBalanceRepository
import yk.example.pamproject.data.canteen_pay.SupabaseBalanceRepository
import yk.example.pamproject.data.catalog.DummyCatalogRepository
import yk.example.pamproject.data.catalog.SupabaseCatalogRepository
import yk.example.pamproject.data.favorites.DummyFavoriteRepository
import yk.example.pamproject.data.favorites.SupabaseFavoriteRepository
import yk.example.pamproject.data.orders.DummyOrderRepository
import yk.example.pamproject.data.orders.SupabaseOrderRepository
import yk.example.pamproject.data.profile.DummyProfileRepository
import yk.example.pamproject.data.remote.supabase.SupabaseClientProvider
import yk.example.pamproject.data.remote.supabase.SupabaseConfig
import yk.example.pamproject.data.reviews.DummyReviewRepository
import yk.example.pamproject.data.reviews.SupabaseReviewRepository
import yk.example.pamproject.data.stands.DummyStandRepository
import yk.example.pamproject.data.stands.SupabaseStandRepository
import yk.example.pamproject.domain.auth.repository.AuthRepository
import yk.example.pamproject.domain.canteen_pay.repository.BalanceRepository
import yk.example.pamproject.domain.catalog.repository.CatalogRepository
import yk.example.pamproject.domain.favorites.repository.FavoriteRepository
import yk.example.pamproject.domain.orders.repository.OrderRepository
import yk.example.pamproject.domain.profile.repository.ProfileRepository
import yk.example.pamproject.domain.reviews.repository.ReviewRepository
import yk.example.pamproject.domain.stands.repository.StandRepository

/**
 * Satu tempat pembentukan dependency aplikasi.
 * Memakai repository Supabase saat kredensial tersedia, dummy sebagai fallback.
 */
class AppContainer {

    val authRepository: AuthRepository by lazy {
        if (SupabaseConfig.isConfigured) {
            SupabaseAuthRepository(SupabaseClientProvider.client)
        } else {
            DummyAuthRepository()
        }
    }

    val balanceRepository: BalanceRepository by lazy {
        if (SupabaseConfig.isConfigured) {
            SupabaseBalanceRepository(SupabaseClientProvider.client)
        } else {
            DummyBalanceRepository()
        }
    }

    val profileRepository: ProfileRepository by lazy { DummyProfileRepository() }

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

    val favoriteRepository: FavoriteRepository by lazy {
        if (SupabaseConfig.isConfigured) {
            SupabaseFavoriteRepository(SupabaseClientProvider.client)
        } else {
            DummyFavoriteRepository()
        }
    }

    val orderRepository: OrderRepository by lazy {
        if (SupabaseConfig.isConfigured) {
            SupabaseOrderRepository(SupabaseClientProvider.client)
        } else {
            DummyOrderRepository()
        }
    }
}
