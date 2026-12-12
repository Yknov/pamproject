package yk.example.pamproject.ui.stands.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
fun StandFormScreen(
    uiState: StandFormUiState,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    val isInputEnabled = !uiState.isLoading && !uiState.isSaving

    CanteenScaffold(
        title = if (uiState.isEditing) "Edit stand" else "Tambah stand",
        onBack = onBack,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PageIntro(
                if (uiState.isEditing) "Perbarui stand" else "Stand baru",
                "Lengkapi informasi stand kantin.",
            )
            if (uiState.isLoading) {
                LoadingIndicator("Memuat stand...")
            }
            OutlinedTextField(
                value = uiState.name,
                onValueChange = onNameChange,
                enabled = isInputEnabled,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                label = { Text("Nama stand") },
                singleLine = true,
            )
            OutlinedTextField(
                value = uiState.description,
                onValueChange = onDescriptionChange,
                enabled = isInputEnabled,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                label = { Text("Deskripsi") },
                minLines = 3,
            )
            Text(
                "Nama stand harus unik. Menu yang bertaut dengan stand ini tetap tersimpan.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (uiState.errorMessage != null) {
                InfoPanel("Gagal menyimpan", uiState.errorMessage)
            }
            Spacer(Modifier.height(8.dp))
            PrimaryAction(if (uiState.isSaving) "Menyimpan..." else "Simpan stand", onSave)
        }
    }
}