package com.snktaxfin.app.content

import android.content.Context
import androidx.core.content.edit
import com.snktaxfin.app.sheets.Mark

/** Remembers which papers a client has ticked, on this phone only. Only names from our own lists are stored. */
class ReadyPapers(context: Context) {
    private val store = context.getSharedPreferences("ready_papers", Context.MODE_PRIVATE)

    fun load(service: Mark): Set<String> = store.getStringSet(service.name, null).orEmpty().toSet()

    fun save(service: Mark, ready: Set<String>) = store.edit { putStringSet(service.name, ready) }
}
