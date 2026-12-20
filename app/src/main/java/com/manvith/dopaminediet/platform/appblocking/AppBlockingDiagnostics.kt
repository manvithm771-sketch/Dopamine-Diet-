package com.manvith.dopaminediet.platform.appblocking

import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Process-local diagnostics for the app-blocking accessibility service.
 * Keeps only the most recent 30 records to avoid unbounded memory use.
 */
object AppBlockingDiagnostics {
    private const val TAG = "AppBlock"
    private const val MAX_ENTRIES = 30
    private val lock = Any()
    private val _entries = MutableStateFlow<List<String>>(emptyList())

    val entries: StateFlow<List<String>> = _entries.asStateFlow()

    fun record(message: String) {
        val line = "${System.currentTimeMillis()}  $message"
        Log.d(TAG, message)
        synchronized(lock) {
            _entries.value = (_entries.value + line).takeLast(MAX_ENTRIES)
        }
    }
}
