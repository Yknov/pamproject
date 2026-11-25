package yk.example.pamproject.ui.stands.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import yk.example.pamproject.ui.components.CanteenScaffold
import yk.example.pamproject.ui.components.InfoPanel
import yk.example.pamproject.ui.components.LoadingIndicator
import yk.example.pamproject.ui.components.PageIntro
import yk.example.pamproject.ui.components.PrimaryAction
import yk.example.pamproject.ui.components.StatusLabel

@Composable
fun StandDetailScreen(
    uiState: StandDetailUiState,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    CanteenScaffold(title = "Detail stand", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val stand = uiState.stand
            if (stand == null) {
                if (uiState.errorMessage != null) {
                    InfoPanel("Gagal memuat stand", uiState.errorMessage)
                } else {
                    LoadingIndicator("Memuat stand...")
                }
                return@Column
            }

            PageIntro(stand.name, "Stand kantin kampus")
            StatusLabel("Stand kantin")
            Text(
                text = stand.description.ifBlank {
                    "Deskripsi stand belum diisi. Pengelola stand dapat menambahkannya melalui form edit."
                },
                style = MaterialTheme.typography.bodyMedium,
            )
            if (uiState.errorMessage != null) {
                InfoPanel("Gagal menghapus stand", uiState.errorMessage)
            }
            Text(
                "Menu dari stand ini dapat dilihat melalui Katalog menu.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.weight(1f))
            if (isAdmin) {
                PrimaryAction("Edit stand", onEdit)
                OutlinedButton(
                    onClick = onDelete,
                    enabled = !uiState.isDeleting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(if (uiState.isDeleting) "Menghapus..." else "Hapus stand")
                }
            }
        }
    }
}
