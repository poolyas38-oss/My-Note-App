package com.poolyas.mynote.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.poolyas.mynote.NotepadApp
import com.poolyas.mynote.data.AppSettings
import com.poolyas.mynote.data.Note
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class SaveStatus { IDLE, PENDING, SAVED }

class NoteEditorViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private data class Draft(
        val title: String,
        val content: String,
        val category: String,
        val isFavorite: Boolean,
        val isLocked: Boolean
    )

    private val app = application as NotepadApp
    private val repository = app.repository
    private val appScope = app.appScope
    val settings: AppSettings = app.settings

    private val initialId: Long = savedStateHandle.get<Long>("noteId") ?: 0L
    val isNewNote: Boolean = initialId == 0L

    var title by mutableStateOf("")
        private set
    var content by mutableStateOf("")
        private set
    var category by mutableStateOf(Note.DEFAULT_CATEGORY)
        private set
    var isFavorite by mutableStateOf(false)
        private set
    var isLocked by mutableStateOf(false)
        private set
    var createdAt by mutableStateOf(System.currentTimeMillis())
        private set
    var updatedAt by mutableStateOf(System.currentTimeMillis())
        private set
    var loaded by mutableStateOf(false)
        private set
    var saveStatus by mutableStateOf(SaveStatus.IDLE)
        private set
    var existingCategories by mutableStateOf<List<String>>(emptyList())
        private set

    val categoryOptions: List<String>
        get() = (Note.DEFAULT_CATEGORIES + existingCategories + category).distinct()

    private var noteId: Long = initialId
    private var lastSaved: Draft? = null
    private var discarded = false
    private val saveMutex = Mutex()
    private var autosaveJob: Job? = null

    init {
        viewModelScope.launch {
            val existing = if (initialId != 0L) repository.get(initialId) else null
            if (existing != null) {
                title = existing.title
                content = existing.content
                category = existing.category
                isFavorite = existing.isFavorite
                isLocked = existing.isLocked
                createdAt = existing.createdAt
                updatedAt = existing.updatedAt
                lastSaved = snapshot()
            } else {
                noteId = 0L
                val now = System.currentTimeMillis()
                createdAt = now
                updatedAt = now
            }
            loaded = true
        }
        viewModelScope.launch {
            repository.notes.collect { list ->
                existingCategories = list.map { it.category }.distinct()
            }
        }
    }

    private fun snapshot() = Draft(title, content, category, isFavorite, isLocked)

    fun onTitleChange(value: String) {
        title = value
        scheduleSave()
    }

    fun onContentChange(value: String) {
        content = value
        scheduleSave()
    }

    fun onCategoryChange(value: String) {
        category = value
        scheduleSave()
    }

    fun toggleFavorite() {
        isFavorite = !isFavorite
        scheduleSave()
    }

    fun updateLocked(value: Boolean) {
        isLocked = value
        saveNow()
    }

    private fun scheduleSave() {
        saveStatus = SaveStatus.PENDING
        autosaveJob?.cancel()
        autosaveJob = viewModelScope.launch {
            delay(700)
            persist()
        }
    }

    /** Menyimpan segera (dipakai saat keluar layar atau aplikasi masuk latar belakang). */
    fun saveNow() {
        autosaveJob?.cancel()
        if (!loaded) return
        appScope.launch { persist() }
    }

    private suspend fun persist() {
        saveMutex.withLock {
            if (discarded || !loaded) return
            val draft = snapshot()
            if (draft == lastSaved) {
                if (saveStatus == SaveStatus.PENDING) saveStatus = SaveStatus.SAVED
                return
            }
            if (draft.title.isBlank() && draft.content.isBlank()) {
                if (noteId != 0L) {
                    repository.delete(noteId)
                    noteId = 0L
                }
                lastSaved = draft
                saveStatus = SaveStatus.IDLE
                return
            }
            val now = System.currentTimeMillis()
            val newId = repository.save(
                Note(
                    id = noteId,
                    title = draft.title,
                    content = draft.content,
                    category = draft.category,
                    isFavorite = draft.isFavorite,
                    isLocked = draft.isLocked,
                    createdAt = createdAt,
                    updatedAt = now
                )
            )
            noteId = newId
            lastSaved = draft
            updatedAt = now
            saveStatus = SaveStatus.SAVED
        }
    }

    fun delete(onDone: () -> Unit) {
        autosaveJob?.cancel()
        discarded = true
        viewModelScope.launch {
            saveMutex.withLock {
                if (noteId != 0L) {
                    repository.delete(noteId)
                    noteId = 0L
                }
            }
            onDone()
        }
    }
}
