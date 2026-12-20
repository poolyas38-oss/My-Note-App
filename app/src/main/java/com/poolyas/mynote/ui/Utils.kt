package com.poolyas.mynote.ui

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDateTime(millis: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(millis))

fun buildNoteText(title: String, content: String): String {
    val t = title.trim()
    val c = content.trim()
    return when {
        t.isEmpty() -> c
        c.isEmpty() -> t
        else -> t + "\n\n" + c
    }
}
