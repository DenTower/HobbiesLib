package com.example.hobbieslib.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.hobbieslib.data.db.MediaItem
import com.example.hobbieslib.data.db.MediaType
import com.example.hobbieslib.data.db.Status
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    vm: MediaViewModel = hiltViewModel()
) {

    var sheetState by remember { mutableStateOf<SheetState>(SheetState.Hidden) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { sheetState = SheetState.Create },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.Black
            ) {
                Text("+")
            }
        }
    ) { padding ->
        DismissKeyboardWrapper {
            Column(Modifier.padding(padding)) {

                TopTabs(vm)
                SearchBar(vm)
                SortAndFilterBar(vm)
                MediaList(vm) {
                    sheetState = SheetState.Edit(it)
                }
            }

        }
    }

    EditSheet(sheetState, vm) {
        sheetState = SheetState.Hidden
    }
}

@Composable
fun DismissKeyboardWrapper(content: @Composable () -> Unit) {
    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures {
                    focusManager.clearFocus()
                }
            }
    ) {
        content()
    }
}

@Composable
fun TopTabs(vm: MediaViewModel) {
    val tabs = listOf("Все", "Книги", "Фильмы", "Сериалы")

    TabRow(
        selectedTabIndex = vm.selectedTab.ordinal,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        divider = {}
    ) {
        tabs.forEachIndexed { index, title ->
            Tab(
                selected = vm.selectedTab.ordinal == index,
                onClick = { vm.selectedTab = Tab.entries.toTypedArray()[index] },
                text = { Text(title) }
            )
        }
    }
}

@Composable
fun SearchBar(vm: MediaViewModel) {

    Column {

        OutlinedTextField(
            value = vm.searchQuery,
            onValueChange = { vm.searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
fun SortAndFilterBar(vm: MediaViewModel) {

    var showFilters by remember { mutableStateOf(false) }

    Column {

        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text("Сортировка:")

            Spacer(Modifier.width(8.dp))

            SortType.entries.forEach {
                FilterChip(
                    selected = vm.sortType == it,
                    onClick = { vm.sortType = it },
                    label = { Text(it.name) }
                )
                Spacer(Modifier.width(6.dp))
            }

            Spacer(Modifier.weight(1f))

            IconButton(onClick = { showFilters = !showFilters }) {
                val rotation by animateFloatAsState(if(showFilters) 90f else 0f)

                Icon(
                    Icons.Default.Menu,
                    contentDescription = null,
                    modifier = Modifier.rotate(rotation)
                )
            }
        }


        AnimatedVisibility(showFilters) {

            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {

                HorizontalDivider()

                Filters(vm)

                HorizontalDivider()
            }
        }
    }
}

@Composable
fun Filters(vm: MediaViewModel) {

    Column {

        Text("Статус")

        Row {
            listOf(null, Status.PLANNED, Status.IN_PROGRESS, Status.DONE)
                .forEach { status ->

                    FilterChip(
                        selected = vm.filterStatus == status,
                        onClick = { vm.filterStatus = status },
                        label = {
                            Text(
                                when (status) {
                                    null -> "Все"
                                    else -> status.symbol()
                                }
                            )
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = vm.filterStatus == status,
                            selected = vm.filterStatus == status,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
        }

        Spacer(Modifier.height(8.dp))

        Text("Оценка")

        Row {
            listOf(null, 1, 2, 3, 4, 5)
                .forEach { rating ->

                    FilterChip(
                        selected = vm.filterRating == rating,
                        onClick = { vm.filterRating = rating },
                        label = {
                            Text(
                                rating?.let { "$it ⭐" } ?: "Все"
                            )
                        }
                    )
                }
        }
    }
}

@Composable
fun MediaList(vm: MediaViewModel, onEdit: (MediaItem) -> Unit) {

    val list by vm.filteredItems.collectAsState()

    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        items(list, key = { it.id }) {
            MediaCard(it) {
                onEdit(it)
            }
        }
    }
}

@Composable
fun MediaCard(
    item: MediaItem,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(0.dp),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline
        ),
        onClick = onClick
    ) {

        Row(
            Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Text("Статус: ${item.status.symbol()}")

                item.progress?.let {
                    Text("Остановился на: $it")
                }

                item.rating?.let {
                    Text("Оценка: " + "⭐".repeat(it))
                }

                item.comment?.let {
                    Text(it)
                }
            }

            Spacer(Modifier.width(12.dp))

            AsyncImage(
                model = item.imageUri,
                contentDescription = null,
                modifier = Modifier
                    .width(80.dp)
                    .height(120.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditSheet(
    state: SheetState,
    vm: MediaViewModel,
    onClose: () -> Unit
) {
    if (state is SheetState.Hidden) return

    val editingItem = (state as? SheetState.Edit)?.item
    val isEdit = editingItem != null

    ModalBottomSheet(onDismissRequest = onClose) {

        var title by remember { mutableStateOf(editingItem?.title ?: "") }
        var type by remember { mutableStateOf(editingItem?.type ?: MediaType.BOOK) }
        var status by remember { mutableStateOf(editingItem?.status ?: Status.PLANNED) }
        var progress by remember { mutableStateOf(editingItem?.progress ?: "") }
        var rating by remember { mutableStateOf(editingItem?.rating ?: 0) }
        var comment by remember { mutableStateOf(editingItem?.comment ?: "") }

        Column(
            Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .imePadding()
        ) {

            Text(
                if (isEdit) "Редактирование" else "Создание",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Название") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            Row {
                DropdownSelector("Тип", MediaType.entries.toList(), type) { type = it }
                Spacer(Modifier.width(12.dp))
                DropdownSelector("Статус", Status.entries.toList(), status) {
                    status = it
                    if (it != Status.IN_PROGRESS) progress = ""
                    if (it != Status.DONE) rating = 0
                }
            }

            Spacer(Modifier.height(12.dp))

            if (status == Status.IN_PROGRESS) {
                OutlinedTextField(
                    value = progress,
                    onValueChange = { progress = it },
                    label = { Text("Прогресс") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
            }

            if (status == Status.DONE) {
                Text("Оценка")
                Row {
                    (1..5).forEach {
                        IconButton({ rating = it }) {
                            Text(if (it <= rating) "⭐" else "☆")
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Комментарий") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                if (isEdit) {
                    Button(
                        onClick = {
                            vm.delete(editingItem!!)
                            onClose()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Удалить")
                    }
                }

                Button(
                    onClick = {

                        val newItem = MediaItem(
                            id = editingItem?.id ?: 0,
                            title = title,
                            type = type,
                            status = status,
                            progress = if (status == Status.IN_PROGRESS) progress else null,
                            rating = if (status == Status.DONE) rating else null,
                            comment = comment,
                            imageUri = editingItem?.imageUri
                        )

                        if (isEdit)
                            vm.update(newItem)
                        else
                            vm.add(newItem)

                        onClose()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isEdit) "Сохранить" else "Создать")
                }
            }
        }
    }
}

@Composable
fun <T> DropdownSelector(
    label: String,
    list: List<T>,
    selected: T,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text("$label: $selected")
        }

        DropdownMenu(expanded, { expanded = false }) {
            list.forEach {
                DropdownMenuItem(
                    text = { Text(it.toString()) },
                    onClick = {
                        onSelect(it)
                        expanded = false
                    }
                )
            }
        }
    }
}

sealed class SheetState {
    object Hidden : SheetState()
    object Create : SheetState()
    data class Edit(val item: MediaItem) : SheetState()
}

fun Status.symbol(): String =
    when (this) {
        Status.PLANNED -> "☆"
        Status.IN_PROGRESS -> "▶"
        Status.DONE -> "✔"
    }