package yk.example.pamproject.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import yk.example.pamproject.ui.auth.LoginViewModel
import yk.example.pamproject.ui.auth.RegisterViewModel
import yk.example.pamproject.ui.canteen_pay.balance.BalanceViewModel
import yk.example.pamproject.ui.canteen_pay.detail.MutationDetailViewModel
import yk.example.pamproject.ui.canteen_pay.top_up.TopUpViewModel
import yk.example.pamproject.ui.catalog.detail.CatalogDetailViewModel
import yk.example.pamproject.ui.catalog.form.CatalogFormViewModel
import yk.example.pamproject.ui.catalog.list.CatalogListViewModel
import yk.example.pamproject.ui.favorites.detail.FavoriteDetailViewModel
import yk.example.pamproject.ui.favorites.list.FavoritesListViewModel
import yk.example.pamproject.ui.home.admin.AdminHomeViewModel
import yk.example.pamproject.ui.home.user.UserHomeViewModel
import yk.example.pamproject.ui.profile.EditProfileViewModel
import yk.example.pamproject.ui.profile.ProfileViewModel
import yk.example.pamproject.ui.reviews.detail.ReviewDetailViewModel
import yk.example.pamproject.ui.reviews.form.ReviewFormViewModel
import yk.example.pamproject.ui.reviews.list.ReviewListViewModel
import yk.example.pamproject.ui.session.SessionViewModel
import yk.example.pamproject.ui.stands.detail.StandDetailViewModel
import yk.example.pamproject.ui.stands.form.StandFormViewModel
import yk.example.pamproject.ui.stands.list.StandListViewModel

class CanteenViewModelFactory(
    private val container: AppContainer,
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
        LoginViewModel::class.java -> LoginViewModel(container.authRepository)
        RegisterViewModel::class.java -> RegisterViewModel(container.authRepository)
        SessionViewModel::class.java -> SessionViewModel(container.authRepository)
        UserHomeViewModel::class.java -> UserHomeViewModel(
            container.catalogRepository,
            container.reviewRepository,
        )
        AdminHomeViewModel::class.java -> AdminHomeViewModel(
            container.catalogRepository,
            container.reviewRepository,
            container.orderRepository,
        )
        CatalogListViewModel::class.java -> CatalogListViewModel(container.catalogRepository)
        CatalogDetailViewModel::class.java -> CatalogDetailViewModel(
            container.catalogRepository,
            container.reviewRepository,
            container.favoriteRepository,
            container.orderRepository,
        )
        CatalogFormViewModel::class.java -> CatalogFormViewModel(
            container.catalogRepository,
            container.standRepository,
        )
        FavoritesListViewModel::class.java -> FavoritesListViewModel(container.favoriteRepository)
        FavoriteDetailViewModel::class.java -> FavoriteDetailViewModel(
            container.favoriteRepository,
            container.orderRepository,
        )
        StandListViewModel::class.java -> StandListViewModel(container.standRepository)
        StandDetailViewModel::class.java -> StandDetailViewModel(container.standRepository)
        StandFormViewModel::class.java -> StandFormViewModel(container.standRepository)
        ReviewListViewModel::class.java -> ReviewListViewModel(container.reviewRepository)
        ReviewDetailViewModel::class.java -> ReviewDetailViewModel(container.reviewRepository)
        ReviewFormViewModel::class.java -> ReviewFormViewModel(
            container.reviewRepository,
            container.catalogRepository,
        )
        ProfileViewModel::class.java -> ProfileViewModel(container.profileRepository)
        EditProfileViewModel::class.java -> EditProfileViewModel(container.profileRepository)
        BalanceViewModel::class.java -> BalanceViewModel(container.balanceRepository)
        TopUpViewModel::class.java -> TopUpViewModel(container.balanceRepository)
        MutationDetailViewModel::class.java -> MutationDetailViewModel(container.balanceRepository)
        else -> error("ViewModel tidak terdaftar: ${modelClass.name}")
    } as T
}
