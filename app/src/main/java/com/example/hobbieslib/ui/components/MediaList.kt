package com.example.hobbieslib.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import com.example.hobbieslib.data.db.MediaItem
import com.example.hobbieslib.ui.MediaViewModel

// Список карточек MediaCard
@Composable
fun MediaList(vm: MediaViewModel, onEdit: (MediaItem) -> Unit) {

    // Подписка на поток данных из ViewModel
    val list by vm.filteredItems.collectAsState()

    /**
     * LazyColumn
     * Рендерит только видимые элементы → экономия памяти.
     * Работает скролл
     */
    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {

        // items — создаёт элементы списка
        items(list, key = { it.id }) {

            // каждая строка — карточка
            MediaCard(it) {

                // при клике вызываем callback редактирования
                onEdit(it)
            }
        }
    }
}