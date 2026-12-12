@file:OptIn(ExperimentalMaterial3Api::class)

package yk.example.pamproject.ui.catalog.form

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import yk.example.pamproject.ui.components.CanteenScaffold
import yk.example.pamproject.ui.components.InfoPanel
import yk.example.pamproject.ui.components.LoadingIndicator
import yk.example.pamproject.ui.components.PageIntro
import yk.example.pamproject.ui.components.PrimaryAction

private const val MAX_IMAGE_SIZE_BYTES = 5L * 1024 * 1024

@Composable
fun CatalogFormScreen(
    uiState: CatalogFormUiState,
    onNameChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onStandChange: (String) -> Unit,
    onImagePicked: (previewUri: String, fileName: String, bytes: ByteArray, contentType: String) -> Unit,
    onImageCleared: () -> Unit,
    onImageError: (String) -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    val context = LocalContext.current
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val size = getFileSizeBytes(context, uri)
        when {
            size == null -> onImageError("Gagal membaca ukuran gambar. Coba pilih file lain.")
            size > MAX_IMAGE_SIZE_BYTES -> onImageError("Ukuran gambar maksimal 5 MB.")
            else -> {
                val bytes = runCatching {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                }.getOrNull()
                if (bytes == null || bytes.isEmpty()) {
                    onImageError("Gagal membaca file gambar. Coba pilih file lain.")
                } else {
                    val mimeType = context.contentResolver.getType(uri).orEmpty().ifBlank { "image/jpeg" }
                    val fileName = getFileName(context, uri) ?: "menu-image.jpg"
                    onImagePicked(uri.toString(), fileName, bytes, mimeType)
                }
            }
        }
    }

    CanteenScaffold(
        title = if (uiState.isEditing) "Edit menu" else "Tambah menu",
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
                if (uiState.isEditing) "Perbarui menu" else "Menu baru",
                "Lengkapi informasi menu untuk katalog kantin.",
            )
            if (uiState.isLoading) {
                LoadingIndicator("Memuat menu...")
            }
            OutlinedTextField(
                value = uiState.name,
                onValueChange = onNameChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nama menu") },
                singleLine = true,
            )
            OutlinedTextField(
                value = uiState.price,
                onValueChange = onPriceChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Harga") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            OutlinedTextField(
                value = uiState.description,
                onValueChange = onDescriptionChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Deskripsi") },
                minLines = 3,
            )

            var categoryExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = it },
            ) {
                OutlinedTextField(
                    value = uiState.category,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .menuAnchor(
                            ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                            enabled = true,
                        )
                        .fillMaxWidth(),
                    label = { Text("Kategori") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                    },
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false },
                ) {
                    uiState.categoryOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                onCategoryChange(option)
                                categoryExpanded = false
                            },
                        )
                    }
                }
            }

            var standExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = standExpanded,
                onExpandedChange = { standExpanded = it },
            ) {
                OutlinedTextField(
                    value = uiState.stand,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .menuAnchor(
                            ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                            enabled = true,
                        )
                        .fillMaxWidth(),
                    label = { Text("Stand") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = standExpanded)
                    },
                )
                ExposedDropdownMenu(
                    expanded = standExpanded,
                    onDismissRequest = { standExpanded = false },
                ) {
                    if (uiState.standOptions.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text("Belum ada stand") },
                            onClick = { standExpanded = false },
                            enabled = false,
                        )
                    } else {
                        uiState.standOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    onStandChange(option)
                                    standExpanded = false
                                },
                            )
                        }
                    }
                }
            }

            Text(
                "Foto menu",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "Format gambar, maks. 5 MB. Gambar akan diunggah ke Supabase Storage.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val previewUri = uiState.previewImageUri
            if (previewUri != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    AsyncImage(
                        model = previewUri,
                        contentDescription = "Pratinjau foto menu",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
            if (uiState.isUploadingImage) {
                LoadingIndicator("Mengunggah gambar...")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    enabled = !uiState.isUploadingImage && !uiState.isSaving,
                ) {
                    Text(if (previewUri == null) "Pilih gambar" else "Ganti gambar")
                }
                if (previewUri != null) {
                    OutlinedButton(
                        onClick = onImageCleared,
                        enabled = !uiState.isUploadingImage && !uiState.isSaving,
                    ) {
                        Text("Hapus")
                    }
                }
            }
            if (uiState.imageError != null) {
                InfoPanel("Foto menu", uiState.imageError)
            }

            if (uiState.errorMessage != null) {
                InfoPanel("Gagal menyimpan", uiState.errorMessage)
            }
            Spacer(Modifier.height(8.dp))
            PrimaryAction(if (uiState.isSaving) "Menyimpan..." else "Simpan menu", onSave)
        }
    }
}

private fun getFileSizeBytes(context: Context, uri: Uri): Long? {
    context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { descriptor ->
        if (descriptor.length >= 0) return descriptor.length
    }
    context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
        val index = cursor.getColumnIndex(OpenableColumns.SIZE)
        if (index != -1 && cursor.moveToFirst() && !cursor.isNull(index)) {
            return cursor.getLong(index)
        }
    }
    return null
}

private fun getFileName(context: Context, uri: Uri): String? {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (index != -1 && cursor.moveToFirst() && !cursor.isNull(index)) {
            return cursor.getString(index)
        }
    }
    return uri.lastPathSegment?.substringAfterLast('/')
}
