package com.poolyas.mynote.data

import kotlinx.coroutines.flow.Flow

class NoteRepository(private val dao: NoteDao) {
    val notes: Flow<List<Note>> = dao.observeAll()

    suspend fun get(id: Long): Note? = dao.getById(id)

    suspend fun save(note: Note): Long = dao.upsert(note)

    suspend fun delete(id: Long) = dao.deleteById(id)

    suspend fun setFavorite(id: Long, favorite: Boolean) = dao.setFavorite(id, favorite)
}
