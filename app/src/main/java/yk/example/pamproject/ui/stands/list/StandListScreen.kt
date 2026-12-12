package yk.example.pamproject.ui.stands.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import yk.example.pamproject.navigation.AppDestination
import yk.example.pamproject.ui.components.ActionRow
import yk.example.pamproject.ui.components.CanteenNavItem
import yk.example.pamproject.ui.components.CanteenScaffold
import yk.example.pamproject.ui.components.EmptyState
import yk.example.pamproject.ui.components.InfoPanel
import yk.example.pamproject.ui.components.LoadingIndicator
import yk.example.pamproject.ui.components.PageIntro
import yk.example.pamproject.ui.components.PrimaryAction

@Composable
fun StandListScreen(
    uiState: StandListUiState,
    isAdmin: Boolean,
    navItems: List<CanteenNavItem>,
    selectedDestination: AppDestination,
    onNavigate: (AppDestination) -> Unit,
    onQueryChange: (String) -> Unit,
    onOpenStand: (String) -> Unit,
    onAddStand: () -> Unit,
) {
    CanteenScaffold(
        title = "Stand kantin",
        navItems = navItems,
        selectedDestination = selectedDestination,
        onNavigate = onNavigate,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                PageIntro(
                    "Stand kantin kampus",
                    "Lihat daftar stand dan menu yang mereka jual.",
                )
            }
            item {
                OutlinedTextField(
                    value = uiState.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    label = { Text("Cari stand") },
                    singleLine = true,
                    trailingIcon = {
                        if (uiState.query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Hapus pencarian",
                                )
                            }
                        }
                    },
                )
            }
            if (isAdmin) item { PrimaryAction("Tambah stand", onAddStand) }
            item {
                Text(
                    "Daftar stand (${uiState.stands.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (uiState.isLoading) {
                item { LoadingIndicator("Memuat stand...") }
            } else if (uiState.errorMessage != null) {
                item { InfoPanel("Gagal memuat stand", uiState.errorMessage) }
            } else if (uiState.stands.isEmpty()) {
                item {
                    val emptyMessage = when {
                        uiState.query.isNotBlank() -> "Coba gunakan kata kunci pencarian lain."
                        isAdmin -> "Belum ada stand terdaftar. Tekan \"Tambah stand\" untuk membuat baru."
                        else -> "Belum ada stand kantin yang tersedia saat ini."
                    }
                    EmptyState(
                        title = "Stand tidak ditemukan",
                        message = emptyMessage,
                    )
                }
            } else {
                items(
                    items = uiState.stands,
                    key = { stand -> stand.id },
                ) { stand ->
                    ActionRow(
                        title = stand.name,
                        subtitle = stand.description.ifBlank { "Ketuk untuk lihat detail stand" },
                        onClick = { onOpenStand(stand.id) },
                    )
                }
            }
        }
    }
}