package com.poolyas.mynote.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.poolyas.mynote.NotepadApp
import com.poolyas.mynote.data.AppSettings
import com.poolyas.mynote.data.Note
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NoteListUiState(
    val notes: List<Note> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val favoritesOnly: Boolean = false,
    val newestFirst: Boolean = true,
    val totalCount: Int = 0
)

class NoteListViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as NotepadApp
    private val repository = app.repository
    val settings: AppSettings = app.settings

    var query by mutableStateOf("")
        private set

    private val selectedCategory = MutableStateFlow<String?>(null)
    private val favoritesOnly = MutableStateFlow(false)

    val uiState: StateFlow<NoteListUiState> = combine(
        repository.notes,
        snapshotFlow { query },
        selectedCategory,
        favoritesOnly,
        settings.sortNewestFirst
    ) { notes, q, category, favOnly, newest ->
        val categories = notes.map { it.category }.distinct().sorted()
        val effectiveCategory = category?.takeIf { it in categories }
        val filtered = notes.filter { note ->
            (effectiveCategory == null || note.category == effectiveCategory) &&
                (!favOnly || note.isFavorite) &&
                matchesQuery(note, q)
        }
        val sorted = if (newest) {
            filtered.sortedByDescending { it.updatedAt }
        } else {
            filtered.sortedBy { it.updatedAt }
        }
        NoteListUiState(
            notes = sorted,
            categories = categories,
            selectedCategory = effectiveCategory,
            favoritesOnly = favOnly,
            newestFirst = newest,
            totalCount = notes.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NoteListUiState())

    private fun matchesQuery(note: Note, q: String): Boolean {
        val text = q.trim()
        if (text.isEmpty()) return true
        if (note.title.contains(text, ignoreCase = true)) return true
        if (note.category.contains(text, ignoreCase = true)) return true
        // Isi catatan terkunci tidak ikut dicari agar tetap privat.
        return !note.isLocked && note.content.contains(text, ignoreCase = true)
    }

    fun updateQuery(value: String) {
        query = value
    }

    fun showAll() {
        selectedCategory.value = null
        favoritesOnly.value = false
    }

    fun selectCategory(category: String) {
        selectedCategory.value = if (selectedCategory.value == category) null else category
    }

    fun toggleFavoritesOnly() {
        favoritesOnly.value = !favoritesOnly.value
    }

    fun toggleSort() {
        settings.setSortNewestFirst(!settings.sortNewestFirst.value)
    }

    fun toggleFavorite(note: Note) {
        viewModelScope.launch { repository.setFavorite(note.id, !note.isFavorite) }
    }

    fun delete(note: Note) {
        viewModelScope.launch { repository.delete(note.id) }
    }
}
