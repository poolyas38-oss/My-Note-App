@file:OptIn(ExperimentalMaterial3Api::class)

package com.poolyas.mynote.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poolyas.mynote.viewmodel.NoteEditorViewModel
import com.poolyas.mynote.viewmodel.SaveStatus

private val StarColor = Color(0xFFF9A825)

@Composable
private fun borderlessFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    disabledContainerColor = Color.Transparent,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    disabledIndicatorColor = Color.Transparent
)

@Composable
fun NoteEditorScreen(
    onBack: () -> Unit,
    viewModel: NoteEditorViewModel = viewModel()
) {
    val context = LocalContext.current
    val settings = viewModel.settings

    var menuOpen by remember { mutableStateOf(false) }
    var categoryMenuOpen by remember { mutableStateOf(false) }
    var showNewCategory by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var showCreatePin by remember { mutableStateOf(false) }
    var showVerifyUnlock by remember { mutableStateOf(false) }
    val titleFocus = remember { FocusRequester() }

    DisposableEffect(Unit) {
        onDispose { viewModel.saveNow() }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        viewModel.saveNow()
    }
    LaunchedEffect(viewModel.loaded) {
        if (viewModel.loaded && viewModel.isNewNote) {
            titleFocus.requestFocus()
        }
    }

    val statusText = when (viewModel.saveStatus) {
        SaveStatus.PENDING -> "Menyimpan..."
        SaveStatus.SAVED -> "Tersimpan otomatis"
        SaveStatus.IDLE -> if (viewModel.isNewNote) "Catatan baru" else "Edit catatan"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        statusText,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleFavorite() }) {
                        Icon(
                            imageVector = if (viewModel.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Favorit",
                            tint = if (viewModel.isFavorite) StarColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { shareNote(context, viewModel.title, viewModel.content) }) {
                        Icon(Icons.Default.Share, contentDescription = "Bagikan")
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Salin isi catatan") },
                                leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                                onClick = {
                                    menuOpen = false
                                    copyNote(context, viewModel.title, viewModel.content)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (viewModel.isLocked) "Hapus kunci PIN" else "Kunci dengan PIN") },
                                leadingIcon = {
                                    Icon(
                                        if (viewModel.isLocked) Icons.Default.LockOpen else Icons.Default.Lock,
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    menuOpen = false
                                    if (viewModel.isLocked) {
                                        if (settings.hasPin()) {
                                            showVerifyUnlock = true
                                        } else {
                                            viewModel.updateLocked(false)
                                        }
                                    } else {
                                        if (settings.hasPin()) {
                                            viewModel.updateLocked(true)
                                            Toast.makeText(context, "Catatan dikunci", Toast.LENGTH_SHORT).show()
                                        } else {
                                            showCreatePin = true
                                        }
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Hapus catatan") },
                                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                                onClick = {
                                    menuOpen = false
                                    showDelete = true
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { inner ->
        if (viewModel.loaded) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner)
                    .consumeWindowInsets(inner)
                    .imePadding()
                    .padding(horizontal = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Box {
                        AssistChip(
                            onClick = { categoryMenuOpen = true },
                            label = { Text(viewModel.category) },
                            leadingIcon = {
                                Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        )
                        DropdownMenu(
                            expanded = categoryMenuOpen,
                            onDismissRequest = { categoryMenuOpen = false }
                        ) {
                            viewModel.categoryOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        viewModel.onCategoryChange(option)
                                        categoryMenuOpen = false
                                    }
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Kategori baru...") },
                                leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) },
                                onClick = {
                                    categoryMenuOpen = false
                                    showNewCategory = true
                                }
                            )
                        }
                    }
                    if (viewModel.isLocked) {
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Terkunci",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Text(
                    text = "Dibuat " + formatDateTime(viewModel.createdAt) +
                        "  |  Diubah " + formatDateTime(viewModel.updatedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                TextField(
                    value = viewModel.title,
                    onValueChange = viewModel::onTitleChange,
                    modifier = Modifier.fillMaxWidth().focusRequester(titleFocus),
                    placeholder = {
                        Text("Judul", style = MaterialTheme.typography.headlineSmall)
                    },
                    textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 3,
                    colors = borderlessFieldColors()
                )
                TextField(
                    value = viewModel.content,
                    onValueChange = viewModel::onContentChange,
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    placeholder = { Text("Tulis catatan di sini...") },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    colors = borderlessFieldColors()
                )
            }
        }
    }

    if (showNewCategory) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewCategory = false },
            title = { Text("Kategori baru") },
            text = {
                TextField(
                    value = name,
                    onValueChange = { name = it.take(24) },
                    singleLine = true,
                    placeholder = { Text("Nama kategori") }
                )
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        viewModel.onCategoryChange(name.trim())
                        showNewCategory = false
                    }
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showNewCategory = false }) { Text("Batal") } }
        )
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Hapus catatan?") },
            text = { Text("Catatan ini akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = {
                    showDelete = false
                    viewModel.delete { onBack() }
                }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("Batal") } }
        )
    }

    if (showCreatePin) {
        PinCreateDialog(
            title = "Buat PIN",
            onCreate = { pin ->
                settings.setPin(pin)
                viewModel.updateLocked(true)
                showCreatePin = false
                Toast.makeText(context, "Catatan dikunci", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showCreatePin = false }
        )
    }

    if (showVerifyUnlock) {
        PinVerifyDialog(
            title = "Hapus kunci catatan",
            verify = settings::verifyPin,
            onSuccess = {
                viewModel.updateLocked(false)
                showVerifyUnlock = false
                Toast.makeText(context, "Kunci dihapus", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showVerifyUnlock = false }
        )
    }
}

private fun shareNote(context: Context, title: String, content: String) {
    val text = buildNoteText(title, content)
    if (text.isBlank()) {
        Toast.makeText(context, "Catatan masih kosong", Toast.LENGTH_SHORT).show()
        return
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Bagikan catatan"))
}

private fun copyNote(context: Context, title: String, content: String) {
    val text = buildNoteText(title, content)
    if (text.isBlank()) {
        Toast.makeText(context, "Catatan masih kosong", Toast.LENGTH_SHORT).show()
        return
    }
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Catatan", text))
    Toast.makeText(context, "Disalin ke papan klip", Toast.LENGTH_SHORT).show()
}
