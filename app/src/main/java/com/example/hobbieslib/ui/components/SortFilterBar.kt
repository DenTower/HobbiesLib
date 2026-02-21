package com.example.hobbieslib.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import com.example.hobbieslib.data.db.Status
import com.example.hobbieslib.data.db.symbol
import com.example.hobbieslib.ui.MediaViewModel
import com.example.hobbieslib.ui.SortType

@Composable
fun SortAndFilterBar(vm: MediaViewModel) {

    // локальное состояние — открыт ли блок фильтров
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


            // создаём кнопку для каждого типа сортировки
            SortType.entries.forEach {

                FilterChip(
                    selected = vm.sortType == it,
                    onClick = { vm.sortType = it },
                    label = { Text(it.name) }
                )

                Spacer(Modifier.width(6.dp))
            }

            // растягиваем пустое пространство
            Spacer(Modifier.weight(1f))


            // кнопка раскрытия фильтров
            IconButton(onClick = { showFilters = !showFilters }) {

                // плавная анимация вращения
                val rotation by animateFloatAsState(
                    if(showFilters) 90f else 0f
                )

                Icon(
                    Icons.Default.Menu,
                    contentDescription = null,
                    modifier = Modifier.rotate(rotation)
                )
            }
        }


        // AnimatedVisibility — показывает/скрывает с анимацией
        AnimatedVisibility(showFilters) {

            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                // Простой разделитель - горизонтальная линия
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

        // выбор фильтра по статусу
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

        // выбор фильтра по рейтингу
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

