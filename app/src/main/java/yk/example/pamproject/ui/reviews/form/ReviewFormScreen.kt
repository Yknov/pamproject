@file:OptIn(ExperimentalMaterial3Api::class)

package yk.example.pamproject.ui.reviews.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import yk.example.pamproject.ui.components.CanteenScaffold
import yk.example.pamproject.ui.components.InfoPanel
import yk.example.pamproject.ui.components.PageIntro
import yk.example.pamproject.ui.components.PrimaryAction

@Composable
fun ReviewFormScreen(
    uiState: ReviewFormUiState,
    onDishChange: (String) -> Unit,
    onRatingChange: (Int) -> Unit,
    onCommentChange: (String) -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    CanteenScaffold("Tulis ulasan", onBack = onBack) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PageIntro(
                if (uiState.reviewId != null) "Ubah ulasan" else "Bagaimana rasanya?",
                uiState.dish.ifBlank { "Pilih menu yang ingin kamu ulas." },
            )
            var menuExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = menuExpanded && !uiState.isMenuFixed,
                onExpandedChange = { if (!uiState.isMenuFixed) menuExpanded = it },
            ) {
                OutlinedTextField(
                    value = uiState.dish,
                    onValueChange = {},
                    readOnly = true,
                    enabled = !uiState.isMenuFixed,
                    modifier = Modifier
                        .menuAnchor(
                            ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                            enabled = !uiState.isMenuFixed,
                        )
                        .fillMaxWidth(),
                    label = { Text("Menu yang diulas") },
                    placeholder = { Text("Pilih menu") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuExpanded)
                    },
                )
                ExposedDropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    if (uiState.menuOptions.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("Belum ada menu") },
                            onClick = { menuExpanded = false },
                            enabled = false,
                        )
                    } else {
                        uiState.menuOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    onDishChange(option)
                                    menuExpanded = false
                                },
                            )
                        }
                    }
                }
            }
            if (uiState.menuLoadError != null) {
                InfoPanel("Daftar menu", uiState.menuLoadError)
            }
            Text("Rating", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..5).forEach { value ->
                    FilterChip(
                        selected = uiState.rating == value,
                        onClick = { onRatingChange(value) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text("$value")
                            }
                        },
                    )
                }
            }
            OutlinedTextField(
                value = uiState.comment,
                onValueChange = onCommentChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Tulis ulasan") },
                minLines = 4,
            )
            if (uiState.errorMessage != null) {
                InfoPanel(
                    if (uiState.reviewId != null) "Gagal menyimpan" else "Gagal mengirim",
                    uiState.errorMessage,
                )
            }
            InfoPanel(
                "Ulasan yang baik",
                "Jelaskan rasa, porsi, dan pengalaman menikmati menu dengan sopan.",
            )
            PrimaryAction(
                label = when {
                    uiState.isSubmitting -> "Menyimpan..."
                    uiState.reviewId != null -> "Simpan perubahan"
                    else -> "Kirim ulasan"
                },
                onClick = onSave,
                enabled = uiState.canSubmit,
            )
        }
    }
}
