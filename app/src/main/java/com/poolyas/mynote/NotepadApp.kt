package com.poolyas.mynote

import android.app.Application
import com.poolyas.mynote.data.AppSettings
import com.poolyas.mynote.data.NoteDatabase
import com.poolyas.mynote.data.NoteRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class NotepadApp : Application() {
    lateinit var repository: NoteRepository
        private set
    lateinit var settings: AppSettings
        private set

    /** Scope yang hidup selama aplikasi, dipakai agar penyimpanan terakhir tidak terbatalkan saat layar ditutup. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        val database = NoteDatabase.create(this)
        repository = NoteRepository(database.noteDao())
        settings = AppSettings(this)
    }
}
