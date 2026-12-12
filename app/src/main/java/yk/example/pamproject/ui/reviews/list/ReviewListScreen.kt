package yk.example.pamproject.ui.reviews.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import yk.example.pamproject.navigation.AppDestination
import yk.example.pamproject.ui.components.CanteenNavItem
import yk.example.pamproject.ui.components.CanteenScaffold
import yk.example.pamproject.ui.components.EmptyState
import yk.example.pamproject.ui.components.InfoPanel
import yk.example.pamproject.ui.components.LoadingIndicator
import yk.example.pamproject.ui.components.PageIntro
import yk.example.pamproject.ui.components.PrimaryAction

@Composable
fun ReviewListScreen(
    uiState: ReviewListUiState,
    navItems: List<CanteenNavItem>,
    selectedDestination: AppDestination?,
    canWriteReview: Boolean,
    onNavigate: (AppDestination) -> Unit,
    onBack: (() -> Unit)? = null,
    onOpenReview: (String) -> Unit,
    onWriteReview: () -> Unit,
    onEditReview: () -> Unit,
    onDeleteReview: () -> Unit,
) {
    val myReview = uiState.myReview
    CanteenScaffold(
        title = "Rating & ulasan",
        navItems = navItems,
        selectedDestination = selectedDestination,
        onNavigate = onNavigate,
        onBack = onBack,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                PageIntro(
                    title = "Ulasan menu",
                    description = if (uiState.menuName.isBlank()) {
                        "Semua ulasan makanan dan minuman di kantin kampus."
                    } else {
                        "${uiState.menuName} · contoh tampilan ulasan"
                    },
                )
            }
            if (canWriteReview) {
                if (myReview == null) {
                    item { PrimaryAction("Tulis ulasan", onWriteReview) }
                } else {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Column(
                                Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    "Ulasan kamu",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.tertiary,
                                    )
                                    Text(
                                        "${myReview.stars}/5",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                Text(myReview.comment, style = MaterialTheme.typography.bodyMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = onEditReview,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text("Edit")
                                    }
                                    OutlinedButton(
                                        onClick = onDeleteReview,
                                        enabled = !uiState.isDeleting,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(if (uiState.isDeleting) "Menghapus..." else "Hapus")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (uiState.isLoading) {
                item { LoadingIndicator("Memuat ulasan...") }
            } else if (uiState.errorMessage != null) {
                item { InfoPanel("Gagal memuat ulasan", uiState.errorMessage) }
            } else if (uiState.reviews.isEmpty()) {
                item {
                    EmptyState(
                        title = "Belum ada ulasan",
                        message = "Jadilah yang pertama berbagi pengalaman untuk menu ini.",
                    )
                }
            } else {
                items(uiState.reviews) { review ->
                    Surface(
                        onClick = { onOpenReview(review.id) },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = 1.dp,
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    review.dish,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.tertiary,
                                    )
                                    Text(
                                        text = "${review.stars}/5",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            }
                            Text(
                                review.author,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(review.comment, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            item {
                InfoPanel(
                    "Bagikan pengalaman",
                    "Ulasan membantu sivitas kampus menemukan menu terbaik di kantin.",
                )
            }
        }
    }
}
