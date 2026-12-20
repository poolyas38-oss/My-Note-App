package com.poolyas.mynote.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String = "",
    val content: String = "",
    val category: String = DEFAULT_CATEGORY,
    val isFavorite: Boolean = false,
    val isLocked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val DEFAULT_CATEGORY = "Umum"
        val DEFAULT_CATEGORIES = listOf("Umum", "Pribadi", "Pekerjaan", "Ide", "Belanja")
    }
}
