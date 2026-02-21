package com.example.hobbieslib.ui

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.hobbieslib.ui.components.MediaList
import com.example.hobbieslib.ui.components.SearchBar
import com.example.hobbieslib.ui.components.SortAndFilterBar
import com.example.hobbieslib.ui.components.TopTabs

@Composable
fun HomeScreen(
    vm: MediaViewModel = hiltViewModel()
) {

    /**
     * Состояние BottomSheet (нижней панели редактирования).
     *
     * remember — сохраняет значение между перерисовками UI.
     * mutableStateOf — observable состояние, при изменении которого UI перерисуется.
     */
    var sheetState by remember { mutableStateOf<SheetState>(SheetState.Hidden) }

    /**
     * Scaffold — базовый layout Material-дизайна.
     * Он предоставляет стандартную структуру:
     * - FAB - Плавающая кнопка действия
     * - TopBar
     * - BottomBar
     * - контент
     */
    Scaffold(

        // Плавающая кнопка действия (Floating Action Button)
        floatingActionButton = {
            FloatingActionButton(

                // При нажатии открываем sheet создания элемента
                onClick = { sheetState = SheetState.Create },

                // Цвет фона кнопки
                containerColor = MaterialTheme.colorScheme.primary,

                // Цвет содержимого кнопки
                contentColor = Color.Black
            ) {
                // Текст внутри кнопки
                Text("+")
            }
        }
    ) { padding ->

        /**
         * padding — внутренние отступы Scaffold.
         * иначе UI может залезть под системные элементы.
         */

        // Обёртка, закрывающая клавиатуру при нажатии вне поля ввода
        DismissKeyboardWrapper {

            // Column — вертикальный контейнер (аналог LinearLayout vertical)
            Column(Modifier.padding(padding)) {

                // Верхние вкладки (Все / Книги / Фильмы / Сериалы)
                TopTabs(vm)

                // Поле поиска
                SearchBar(vm)

                // Панель сортировки и фильтров
                SortAndFilterBar(vm)

                /**
                 * Список элементов.
                 *
                 * при клике на карточку получаем элемент списка и открываем sheet редактирования.
                 */
                MediaList(vm, onEdit = {
                    sheetState = SheetState.Edit(it)
                })
            }
        }
    }

    /**
     * Нижняя панель редактирования.
     *
     * Вынесена вне Scaffold,
     * потому что она должна отображаться поверх всего UI.
     */
    EditSheet(sheetState, vm) {

        // Закрытие панели
        sheetState = SheetState.Hidden
    }
}


/**
 * Обёртка, скрывающая клавиатуру при нажатии вне поля ввода.
 *
 * Частая UX-практика в мобильных приложениях.
 */
@Composable
fun DismissKeyboardWrapper(content: @Composable () -> Unit) {

    // Менеджер фокуса — управляет тем,
    // какой элемент сейчас активен (например TextField)
    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier

            // Занимает весь экран
            .fillMaxSize()

            /**
             * pointerInput — низкоуровневый обработчик касаний.
             * detectTapGestures — слушает нажатия.
             */
            .pointerInput(Unit) {
                detectTapGestures {

                    // Сбрасываем фокус → клавиатура скрывается
                    focusManager.clearFocus()
                }
            }
    ) {
        // Отображаем переданный UI внутри обёртки
        content()
    }
}