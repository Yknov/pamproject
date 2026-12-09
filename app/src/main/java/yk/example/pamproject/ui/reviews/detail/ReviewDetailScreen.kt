package yk.example.pamproject.ui.reviews.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import yk.example.pamproject.ui.components.CanteenScaffold
import yk.example.pamproject.ui.components.InfoPanel
import yk.example.pamproject.ui.components.LoadingIndicator
import yk.example.pamproject.ui.components.PageIntro
import yk.example.pamproject.ui.components.PrimaryAction

@Composable
fun ReviewDetailScreen(
    uiState: ReviewDetailUiState,
    canEditReview: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
) {
    val review = uiState.review
    CanteenScaffold("Detail ulasan", onBack = onBack) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when {
                uiState.errorMessage != null -> {
                    InfoPanel("Gagal memuat ulasan", uiState.errorMessage)
                }

                review == null || uiState.isLoading -> {
                    LoadingIndicator("Memuat ulasan...")
                }

                else -> {
                    PageIntro(review.dish, "Ulasan contoh dari ${review.author}.")
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        (1..5).forEach { value ->
                            Icon(
                                imageVector = if (value <= review.stars) Icons.Filled.Star else Icons.Outlined.Star,
                                contentDescription = null,
                                modifier = Modifier.size(28.dp),
                                tint = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                    }
                    Text(review.comment, style = MaterialTheme.typography.bodyLarge)
                    InfoPanel("Tentang ulasan", "Ulasan membantu pengguna lain memilih menu kantin.")
                    if (canEditReview) {
                        PrimaryAction("Edit ulasan", onEdit)
                    }
                }
            }
        }
    }
}
