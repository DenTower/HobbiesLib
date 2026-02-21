package com.example.hobbieslib.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.hobbieslib.data.db.MediaItem
import com.example.hobbieslib.data.db.MediaType
import com.example.hobbieslib.data.db.Status

/**
 * Состояние нижней панели редактирования.
 *
 * sealed class — это тип, который может иметь только перечисленные варианты.
 * Это удобно для UI-состояний.
 */
sealed class SheetState {

    // Панель скрыта
    object Hidden : SheetState()

    // Режим создания нового элемента
    object Create : SheetState()

    // Режим редактирования существующего элемента
    data class Edit(val item: MediaItem) : SheetState()
}


/**
 * BottomSheet — всплывающая панель снизу.
 *
 * @OptIn — нужен потому что ModalBottomSheet пока experimental API.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditSheet(
    state: SheetState,   // текущее состояние панели
    vm: MediaViewModel,  // ViewModel с логикой
    onClose: () -> Unit  // callback закрытия
) {

    /**
     * Если состояние Hidden — не показываем UI.
     */
    if (state is SheetState.Hidden) return


    // Если режим Edit — получаем редактируемый элемент
    val editingItem = (state as? SheetState.Edit)?.item

    // Флаг режима редактирования
    val isEdit = editingItem != null


    /**
     * ModalBottomSheet — компонент Material3,
     * который показывает выплывающее окно шторку снизу экрана.
     */
    ModalBottomSheet(onDismissRequest = onClose) {


        /**
         * Локальные состояния формы.
         *
         * ?: — если null → используем значения по умолчанию.
         */

        var title by remember { mutableStateOf(editingItem?.title ?: "") }
        var type by remember { mutableStateOf(editingItem?.type ?: MediaType.BOOK) }
        var status by remember { mutableStateOf(editingItem?.status ?: Status.PLANNED) }
        var progress by remember { mutableStateOf(editingItem?.progress ?: "") }
        var rating by remember { mutableStateOf(editingItem?.rating ?: 0) }
        var comment by remember { mutableStateOf(editingItem?.comment ?: "") }


        // Основной контейнер формы
        Column(
            Modifier
                .padding(16.dp)     // внутренние отступы
                .fillMaxWidth()     // растянуть на ширину экрана
                .imePadding()       // поднимает UI над клавиатурой
        ) {

            // Заголовок формы
            Text(
                if (isEdit) "Редактирование" else "Создание",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(12.dp))


            // Поле ввода названия
            OutlinedTextField(
                value = title,
                onValueChange = { title = it }, // обновляем state при вводе
                label = { Text("Название") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))


            // Строка с выпадающими списками
            Row {

                // DropdownSelector - реализован ниже
                // Выбор типа медиа
                DropdownSelector("Тип", MediaType.entries.toList(), type) {
                    type = it
                }

                Spacer(Modifier.width(12.dp))

                // Выбор статуса
                DropdownSelector("Статус", Status.entries.toList(), status) {

                    status = it

                    // если статус сменился — очищаем невалидные поля
                    if (it != Status.IN_PROGRESS) progress = ""
                    if (it != Status.DONE) rating = 0
                }
            }

            Spacer(Modifier.height(12.dp))


            /**
             * Условный UI.
             *
             * Compose позволяет писать if прямо внутри UI.
             * Если условие false — элемент просто не рисуется.
             */
            if (status == Status.IN_PROGRESS) {

                OutlinedTextField(
                    value = progress,
                    onValueChange = { progress = it },
                    label = { Text("Прогресс") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))
            }


            // Блок рейтинга
            if (status == Status.DONE) {

                Text("Оценка")

                Row {
                    (1..5).forEach {

                        // Кнопка звезды
                        IconButton({ rating = it }) {

                            // закрашенная или пустая звезда
                            Text(if (it <= rating) "⭐" else "☆")
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
            }


            // Поле комментария
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Комментарий") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))


            // Кнопки действий
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {


                // Кнопка удаления показывается только в режиме редактирования
                if (isEdit) {
                    Button(
                        onClick = {
                            vm.delete(editingItem!!) // удаляем
                            onClose() // закрываем sheet
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Удалить")
                    }
                }


                // Кнопка сохранения / создания
                Button(
                    onClick = {

                        /**
                         * Создаём объект MediaItem из введённых данных.
                         *
                         * Если редактирование → используем старый id
                         * Если создание → id = 0 (Room создаст новый)
                         */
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


                        // Вызываем нужную операцию ViewModel
                        if (isEdit)
                            vm.update(newItem)
                        else
                            vm.add(newItem)

                        // Закрываем панель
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


/**
 * Универсальный dropdown компонент.
 *
 * <T> — generic тип.
 * Можно использовать для любого списка значений.
 */
@Composable
fun <T> DropdownSelector(
    label: String,
    list: List<T>,
    selected: T,
    onSelect: (T) -> Unit
) {

    // состояние раскрытия меню
    var expanded by remember { mutableStateOf(false) }

    Box {

        // Кнопка открытия меню
        OutlinedButton(onClick = { expanded = true }) {
            Text("$label: $selected")
        }

        // Выпадающее меню
        DropdownMenu(expanded, { expanded = false }) {

            list.forEach {

                DropdownMenuItem(
                    text = { Text(it.toString()) },

                    onClick = {
                        onSelect(it)   // сообщаем выбранный элемент
                        expanded = false
                    }
                )
            }
        }
    }
}