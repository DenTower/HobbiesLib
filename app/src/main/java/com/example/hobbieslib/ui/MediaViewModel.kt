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

@HiltViewModel
class MediaViewModel @Inject constructor(
    private val repo: MediaRepository
) : ViewModel() {

    private val itemsFlow = repo.items

    var selectedTab by mutableStateOf(Tab.ALL)
    var filterStatus by mutableStateOf<Status?>(null)
    var filterRating by mutableStateOf<Int?>(null)
    var searchQuery by mutableStateOf("")
    var sortType by mutableStateOf(SortType.TITLE)

    val filteredItems = snapshotFlow {
        FilterState(
            selectedTab,
            filterStatus,
            filterRating,
            searchQuery,
            sortType
        )
    }
        .combine(itemsFlow) { filter, list ->

            list
                .filter {
                    it.title.contains(filter.search, true)
                }
                .filter {
                    when (filter.tab) {
                        Tab.ALL -> true
                        Tab.BOOKS -> it.type == MediaType.BOOK
                        Tab.MOVIES -> it.type == MediaType.MOVIE
                        Tab.SERIES -> it.type == MediaType.SERIES
                    }
                }
                .filter { filter.status?.let { s -> it.status == s } ?: true }
                .filter { filter.rating?.let { r -> it.rating == r } ?: true }
                .let {
                    when (filter.sort) {
                        SortType.TITLE -> it.sortedBy { m -> m.title }
                        SortType.RATING -> it.sortedByDescending { m -> m.rating ?: 0 }
                        SortType.STATUS -> it.sortedBy { m -> m.status.ordinal }
                    }
                }

        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    fun add(item: MediaItem) =
        viewModelScope.launch { repo.add(item) }

    fun update(item: MediaItem) =
        viewModelScope.launch { repo.update(item) }

    fun delete(item: MediaItem) =
        viewModelScope.launch { repo.delete(item) }
}

data class FilterState(
    val tab: Tab,
    val status: Status?,
    val rating: Int?,
    val search: String,
    val sort: SortType
)

enum class Tab { ALL, BOOKS, MOVIES, SERIES }
enum class SortType { TITLE, RATING, STATUS }