package yk.example.pamproject.navigation

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import yk.example.pamproject.ui.auth.LoginEffect
import yk.example.pamproject.ui.auth.LoginScreen
import yk.example.pamproject.ui.auth.LoginViewModel
import yk.example.pamproject.ui.auth.RegisterEffect
import yk.example.pamproject.ui.auth.RegisterScreen
import yk.example.pamproject.ui.auth.RegisterViewModel
import yk.example.pamproject.ui.canteen_pay.balance.BalanceScreen
import yk.example.pamproject.ui.canteen_pay.balance.BalanceViewModel
import yk.example.pamproject.ui.canteen_pay.detail.MutationDetailScreen
import yk.example.pamproject.ui.canteen_pay.detail.MutationDetailViewModel
import yk.example.pamproject.ui.canteen_pay.top_up.TopUpScreen
import yk.example.pamproject.ui.canteen_pay.top_up.TopUpViewModel
import yk.example.pamproject.ui.catalog.detail.CatalogDetailEffect
import yk.example.pamproject.ui.catalog.detail.CatalogDetailScreen
import yk.example.pamproject.ui.catalog.detail.CatalogDetailViewModel
import yk.example.pamproject.ui.catalog.form.CatalogFormEffect
import yk.example.pamproject.ui.catalog.form.CatalogFormScreen
import yk.example.pamproject.ui.catalog.form.CatalogFormViewModel
import yk.example.pamproject.ui.catalog.list.CatalogListScreen
import yk.example.pamproject.ui.catalog.list.CatalogListViewModel
import yk.example.pamproject.ui.components.CanteenNavItem
import yk.example.pamproject.ui.components.InfoPanel
import yk.example.pamproject.ui.favorites.detail.FavoriteDetailEffect
import yk.example.pamproject.ui.favorites.detail.FavoriteDetailScreen
import yk.example.pamproject.ui.favorites.detail.FavoriteDetailViewModel
import yk.example.pamproject.ui.favorites.list.FavoriteScreen
import yk.example.pamproject.ui.favorites.list.FavoritesListViewModel
import yk.example.pamproject.ui.home.admin.AdminHomeScreen
import yk.example.pamproject.ui.home.admin.AdminHomeViewModel
import yk.example.pamproject.ui.home.user.UserHomeScreen
import yk.example.pamproject.ui.home.user.UserHomeViewModel
import yk.example.pamproject.ui.profile.EditProfileEffect
import yk.example.pamproject.ui.profile.EditProfileScreen
import yk.example.pamproject.ui.profile.EditProfileViewModel
import yk.example.pamproject.ui.profile.ProfileScreen
import yk.example.pamproject.ui.profile.ProfileViewModel
import yk.example.pamproject.ui.reviews.detail.ReviewDetailScreen
import yk.example.pamproject.ui.reviews.detail.ReviewDetailViewModel
import yk.example.pamproject.ui.reviews.form.ReviewFormEffect
import yk.example.pamproject.ui.reviews.form.ReviewFormScreen
import yk.example.pamproject.ui.reviews.form.ReviewFormViewModel
import yk.example.pamproject.ui.reviews.list.ReviewListScreen
import yk.example.pamproject.ui.reviews.list.ReviewListViewModel
import yk.example.pamproject.ui.session.SessionViewModel
import yk.example.pamproject.ui.stands.detail.StandDetailEffect
import yk.example.pamproject.ui.stands.detail.StandDetailScreen
import yk.example.pamproject.ui.stands.detail.StandDetailViewModel
import yk.example.pamproject.ui.stands.form.StandFormEffect
import yk.example.pamproject.ui.stands.form.StandFormScreen
import yk.example.pamproject.ui.stands.form.StandFormViewModel
import yk.example.pamproject.ui.stands.list.StandListScreen
import yk.example.pamproject.ui.stands.list.StandListViewModel

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    factory: ViewModelProvider.Factory,
) {
    val sessionViewModel: SessionViewModel = viewModel(factory = factory)
    val sessionState by sessionViewModel.uiState.collectAsStateWithLifecycle()

    val homeDestination = sessionState.homeDestination
    val userNav = listOf(
        CanteenNavItem("Beranda", AppDestination.UserHome),
        CanteenNavItem("Menu", AppDestination.Catalog),
        CanteenNavItem("Favorit", AppDestination.Favorites),
        CanteenNavItem("Saldo", AppDestination.Balance),
        // CanteenNavItem("Stand", AppDestination.StandList),
        // CanteenNavItem("Ulasan", AppDestination.Reviews),
        CanteenNavItem("Profil", AppDestination.Profile),
    )
    val adminNav = listOf(
        CanteenNavItem("Dashboard", AppDestination.AdminHome),
        CanteenNavItem("Menu", AppDestination.Catalog),
        CanteenNavItem("Stand", AppDestination.StandList),
        CanteenNavItem("Ulasan", AppDestination.Reviews),
        CanteenNavItem("Profil", AppDestination.Profile),
    )
    val navItems = if (sessionState.isAdmin) adminNav else userNav
    val navigate: (AppDestination) -> Unit = { target ->
        navController.navigate(target.name) {
            launchSingleTop = true
        }
    }

    LaunchedEffect(sessionState.isSessionChecked) {
        if (
            sessionState.isSessionChecked &&
            sessionState.session != null &&
            navController.currentDestination?.route == AppDestination.Login.name
        ) {
            navController.navigate(sessionState.homeDestination.name) {
                popUpTo(AppDestination.Login.name) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val reviewsRoute: (String) -> String = { menuId ->
        "${AppDestination.Reviews.name}?menuId=${Uri.encode(menuId)}"
    }
    val reviewFormRoute: (String, String) -> String = { menuId, reviewId ->
        buildString {
            append(AppDestination.ReviewForm.name)
            append("?menuId=${Uri.encode(menuId)}")
            if (reviewId.isNotBlank()) {
                append("&reviewId=${Uri.encode(reviewId)}")
            }
        }
    }
    val navigateToReviewForm: (String, String) -> Unit = { menuId, reviewId ->
        if (!sessionState.isAdmin) {
            navController.navigate(reviewFormRoute(menuId, reviewId))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = AppDestination.Login.name,
        ) {
            composable(AppDestination.Login.name) {
                val viewModel: LoginViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(viewModel) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            is LoginEffect.NavigateToHome -> {
                                sessionViewModel.onLoginSuccess(effect.session)
                                val target = if (effect.session.isAdmin) {
                                    AppDestination.AdminHome
                                } else {
                                    AppDestination.UserHome
                                }
                                navController.navigate(target.name) {
                                    popUpTo(AppDestination.Login.name) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }

                            LoginEffect.NavigateToRegister -> {
                                navController.navigate(AppDestination.Register.name) {
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                }

                LoginScreen(
                    uiState = uiState,
                    onEmailChange = viewModel::onEmailChange,
                    onPasswordChange = viewModel::onPasswordChange,
                    onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
                    onLoginClick = viewModel::onLoginClick,
                    onRegisterClick = viewModel::onRegisterClick,
                )
            }
            composable(AppDestination.Register.name) {
                val viewModel: RegisterViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(viewModel) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            RegisterEffect.NavigateToLogin -> {
                                if (!navController.popBackStack()) {
                                    navController.navigate(AppDestination.Login.name) {
                                        launchSingleTop = true
                                    }
                                }
                            }
                        }
                    }
                }

                RegisterScreen(
                    uiState = uiState,
                    onNameChange = viewModel::onNameChange,
                    onEmailChange = viewModel::onEmailChange,
                    onPasswordChange = viewModel::onPasswordChange,
                    onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
                    onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
                    onToggleConfirmPasswordVisibility = viewModel::onToggleConfirmPasswordVisibility,
                    onRegisterClick = viewModel::onRegisterClick,
                    onLoginClick = viewModel::onLoginClick,
                )
            }
            composable(AppDestination.UserHome.name) {
                val viewModel: UserHomeViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    viewModel.load()
                }
                LaunchedEffect(sessionState.activeName) {
                    viewModel.setDisplayName(sessionState.activeName)
                }

                UserHomeScreen(
                    uiState = uiState,
                    navItems = userNav,
                    onNavigate = navigate,
                    onOpenMenu = { menuName ->
                        navController.navigate(detailRoute(AppDestination.CatalogDetail, menuName))
                    },
                )
            }
            composable(AppDestination.AdminHome.name) {
                val viewModel: AdminHomeViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    viewModel.load()
                }
                LaunchedEffect(sessionState.activeName) {
                    viewModel.setDisplayName(sessionState.activeName)
                }

                AdminHomeScreen(
                    uiState = uiState,
                    navItems = adminNav,
                    onNavigate = navigate,
                    onUpdateOrderStatus = viewModel::updateOrderStatus,
                )
            }
            composable(AppDestination.Profile.name) {
                val viewModel: ProfileViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(sessionState.activeEmail) {
                    viewModel.load(sessionState.activeEmail)
                }

                ProfileScreen(
                    uiState = uiState,
                    onBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(homeDestination.name) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onEditProfile = {
                        navController.navigate(AppDestination.EditProfile.name)
                    },
                    onLogout = {
                        sessionViewModel.onLogout()
                        navController.navigate(AppDestination.Login.name) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable(AppDestination.EditProfile.name) {
                val viewModel: EditProfileViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(sessionState.activeEmail) {
                    viewModel.load(sessionState.activeEmail)
                }
                LaunchedEffect(viewModel) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            EditProfileEffect.Saved -> {
                                if (!navController.popBackStack()) {
                                    navController.navigate(AppDestination.Profile.name)
                                }
                            }
                        }
                    }
                }

                EditProfileScreen(
                    uiState = uiState,
                    onNameChange = viewModel::onNameChange,
                    onPhoneChange = viewModel::onPhoneChange,
                    onBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppDestination.Profile.name)
                        }
                    },
                    onSave = viewModel::onSaveClick,
                )
            }
            composable(AppDestination.Balance.name) {
                val viewModel: BalanceViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    viewModel.load()
                }

                BalanceScreen(
                    uiState = uiState,
                    navItems = navItems,
                    selectedDestination = AppDestination.Balance,
                    onNavigate = navigate,
                    onTopUpClick = {
                        navController.navigate(AppDestination.TopUp.name) {
                            launchSingleTop = true
                        }
                    },
                    onTransactionClick = { transactionId ->
                        navController.navigate(
                            detailRoute(AppDestination.MutationDetail, transactionId),
                        )
                    },
                    onRetry = viewModel::load,
                )
            }
            composable(
                route = "${AppDestination.MutationDetail.name}/{transactionId}",
                arguments = listOf(navArgument("transactionId") { type = NavType.StringType }),
            ) { entry ->
                val transactionId = entry.arguments?.getString("transactionId").orEmpty()
                val viewModel: MutationDetailViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(transactionId) {
                    viewModel.load(transactionId)
                }

                MutationDetailScreen(
                    uiState = uiState,
                    onBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppDestination.Balance.name) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onRetry = { viewModel.load(transactionId) },
                )
            }
            composable(AppDestination.TopUp.name) {
                val viewModel: TopUpViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val context = LocalContext.current

                LaunchedEffect(uiState.isSuccess) {
                    if (uiState.isSuccess) {
                        viewModel.consumeSuccess()
                        Toast.makeText(context, "Top up berhasil", Toast.LENGTH_SHORT).show()
                        if (!navController.popBackStack()) {
                            navController.navigate(AppDestination.Balance.name) {
                                launchSingleTop = true
                            }
                        }
                    }
                }

                TopUpScreen(
                    uiState = uiState,
                    onAmountChange = viewModel::onAmountChange,
                    onQuickAmountClick = viewModel::onQuickAmountClick,
                    onMethodChange = viewModel::onMethodChange,
                    onSubmitClick = viewModel::onSubmitClick,
                    onBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppDestination.Balance.name) {
                                launchSingleTop = true
                            }
                        }
                    },
                )
            }
            composable(AppDestination.Catalog.name) { entry ->
                val viewModel: CatalogListViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val refresh by entry.savedStateHandle.getStateFlow("refresh", false).collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    viewModel.load()
                }
                LaunchedEffect(refresh) {
                    if (refresh) {
                        viewModel.load()
                        entry.savedStateHandle["refresh"] = false
                    }
                }

                CatalogListScreen(
                    uiState = uiState,
                    isAdmin = sessionState.isAdmin,
                    navItems = navItems,
                    selectedDestination = AppDestination.Catalog,
                    onNavigate = navigate,
                    onQueryChange = viewModel::onQueryChange,
                    onCategoryChange = viewModel::onCategoryChange,
                    onOpenMenu = { menuName ->
                        navController.navigate(detailRoute(AppDestination.CatalogDetail, menuName))
                    },
                    onAddMenu = {
                        navController.navigate(AppDestination.CatalogForm.name)
                    },
                )
            }
            composable(
                route = "${AppDestination.CatalogDetail.name}/{dish}",
                arguments = listOf(navArgument("dish") { type = NavType.StringType }),
            ) { entry ->
                val dish = entry.arguments?.getString("dish").orEmpty()
                val viewModel: CatalogDetailViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val refresh by entry.savedStateHandle.getStateFlow("refresh", false).collectAsStateWithLifecycle()

                LaunchedEffect(dish) {
                    viewModel.load(dish)
                }
                LaunchedEffect(refresh) {
                    if (refresh) {
                        viewModel.refresh()
                        entry.savedStateHandle["refresh"] = false
                    }
                }

                LaunchedEffect(viewModel) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            CatalogDetailEffect.Deleted -> {
                                if (!navController.popBackStack()) {
                                    navController.navigate(AppDestination.Catalog.name)
                                }
                            }
                        }
                    }
                }

                CatalogDetailScreen(
                    uiState = uiState,
                    isAdmin = sessionState.isAdmin,
                    onBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppDestination.Catalog.name)
                        }
                    },
                    onReviews = { menuId, menuName ->
                        navController.navigate(
                            "${AppDestination.Reviews.name}?menuId=${Uri.encode(menuId)}&menuName=${Uri.encode(menuName)}",
                        )
                    },
                    onEdit = {
                        navController.navigate(
                            "${AppDestination.CatalogForm.name}?dish=${Uri.encode(dish)}&edit=true",
                        )
                    },
                    onDelete = viewModel::deleteMenu,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onOrderQuantityChange = viewModel::onOrderQuantityChange,
                    onOrderNotesChange = viewModel::onOrderNotesChange,
                    onPlaceOrder = viewModel::placeOrder,
                )
            }
            composable(
                route = "${AppDestination.CatalogForm.name}?dish={dish}&edit={edit}",
                arguments = listOf(
                    navArgument("dish") { type = NavType.StringType; defaultValue = "" },
                    navArgument("edit") { type = NavType.BoolType; defaultValue = false },
                ),
            ) { entry ->
                val dish = entry.arguments?.getString("dish").orEmpty()
                val isEditing = entry.arguments?.getBoolean("edit") == true
                val viewModel: CatalogFormViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(isEditing, dish) {
                    viewModel.initialize(isEditing, dish)
                }

                val fallbackRoute = if (isEditing) {
                    detailRoute(AppDestination.CatalogDetail, dish)
                } else {
                    AppDestination.Catalog.name
                }
                LaunchedEffect(viewModel) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            CatalogFormEffect.Saved -> {
                                navController.previousBackStackEntry?.savedStateHandle?.set("refresh", true)
                                if (!navController.popBackStack()) {
                                    navController.navigate(fallbackRoute)
                                }
                            }
                        }
                    }
                }

                CatalogFormScreen(
                    uiState = uiState,
                    onNameChange = viewModel::onNameChange,
                    onPriceChange = viewModel::onPriceChange,
                    onDescriptionChange = viewModel::onDescriptionChange,
                    onCategoryChange = viewModel::onCategoryChange,
                    onStandChange = viewModel::onStandChange,
                    onImagePicked = viewModel::onImagePicked,
                    onImageCleared = viewModel::onImageCleared,
                    onImageError = viewModel::onImageError,
                    onBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(fallbackRoute)
                        }
                    },
                    onSave = viewModel::onSaveClick,
                )
            }
            composable(AppDestination.Favorites.name) {
                val viewModel: FavoritesListViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    viewModel.load()
                }

                FavoriteScreen(
                    uiState = uiState,
                    navItems = userNav,
                    selectedDestination = AppDestination.Favorites,
                    onNavigate = navigate,
                    onSelectCategory = viewModel::selectCategory,
                    onOpenFavorite = { menuId ->
                        viewModel.clearStatusMessage()
                        navController.navigate(detailRoute(AppDestination.FavoriteDetail, menuId))
                    },
                    onRemoveFavorite = viewModel::removeFavorite,
                    onRetry = viewModel::load,
                )
            }
            composable(
                route = "${AppDestination.FavoriteDetail.name}/{menuId}",
                arguments = listOf(navArgument("menuId") { type = NavType.StringType }),
            ) { entry ->
                val menuId = entry.arguments?.getString("menuId").orEmpty()
                val viewModel: FavoriteDetailViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(menuId) {
                    viewModel.load(menuId)
                }
                LaunchedEffect(viewModel) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            FavoriteDetailEffect.Removed -> {
                                if (!navController.popBackStack()) {
                                    navController.navigate(AppDestination.Favorites.name) {
                                        launchSingleTop = true
                                    }
                                }
                            }
                        }
                    }
                }

                FavoriteDetailScreen(
                    uiState = uiState,
                    onBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppDestination.Favorites.name) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onQuantityChange = viewModel::onQuantityChange,
                    onNotesChange = viewModel::onNotesChange,
                    onQuickReorder = viewModel::quickReorder,
                    onRemoveFavorite = viewModel::removeFavorite,
                    onOpenCatalogDetail = { menuName ->
                        navController.navigate(detailRoute(AppDestination.CatalogDetail, menuName))
                    },
                    onRetry = { viewModel.load(menuId) },
                )
            }
            composable(AppDestination.StandList.name) {
                val viewModel: StandListViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    viewModel.load()
                }

                StandListScreen(
                    uiState = uiState,
                    isAdmin = sessionState.isAdmin,
                    navItems = navItems,
                    selectedDestination = AppDestination.StandList,
                    onNavigate = navigate,
                    onQueryChange = viewModel::onQueryChange,
                    onOpenStand = { standId ->
                        navController.navigate(detailRoute(AppDestination.StandDetail, standId))
                    },
                    onAddStand = {
                        navController.navigate(AppDestination.StandForm.name)
                    },
                )
            }
            composable(
                route = "${AppDestination.StandDetail.name}/{standId}",
                arguments = listOf(navArgument("standId") { type = NavType.StringType }),
            ) { entry ->
                val standId = entry.arguments?.getString("standId").orEmpty()
                val viewModel: StandDetailViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(standId) {
                    viewModel.load(standId)
                }
                LaunchedEffect(viewModel) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            StandDetailEffect.Deleted -> {
                                if (!navController.popBackStack()) {
                                    navController.navigate(AppDestination.StandList.name)
                                }
                            }
                        }
                    }
                }

                StandDetailScreen(
                    uiState = uiState,
                    isAdmin = sessionState.isAdmin,
                    onBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppDestination.StandList.name)
                        }
                    },
                    onEdit = {
                        navController.navigate(queryRoute(AppDestination.StandForm, "standId", standId))
                    },
                    onDelete = viewModel::deleteStand,
                )
            }
            composable(
                route = "${AppDestination.StandForm.name}?standId={standId}",
                arguments = listOf(
                    navArgument("standId") { type = NavType.StringType; defaultValue = "" },
                ),
            ) { entry ->
                val standId = entry.arguments?.getString("standId").orEmpty()
                val viewModel: StandFormViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(standId) {
                    viewModel.initialize(standId)
                }
                LaunchedEffect(viewModel) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            StandFormEffect.Saved -> {
                                if (!navController.popBackStack()) {
                                    navController.navigate(AppDestination.StandList.name)
                                }
                            }
                        }
                    }
                }

                StandFormScreen(
                    uiState = uiState,
                    onNameChange = viewModel::onNameChange,
                    onDescriptionChange = viewModel::onDescriptionChange,
                    onBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(AppDestination.StandList.name)
                        }
                    },
                    onSave = viewModel::onSaveClick,
                )
            }
            composable(
                route = "${AppDestination.Reviews.name}?menuId={menuId}&menuName={menuName}",
                arguments = listOf(
                    navArgument("menuId") { type = NavType.StringType; defaultValue = "" },
                    navArgument("menuName") { type = NavType.StringType; defaultValue = "" },
                ),
            ) { entry ->
                val menuId = entry.arguments?.getString("menuId").orEmpty()
                val menuName = entry.arguments?.getString("menuName").orEmpty()
                val viewModel: ReviewListViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val refresh by entry.savedStateHandle.getStateFlow("refresh", false).collectAsStateWithLifecycle()

                LaunchedEffect(menuId, menuName) {
                    viewModel.load(menuId, menuName)
                }
                LaunchedEffect(refresh) {
                    if (refresh) {
                        viewModel.refresh()
                        entry.savedStateHandle["refresh"] = false
                    }
                }

                ReviewListScreen(
                    uiState = uiState,
                    navItems = navItems,
                    selectedDestination = AppDestination.Reviews,
                    canWriteReview = !sessionState.isAdmin,
                    onNavigate = navigate,
                    onBack = if (menuId.isNotBlank()) {
                        {
                            if (!navController.popBackStack()) {
                                navController.navigate(detailRoute(AppDestination.CatalogDetail, menuName))
                            }
                        }
                    } else {
                        null
                    },
                    onOpenReview = { reviewId ->
                        navController.navigate("${AppDestination.ReviewDetail.name}/$reviewId?menuId=${Uri.encode(menuId)}")
                    },
                    onWriteReview = { navigateToReviewForm(menuId, "") },
                    onEditReview = {
                        navigateToReviewForm(menuId, uiState.myReview?.id.orEmpty())
                    },
                    onDeleteReview = viewModel::deleteReview,
                )
            }
            composable(
                route = "${AppDestination.ReviewDetail.name}/{reviewId}?menuId={menuId}",
                arguments = listOf(
                    navArgument("reviewId") { type = NavType.StringType },
                    navArgument("menuId") { type = NavType.StringType; defaultValue = "" },
                ),
            ) { entry ->
                val reviewId = entry.arguments?.getString("reviewId").orEmpty()
                val menuId = entry.arguments?.getString("menuId").orEmpty()
                val viewModel: ReviewDetailViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(reviewId, menuId) {
                    viewModel.load(reviewId, menuId)
                }

                ReviewDetailScreen(
                    uiState = uiState,
                    canEditReview = uiState.isMine && !sessionState.isAdmin,
                    onBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(reviewsRoute(menuId))
                        }
                    },
                    onEdit = { navigateToReviewForm(menuId, reviewId) },
                )
            }
            composable(
                route = "${AppDestination.ReviewForm.name}?menuId={menuId}&reviewId={reviewId}",
                arguments = listOf(
                    navArgument("menuId") { type = NavType.StringType; defaultValue = "" },
                    navArgument("reviewId") { type = NavType.StringType; defaultValue = "" },
                ),
            ) { entry ->
                val menuId = entry.arguments?.getString("menuId").orEmpty()
                val reviewId = entry.arguments?.getString("reviewId").orEmpty()
                val viewModel: ReviewFormViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(menuId, reviewId) {
                    viewModel.initialize(menuId, reviewId)
                }
                LaunchedEffect(viewModel) {
                    viewModel.effect.collect { effect ->
                        when (effect) {
                            ReviewFormEffect.Submitted -> {
                                navController.previousBackStackEntry?.savedStateHandle?.set("refresh", true)
                                if (!navController.popBackStack()) {
                                    navController.navigate(reviewsRoute(menuId))
                                }
                            }
                        }
                    }
                }

                ReviewFormScreen(
                    uiState = uiState,
                    onDishChange = viewModel::onDishChange,
                    onRatingChange = viewModel::onRatingChange,
                    onCommentChange = viewModel::onCommentChange,
                    onBack = {
                        if (!navController.popBackStack()) {
                            navController.navigate(reviewsRoute(menuId))
                        }
                    },
                    onSave = viewModel::onSubmitClick,
                )
            }
        }

        val sessionError = sessionState.errorMessage
        when {
            !sessionState.isSessionChecked -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            sessionError != null -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        tonalElevation = 4.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            InfoPanel("Sesi login", sessionError)
                            Button(onClick = sessionViewModel::dismissError) { Text("Mengerti") }
                        }
                    }
                }
            }
        }
    }
}

private fun detailRoute(destination: AppDestination, value: String): String =
    "${destination.name}/${Uri.encode(value)}"

private fun queryRoute(destination: AppDestination, key: String, value: String): String =
    "${destination.name}?$key=${Uri.encode(value)}"
