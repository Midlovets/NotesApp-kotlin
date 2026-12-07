package com.example.notesapp.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notesapp.data.repository.NoteUi
import com.example.notesapp.ui.theme.AppBackground
import com.example.notesapp.ui.theme.DarkCard
import com.example.notesapp.ui.theme.DarkSurface
import com.example.notesapp.ui.theme.GoldBorder
import com.example.notesapp.ui.theme.GoldBrush
import com.example.notesapp.ui.theme.GradientButton
import com.example.notesapp.ui.theme.NotesAppLogo
import com.example.notesapp.ui.theme.TextDark
import com.example.notesapp.ui.theme.TextGold
import com.example.notesapp.ui.theme.TextWhite
import com.example.notesapp.ui.theme.goldFieldColors
import com.example.notesapp.ui.viewmodel.NotesViewModel
import com.example.notesapp.util.MarkdownRenderer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 10 expanded semi-transparent card color styles with vibrant variety. */
private data class NoteCardStyle(
    val containerColor: Color,
    val titleColor: Color,
    val textColor: Color,
    val timeColor: Color
)

private val noteCardStyles = listOf(
    // 1. Warm Gold Amber Tint
    NoteCardStyle(
        containerColor = Color(0x6BFFD924),
        titleColor = Color(0xFFFFD924),
        textColor = Color(0xFFFFFFFF),
        timeColor = Color(0xFFFFC107)
    ),
    // 2. Soft Emerald Mint Tint
    NoteCardStyle(
        containerColor = Color(0x5910B981),
        titleColor = Color(0xFF6EE7B7),
        textColor = Color(0xFFFFFFFF),
        timeColor = Color(0xFF34D399)
    ),
    // 3. Electric Violet Purple Tint
    NoteCardStyle(
        containerColor = Color(0x618B5CF6),
        titleColor = Color(0xFFC084FC),
        textColor = Color(0xFFFFFFFF),
        timeColor = Color(0xFFE9D5FF)
    ),
    // 4. Ocean Sapphire Blue Tint
    NoteCardStyle(
        containerColor = Color(0x610284C7),
        titleColor = Color(0xFF38BDF8),
        textColor = Color(0xFFFFFFFF),
        timeColor = Color(0xFF7DD3FC)
    ),
    // 5. Crimson Coral Rose Tint
    NoteCardStyle(
        containerColor = Color(0x5BF43F5E),
        titleColor = Color(0xFFFDA4AF),
        textColor = Color(0xFFFFFFFF),
        timeColor = Color(0xFFFB7185)
    ),
    // 6. Sunburst Orange Ochre Tint
    NoteCardStyle(
        containerColor = Color(0x6BF97316),
        titleColor = Color(0xFFFDBA74),
        textColor = Color(0xFFFFFFFF),
        timeColor = Color(0xFFFB923C)
    ),
    // 7. Deep Indigo Royal Tint
    NoteCardStyle(
        containerColor = Color(0x616366F1),
        titleColor = Color(0xFFA5B4FC),
        textColor = Color(0xFFFFFFFF),
        timeColor = Color(0xFF818CF8)
    ),
    // 8. Bright Lime Jade Tint
    NoteCardStyle(
        containerColor = Color(0x5984CC16),
        titleColor = Color(0xFFA3E635),
        textColor = Color(0xFFFFFFFF),
        timeColor = Color(0xFFBEF264)
    ),
    // 9. Magenta Fuchsia Tint
    NoteCardStyle(
        containerColor = Color(0x5BD946EF),
        titleColor = Color(0xFFF0ABFC),
        textColor = Color(0xFFFFFFFF),
        timeColor = Color(0xFFE879F9)
    ),
    // 10. Rich Bronze Copper Tint
    NoteCardStyle(
        containerColor = Color(0x6BD4AF37),
        titleColor = Color(0xFFF7D070),
        textColor = Color(0xFFFFFFFF),
        timeColor = Color(0xFFE0A020)
    )
)

private fun getNoteCardStyle(index: Int): NoteCardStyle =
    noteCardStyles[index % noteCardStyles.size]

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    notesViewModel: NotesViewModel,
    userName: String = "",
    onOpenNote: (Long) -> Unit,
    onAddNote: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val categories by notesViewModel.categories.collectAsStateWithLifecycle()
    val allNotes by notesViewModel.notes.collectAsStateWithLifecycle()
    val filterState by notesViewModel.filter.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { notesViewModel.sync() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var noteToPermanentDelete by remember { mutableStateOf<Long?>(null) }

    // Filter notes based on selected bottom tab
    val displayedNotes = remember(allNotes, selectedTab) {
        when (selectedTab) {
            1 -> allNotes.filter { !it.isDeleted && it.isFavorite }
            2 -> allNotes.filter { it.isDeleted }
            else -> allNotes.filter { !it.isDeleted }
        }
    }

    AppBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = { NotesAppLogo() },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            },
            bottomBar = {
                BottomBarNav(
                    selectedTab = selectedTab,
                    onTabSelected = { tabIndex -> selectedTab = tabIndex },
                    onAddNote = onAddNote,
                    onOpenProfile = onOpenProfile
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Search bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = filterState.query,
                        onValueChange = { notesViewModel.setQuery(it) },
                        placeholder = { Text("Пошук нотаток...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextGold) },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        colors = goldFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Category chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        GoldFilterChip(
                            selected = filterState.selectedCategoryId == null,
                            label = "Всі",
                            onClick = { notesViewModel.selectCategory(null) }
                        )
                    }
                    items(categories) { category ->
                        GoldFilterChip(
                            selected = filterState.selectedCategoryId == category.id,
                            label = category.name,
                            onClick = { notesViewModel.selectCategory(category.id) }
                        )
                    }
                }

                if (displayedNotes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = when (selectedTab) {
                                    1 -> "Обраних нотаток немає"
                                    2 -> "Кошик порожній"
                                    else -> "Нотаток ще немає"
                                },
                                color = TextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = when (selectedTab) {
                                    1 -> "Натисніть зірочку на нотатці, щоб додати її в обране"
                                    2 -> "Тут будуть відображатися видалені нотатки"
                                    else -> "Натисніть олівець нижче, щоб додати першу нотатку"
                                },
                                color = TextWhite.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)
                            )
                            if (selectedTab == 0) {
                                GradientButton(text = "+ Нова нотатка", onClick = onAddNote)
                            }
                        }
                    }
                } else {
                    val featuredNote = displayedNotes.first()
                    val remainingNotes = displayedNotes.drop(1)

                    LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalItemSpacing = 12.dp,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Top Featured Note Card
                        item(span = StaggeredGridItemSpan.FullLine) {
                            FeaturedNoteCard(
                                note = featuredNote,
                                style = getNoteCardStyle(0),
                                isInTrash = selectedTab == 2,
                                onToggleFavorite = { notesViewModel.toggleFavorite(featuredNote.id, featuredNote.isFavorite) },
                                onDelete = {
                                    if (selectedTab == 2) {
                                        noteToPermanentDelete = featuredNote.id
                                    } else {
                                        notesViewModel.moveToTrash(featuredNote.id)
                                    }
                                },
                                onRestore = { notesViewModel.restoreFromTrash(featuredNote.id) },
                                onClick = { onOpenNote(featuredNote.id) }
                            )
                        }

                        // Staggered 2-column note grid with varied color styles and NO borders
                        itemsIndexed(remainingNotes, key = { _, note -> note.id }) { index, note ->
                            StaggeredNoteCard(
                                note = note,
                                style = getNoteCardStyle(index + 1),
                                isInTrash = selectedTab == 2,
                                onToggleFavorite = { notesViewModel.toggleFavorite(note.id, note.isFavorite) },
                                onDelete = {
                                    if (selectedTab == 2) {
                                        noteToPermanentDelete = note.id
                                    } else {
                                        notesViewModel.moveToTrash(note.id)
                                    }
                                },
                                onRestore = { notesViewModel.restoreFromTrash(note.id) },
                                onClick = { onOpenNote(note.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    noteToPermanentDelete?.let { noteId ->
        AlertDialog(
            onDismissRequest = { noteToPermanentDelete = null },
            title = { Text("Очистити нотатку?") },
            text = { Text("Цю нотатку буде остаточно видалено без можливості відновлення.") },
            confirmButton = {
                TextButton(onClick = {
                    notesViewModel.deletePermanently(noteId)
                    noteToPermanentDelete = null
                }) { Text("Видалити остаточно", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { noteToPermanentDelete = null }) { Text("Скасувати") }
            }
        )
    }
}

@Composable
private fun GoldFilterChip(selected: Boolean, label: String, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = DarkCard,
            labelColor = TextGold,
            selectedContainerColor = TextGold,
            selectedLabelColor = TextDark
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = GoldBorder,
            selectedBorderColor = TextGold
        )
    )
}

/** Featured top card with bright background color and crisp contrast text. */
@Composable
private fun FeaturedNoteCard(
    note: NoteUi,
    style: NoteCardStyle,
    isInTrash: Boolean,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    onRestore: () -> Unit,
    onClick: () -> Unit
) {
    val timeFormat = remember(note.updatedAt) { SimpleDateFormat("HH:mm • dd.MM", Locale.getDefault()) }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = style.containerColor)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${timeFormat.format(Date(note.updatedAt))}  Сьогодні",
                    color = style.timeColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                // Favorite star & Delete/Restore actions
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isInTrash) {
                        IconButton(onClick = onRestore, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Restore, contentDescription = "Відновити", tint = style.titleColor, modifier = Modifier.size(20.dp))
                        }
                    } else {
                        IconButton(onClick = onToggleFavorite, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = if (note.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = "Обране",
                                tint = if (note.isFavorite) Color(0xFFFEF08A) else style.titleColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = if (isInTrash) Icons.Filled.Delete else Icons.Outlined.DeleteOutline,
                            contentDescription = "Видалити",
                            tint = style.titleColor.copy(alpha = 0.8f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Text(
                text = note.title,
                color = style.titleColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )

            val plainText = MarkdownRenderer.toPlainText(note.content)
            if (plainText.isNotBlank()) {
                Text(
                    text = plainText,
                    color = style.textColor,
                    fontSize = 14.sp,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

/** Staggered 2-column note card with bright background color and crisp text. */
@Composable
private fun StaggeredNoteCard(
    note: NoteUi,
    style: NoteCardStyle,
    isInTrash: Boolean,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    onRestore: () -> Unit,
    onClick: () -> Unit
) {
    val timeFormat = remember(note.updatedAt) { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = style.containerColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${timeFormat.format(Date(note.updatedAt))} Нотатка",
                    color = style.timeColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                // Favorite star & Delete/Restore actions
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isInTrash) {
                        IconButton(onClick = onRestore, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Filled.Restore, contentDescription = "Відновити", tint = style.titleColor, modifier = Modifier.size(18.dp))
                        }
                    } else {
                        IconButton(onClick = onToggleFavorite, modifier = Modifier.size(28.dp)) {
                            Icon(
                                imageVector = if (note.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = "Обране",
                                tint = if (note.isFavorite) Color(0xFFFEF08A) else style.titleColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = if (isInTrash) Icons.Filled.Delete else Icons.Outlined.DeleteOutline,
                            contentDescription = "Видалити",
                            tint = style.titleColor.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Text(
                text = note.title,
                color = style.titleColor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )

            val plainText = MarkdownRenderer.toPlainText(note.content)
            if (plainText.isNotBlank()) {
                Text(
                    text = plainText,
                    color = style.textColor,
                    fontSize = 13.sp,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

/** Rounded bottom navigation container matching screenshot with floating pencil FAB shifted left & higher without clipping. */
@Composable
private fun BottomBarNav(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onAddNote: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Inner rounded navigation bar container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp))
                .background(DarkSurface)
                .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 76.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Home / All Notes
                IconButton(
                    onClick = { onTabSelected(0) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (selectedTab == 0) Icons.Filled.Home else Icons.Outlined.Home,
                        contentDescription = "Головна",
                        tint = if (selectedTab == 0) TextGold else TextWhite.copy(alpha = 0.65f),
                        modifier = Modifier.size(31.dp)
                    )
                }

                // 2. Favorites (Star)
                IconButton(
                    onClick = { onTabSelected(1) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (selectedTab == 1) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = "Обране",
                        tint = if (selectedTab == 1) TextGold else TextWhite.copy(alpha = 0.65f),
                        modifier = Modifier.size(31.dp)
                    )
                }

                // 3. Trash / Deleted (Delete)
                IconButton(
                    onClick = { onTabSelected(2) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (selectedTab == 2) Icons.Filled.Delete else Icons.Outlined.DeleteOutline,
                        contentDescription = "Видалені",
                        tint = if (selectedTab == 2) TextGold else TextWhite.copy(alpha = 0.65f),
                        modifier = Modifier.size(31.dp)
                    )
                }

                // 4. Settings / Profile
                IconButton(
                    onClick = {
                        onTabSelected(3)
                        onOpenProfile()
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (selectedTab == 3) Icons.Filled.Settings else Icons.Outlined.Settings,
                        contentDescription = "Налаштування",
                        tint = if (selectedTab == 3) TextGold else TextWhite.copy(alpha = 0.65f),
                        modifier = Modifier.size(31.dp)
                    )
                }
            }
        }

        // Floating Gold Gradient Pencil Action Button (larger, shifted left, floating higher, unclipped)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 16.dp)
                .offset(y = (-18).dp)
                .size(72.dp)
                .clip(CircleShape)
                .background(GoldBrush)
                .clickable(onClick = onAddNote),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = "Нова нотатка",
                tint = TextDark,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}
