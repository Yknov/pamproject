package yk.example.pamproject

import yk.example.pamproject.domain.auth.model.UserSession
import yk.example.pamproject.domain.auth.repository.AuthRepository
import yk.example.pamproject.domain.canteen_pay.model.Balance
import yk.example.pamproject.domain.canteen_pay.model.BalanceTransaction
import yk.example.pamproject.domain.canteen_pay.repository.BalanceRepository
import yk.example.pamproject.domain.catalog.model.Menu
import yk.example.pamproject.domain.catalog.repository.CatalogRepository
import yk.example.pamproject.domain.favorites.repository.FavoriteRepository
import yk.example.pamproject.domain.orders.model.OrderSummary
import yk.example.pamproject.domain.orders.repository.OrderRepository
import yk.example.pamproject.domain.reviews.model.Review
import yk.example.pamproject.domain.reviews.repository.ReviewRepository
import yk.example.pamproject.domain.stands.model.Stand
import yk.example.pamproject.domain.stands.repository.StandRepository

class FakeAuthRepository(
    var signInResult: Result<UserSession> = Result.success(
        UserSession(email = "user@canteenku.test", name = "User", isAdmin = false),
    ),
    var signUpResult: Result<Unit> = Result.success(Unit),
    var signOutResult: Result<Unit> = Result.success(Unit),
    var currentSessionResult: Result<UserSession?> = Result.success(null),
) : AuthRepository {
    var signOutCalled = false

    override suspend fun signIn(email: String, password: String): Result<UserSession> = signInResult

    override suspend fun signUp(name: String, email: String, password: String): Result<Unit> = signUpResult

    override suspend fun signOut(): Result<Unit> {
        signOutCalled = true
        return signOutResult
    }

    override suspend fun currentSession(): Result<UserSession?> = currentSessionResult
}

class FakeBalanceRepository(
    var getBalanceResult: Result<Balance> = Result.success(Balance(amount = 0L)),
    var getTransactionResult: Result<BalanceTransaction?> = Result.success(null),
    var topUpResult: Result<Unit> = Result.success(Unit),
) : BalanceRepository {
    var loadCount = 0
        private set
    var topUpCount = 0
        private set
    var topUpAmount: Long? = null
    var lastTransactionId: String? = null

    override suspend fun getBalance(): Result<Balance> {
        loadCount++
        return getBalanceResult
    }

    override suspend fun getTransaction(id: String): Result<BalanceTransaction?> {
        lastTransactionId = id
        return getTransactionResult
    }

    override suspend fun topUp(amount: Long): Result<Unit> {
        topUpCount++
        topUpAmount = amount
        return topUpResult
    }
}

class FakeCatalogRepository(
    var menus: List<Menu> = emptyList(),
    var menuByName: Menu? = null,
    var getMenusResult: Result<List<Menu>> = Result.success(emptyList()),
    var getMenuByNameResult: Result<Menu?> = Result.success(null),
    var saveMenuResult: Result<Unit> = Result.success(Unit),
) : CatalogRepository {
    var savedMenu: Menu? = null

    override suspend fun getMenus(query: String, category: String): Result<List<Menu>> = getMenusResult

    override suspend fun getMenuByName(name: String): Result<Menu?> =
        if (menuByName != null) Result.success(menuByName) else getMenuByNameResult

    override suspend fun saveMenu(menu: Menu): Result<Unit> {
        savedMenu = menu
        return saveMenuResult
    }

    override suspend fun deleteMenu(id: String): Result<Unit> = Result.success(Unit)

    override suspend fun uploadMenuImage(
        fileName: String,
        bytes: ByteArray,
        contentType: String,
    ): Result<String> = Result.success("https://example.com/$fileName")

    override suspend fun deleteMenuImage(imageUrl: String): Result<Unit> = Result.success(Unit)
}

class FakeReviewRepository(
    reviews: List<Review> = emptyList(),
    var getReviewsResult: Result<List<Review>>? = null,
    var getReviewByIdResult: Result<Review?>? = null,
    var getMyReviewResult: Result<Review?>? = null,
    var submitReviewResult: Result<Unit> = Result.success(Unit),
    var updateReviewResult: Result<Unit> = Result.success(Unit),
    var deleteReviewResult: Result<Unit> = Result.success(Unit),
) : ReviewRepository {
    private val stored = reviews.toMutableList()
    var submittedReview: Review? = null
    var updatedReview: Review? = null
    var deletedReviewId: String? = null

    override suspend fun getReviews(menuId: String): Result<List<Review>> =
        getReviewsResult ?: Result.success(
            stored.filter { menuId.isBlank() || it.menuId == menuId },
        )

    override suspend fun getReviewById(reviewId: String): Result<Review?> =
        getReviewByIdResult ?: Result.success(stored.firstOrNull { it.id == reviewId })

    override suspend fun getMyReview(menuId: String): Result<Review?> =
        getMyReviewResult
            ?: Result.success(stored.firstOrNull { it.menuId == menuId && it.author == DUMMY_AUTHOR })

    override suspend fun submitReview(review: Review): Result<Unit> {
        submittedReview = review
        stored.add(
            review.copy(
                id = review.id.ifBlank { "new-${stored.size + 1}" },
                author = DUMMY_AUTHOR,
            ),
        )
        return submitReviewResult
    }

    override suspend fun updateReview(review: Review): Result<Unit> {
        updatedReview = review
        val index = stored.indexOfFirst { it.id == review.id }
        if (index >= 0) stored[index] = review
        return updateReviewResult
    }

    override suspend fun deleteReview(reviewId: String): Result<Unit> {
        deletedReviewId = reviewId
        stored.removeAll { it.id == reviewId }
        return deleteReviewResult
    }

    companion object {
        const val DUMMY_AUTHOR = "Pengguna CanteenKu"
    }
}

class FakeStandRepository(
    var stands: List<Stand> = emptyList(),
    var findByName: Stand? = null,
    var getStandsResult: Result<List<Stand>> = Result.success(emptyList()),
    var getByNameResult: Result<Stand?> = Result.success(null),
    var saveStandResult: Result<Unit> = Result.success(Unit),
) : StandRepository {
    var savedStand: Stand? = null
    var deletedStandId: String? = null

    override suspend fun getStands(): Result<List<Stand>> =
        if (stands.isNotEmpty()) Result.success(stands) else getStandsResult

    override suspend fun getByName(name: String): Result<Stand?> =
        if (findByName != null) Result.success(findByName) else getByNameResult

    override suspend fun getOrCreate(name: String): Result<Stand> =
        findByName?.let { Result.success(it) }
            ?: Result.success(Stand(id = "new-1", name = name))

    override suspend fun saveStand(stand: Stand): Result<Unit> {
        savedStand = stand
        return saveStandResult
    }

    override suspend fun deleteStand(id: String): Result<Unit> {
        deletedStandId = id
        return Result.success(Unit)
    }
}

class FakeFavoriteRepository(
    favorites: List<Menu> = emptyList(),
    var getFavoriteMenusResult: Result<List<Menu>>? = null,
    var getFavoriteMenuByIdResult: Result<Menu?>? = null,
    var isFavoriteResult: Result<Boolean>? = null,
    var addFavoriteResult: Result<Unit> = Result.success(Unit),
    var removeFavoriteResult: Result<Unit> = Result.success(Unit),
) : FavoriteRepository {
    private val stored = favorites.toMutableList()
    var addedMenuId: String? = null
    var removedMenuId: String? = null

    override suspend fun getFavoriteMenus(): Result<List<Menu>> =
        getFavoriteMenusResult ?: Result.success(stored.toList())

    override suspend fun getFavoriteMenuById(menuId: String): Result<Menu?> =
        getFavoriteMenuByIdResult ?: Result.success(stored.firstOrNull { it.id == menuId })

    override suspend fun isFavorite(menuId: String): Result<Boolean> =
        isFavoriteResult ?: Result.success(stored.any { it.id == menuId })

    override suspend fun addFavorite(menuId: String): Result<Unit> {
        addedMenuId = menuId
        if (addFavoriteResult.isSuccess && stored.none { it.id == menuId }) {
            stored.add(
                Menu(
                    id = menuId,
                    name = "Menu $menuId",
                    stand = "Stand",
                    price = "Rp10.000",
                    category = "Makanan",
                ),
            )
        }
        return addFavoriteResult
    }

    override suspend fun removeFavorite(menuId: String): Result<Unit> {
        removedMenuId = menuId
        if (removeFavoriteResult.isSuccess) {
            stored.removeAll { it.id == menuId }
        }
        return removeFavoriteResult
    }
}

class FakeOrderRepository(
    var orders: List<OrderSummary> = emptyList(),
    var getOrdersResult: Result<List<OrderSummary>>? = null,
    var placeOrderResult: Result<Unit> = Result.success(Unit),
    var updateOrderStatusResult: Result<Unit> = Result.success(Unit),
) : OrderRepository {
    var lastPlacedMenuId: String? = null
    var lastPlacedQuantity: Int? = null
    var lastPlacedNotes: String? = null

    override suspend fun placeOrder(
        menuId: String,
        quantity: Int,
        notes: String,
    ): Result<Unit> {
        lastPlacedMenuId = menuId
        lastPlacedQuantity = quantity
        lastPlacedNotes = notes
        return placeOrderResult
    }

    override suspend fun getOrders(): Result<List<OrderSummary>> =
        getOrdersResult ?: Result.success(orders)

    override suspend fun updateOrderStatus(orderId: String, status: String): Result<Unit> =
        updateOrderStatusResult
}
