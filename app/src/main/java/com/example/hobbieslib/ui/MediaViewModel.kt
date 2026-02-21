package com.example.hobbieslib.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hobbieslib.data.MediaRepository
import com.example.hobbieslib.data.db.MediaItem
import com.example.hobbieslib.data.db.MediaType
import com.example.hobbieslib.data.db.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// Аннотация говорит библиотеке DI (Hilt):
// "Создай этот класс автоматически и внедри зависимости"
@HiltViewModel
class MediaViewModel @Inject constructor(

    // Репозиторий — слой доступа к данным (БД, API и т.п.)
    private val repo: MediaRepository

) : ViewModel() { // ViewModel — класс для хранения состояния UI

    /**
     * Flow со всеми элементами из репозитория.
     * Flow = поток данных, который может обновляться со временем.
     */
    private val itemsFlow = repo.items


    // ---------------- STATE UI ----------------

    /**
     * mutableStateOf — специальный observable state для Compose.
     * Когда значение меняется → UI автоматически перерисовывается.
     */

    // выбранная вкладка
    var selectedTab by mutableStateOf(Tab.ALL)

    // фильтр статуса (nullable = может быть "без фильтра")
    var filterStatus by mutableStateOf<Status?>(null)

    // фильтр рейтинга
    var filterRating by mutableStateOf<Int?>(null)

    // строка поиска
    var searchQuery by mutableStateOf("")

    // тип сортировки
    var sortType by mutableStateOf(SortType.TITLE)



    // ---------------- ФИЛЬТРАЦИЯ СПИСКА ----------------

    /**
     * snapshotFlow —
     * превращает обычные Compose state переменные
     * в Flow поток.
     *
     * То есть:
     * если пользователь меняет фильтр →
     * Flow автоматически испускает новое значение.
     */
    val filteredItems = snapshotFlow {

        // объединяем все фильтры в один объект
        FilterState(
            selectedTab,
            filterStatus,
            filterRating,
            searchQuery,
            sortType
        )
    }

        /**
         * combine — объединяет два Flow:
         * 1) фильтры
         * 2) список элементов
         *
         * Любое изменение любого из них →
         * выполняется блок ниже
         */
        .combine(itemsFlow) { filter, list ->

            list

                // поиск по названию
                .filter {
                    it.title.contains(filter.search, true)
                }

                // фильтр по вкладке
                .filter {
                    when (filter.tab) {
                        Tab.ALL -> true
                        Tab.BOOKS -> it.type == MediaType.BOOK
                        Tab.MOVIES -> it.type == MediaType.MOVIE
                        Tab.SERIES -> it.type == MediaType.SERIES
                    }
                }

                // фильтр по статусу
                .filter {
                    filter.status?.let { s ->
                        it.status == s
                    } ?: true
                }

                // фильтр по рейтингу
                .filter {
                    filter.rating?.let { r ->
                        it.rating == r
                    } ?: true
                }

                // сортировка
                .let {
                    when (filter.sort) {

                        // сортировка по названию
                        SortType.TITLE ->
                            it.sortedBy { m -> m.title }

                        // сортировка по рейтингу
                        SortType.RATING ->
                            it.sortedByDescending { m -> m.rating ?: 0 }

                        // сортировка по статусу
                        SortType.STATUS ->
                            it.sortedBy { m -> m.status.ordinal }
                    }
                }

        }

        /**
         * stateIn —
         * превращает Flow → StateFlow
         * чтобы UI мог подписаться.
         */
        .stateIn(

            // scope жизненного цикла ViewModel
            viewModelScope,

            // пока есть подписчики — работаем
            SharingStarted.WhileSubscribed(5000),

            // стартовое значение
            emptyList()
        )



    // ---------------- CRUD операции ----------------

    /**
     * launch — запуск корутины.
     * Нужен потому что операции БД должны выполняться асинхронно.
     */

    fun add(item: MediaItem) =
        viewModelScope.launch {
            repo.add(item)
        }

    fun update(item: MediaItem) =
        viewModelScope.launch {
            repo.update(item)
        }

    fun delete(item: MediaItem) =
        viewModelScope.launch {
            repo.delete(item)
        }
}

// объединение всех фильтров
data class FilterState(
    val tab: Tab,
    val status: Status?,
    val rating: Int?,
    val search: String,
    val sort: SortType
)

// Enums — перечисления
enum class Tab { ALL, BOOKS, MOVIES, SERIES }
enum class SortType { TITLE, RATING, STATUS }