package com.example.notesapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.FormatClear
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notesapp.data.repository.ReferenceResult
import com.example.notesapp.ui.theme.AppBackground
import com.example.notesapp.ui.theme.DarkCard
import com.example.notesapp.ui.theme.GoldBorder
import com.example.notesapp.ui.theme.TextGold
import com.example.notesapp.ui.theme.TextWhite
import com.example.notesapp.ui.theme.goldFieldColors
import com.example.notesapp.ui.viewmodel.NotesViewModel
import com.example.notesapp.util.MarkdownFormatting
import com.example.notesapp.util.MarkdownRenderer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditScreen(
    noteId: Long?,
    notesViewModel: NotesViewModel,
    onDone: () -> Unit
) {
    val categories by notesViewModel.categories.collectAsStateWithLifecycle()

    var title by remember { mutableStateOf("") }
    var contentField by remember { mutableStateOf(TextFieldValue("")) }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(noteId == null) }
    var previewMode by remember { mutableStateOf(false) }
    var reference by remember { mutableStateOf<ReferenceResult?>(null) }
    var referenceLoading by remember { mutableStateOf(false) }

    LaunchedEffect(noteId) {
        if (noteId != null) {
            val note = notesViewModel.getNote(noteId)
            if (note != null) {
                title = note.title
                contentField = TextFieldValue(note.content)
                selectedCategoryId = note.categoryId
            }
            loaded = true
        }
    }

    val selectedCategoryName = categories.find { it.id == selectedCategoryId }?.name ?: "Без категорії"

    AppBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text(if (noteId == null) "Нова нотатка" else "Редагування", color = TextGold) },
                    navigationIcon = {
                        IconButton(onClick = onDone) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = TextGold)
                        }
                    },
                    actions = {
                        IconButton(onClick = { previewMode = !previewMode }) {
                            Icon(
                                if (previewMode) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (previewMode) "Редагувати" else "Перегляд",
                                tint = TextGold
                            )
                        }
                        if (noteId != null) {
                            IconButton(onClick = { showDeleteConfirm = true }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Видалити", tint = TextGold)
                            }
                        }
                        IconButton(onClick = {
                            notesViewModel.saveNote(noteId, title, contentField.text, selectedCategoryId) { error ->
                                if (error != null) {
                                    errorMessage = error
                                } else {
                                    onDone()
                                }
                            }
                        }) {
                            Icon(Icons.Filled.Check, contentDescription = "Зберегти", tint = TextGold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->
            if (loaded) {
                Column(modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Заголовок", fontWeight = FontWeight.Bold) },
                        placeholder = { Text("Введіть заголовок...", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextGold.copy(alpha = 0.4f)) },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextGold
                        ),
                        colors = goldFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp)
                    )

                    ExposedDropdownMenuBox(
                        expanded = categoryMenuExpanded,
                        onExpandedChange = { categoryMenuExpanded = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        OutlinedTextField(
                            value = selectedCategoryName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Категорія") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryMenuExpanded) },
                            colors = goldFieldColors(),
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        DropdownMenu(
                            expanded = categoryMenuExpanded,
                            onDismissRequest = { categoryMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Без категорії") },
                                onClick = {
                                    selectedCategoryId = null
                                    categoryMenuExpanded = false
                                }
                            )
                            categories.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category.name) },
                                    onClick = {
                                        selectedCategoryId = category.id
                                        categoryMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    ReferenceLookup(
                        loading = referenceLoading,
                        enabled = title.isNotBlank(),
                        result = reference,
                        onLookup = {
                            referenceLoading = true
                            reference = null
                            notesViewModel.lookupReference(title) { found ->
                                reference = found
                                referenceLoading = false
                            }
                        },
                        onInsert = { found ->
                            val source = found.url?.let { "\n\nДжерело: $it" }.orEmpty()
                            val text = contentField.text + "\n\n" + found.summary + source
                            contentField = TextFieldValue(text.trimStart('\n'))
                            reference = null
                        },
                        onDismiss = { reference = null }
                    )

                    if (!previewMode) {
                        FormattingToolbar(
                            value = contentField,
                            onValueChange = { contentField = it },
                            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                        )

                        OutlinedTextField(
                            value = contentField,
                            onValueChange = { contentField = it },
                            label = { Text("Текст нотатки") },
                            colors = goldFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    } else {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(top = 10.dp, bottom = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkCard),
                            border = BorderStroke(1.dp, GoldBorder)
                        ) {
                            Text(
                                text = MarkdownRenderer.render(contentField.text),
                                color = TextWhite,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(16.dp)
                            )
                        }
                    }

                    errorMessage?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && noteId != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Видалити нотатку?") },
            text = { Text("Цю дію неможливо скасувати.") },
            confirmButton = {
                TextButton(onClick = {
                    notesViewModel.moveToTrash(noteId)
                    showDeleteConfirm = false
                    onDone()
                }) { Text("Видалити", color = TextGold) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Скасувати") }
            }
        )
    }
}

/** Toolbar mirroring the original web editor's bold/italic/underline/header/list controls. */
@Composable
private fun FormattingToolbar(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        border = BorderStroke(1.dp, GoldBorder)
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 4.dp)
        ) {
            FormatIconButton(Icons.Filled.FormatBold, "Жирний") {
                onValueChange(MarkdownFormatting.wrapSelection(value, "**"))
            }
            FormatIconButton(Icons.Filled.FormatItalic, "Курсив") {
                onValueChange(MarkdownFormatting.wrapSelection(value, "_"))
            }
            FormatIconButton(Icons.Filled.FormatUnderlined, "Підкреслений") {
                onValueChange(MarkdownFormatting.wrapSelection(value, "__"))
            }
            Spacer(modifier = Modifier.width(4.dp))
            FormatTextButton("H1") {
                onValueChange(MarkdownFormatting.prefixLines(value, "# "))
            }
            FormatTextButton("H2") {
                onValueChange(MarkdownFormatting.prefixLines(value, "## "))
            }
            FormatTextButton("H3") {
                onValueChange(MarkdownFormatting.prefixLines(value, "### "))
            }
            Spacer(modifier = Modifier.width(4.dp))
            FormatIconButton(Icons.Filled.FormatListBulleted, "Маркірований список") {
                onValueChange(MarkdownFormatting.prefixLines(value, "* "))
            }
            FormatIconButton(Icons.Filled.FormatListNumbered, "Нумерований список") {
                onValueChange(MarkdownFormatting.prefixLines(value, "", numbered = true))
            }
            FormatTextButton("—") {
                onValueChange(MarkdownFormatting.prefixLines(value, "- "))
            }
            Spacer(modifier = Modifier.width(4.dp))
            FormatIconButton(Icons.Filled.FormatClear, "Очистити форматування") {
                onValueChange(MarkdownFormatting.clearFormatting(value))
            }
        }
    }
}

@Composable
private fun FormatIconButton(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(icon, contentDescription = description, tint = TextGold)
    }
}

@Composable
private fun FormatTextButton(label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Text(label, color = TextGold, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
    }
}

/**
 * Reference from Wikipedia (third-party service) for the note title: shows a short summary
 * that can be inserted into the note. Without network the result is "unavailable".
 */
@Composable
private fun ReferenceLookup(
    loading: Boolean,
    enabled: Boolean,
    result: ReferenceResult?,
    onLookup: () -> Unit,
    onInsert: (ReferenceResult.Found) -> Unit,
    onDismiss: () -> Unit
) {
    TextButton(onClick = onLookup, enabled = enabled && !loading) {
        Text(if (loading) "Шукаю у Вікіпедії..." else "Довідка з Вікіпедії за заголовком", color = TextGold)
    }
    when (result) {
        is ReferenceResult.Found -> Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkCard),
            border = BorderStroke(1.dp, GoldBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(result.title, color = TextGold, fontWeight = FontWeight.Bold)
                Text(
                    text = result.summary,
                    color = TextWhite,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .heightIn(max = 120.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(top = 4.dp)
                )
                Row {
                    TextButton(onClick = { onInsert(result) }) { Text("Вставити в нотатку", color = TextGold) }
                    TextButton(onClick = onDismiss) { Text("Закрити") }
                }
            }
        }
        ReferenceResult.NotFound -> Text(
            "Статтю з такою назвою не знайдено.",
            color = TextWhite,
            modifier = Modifier.padding(start = 12.dp, bottom = 4.dp)
        )
        ReferenceResult.Unavailable -> Text(
            "Довідка недоступна: перевірте з’єднання з інтернетом.",
            color = TextWhite,
            modifier = Modifier.padding(start = 12.dp, bottom = 4.dp)
        )
        null -> Unit
    }
}
