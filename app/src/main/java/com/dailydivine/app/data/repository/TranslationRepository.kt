package com.dailydivine.app.data.repository

import android.content.Context
import android.util.Log
import com.dailydivine.app.data.content.TranslationIndex
import com.dailydivine.app.data.content.TranslationPack
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Loads the translation packs listed in assets/gita/tr/index.json, once. A pack that is missing or damaged is
 * skipped (and logged), so one bad file can never take the reader down; the verse then falls back to English.
 */
@Singleton
class TranslationRepository @Inject constructor(@ApplicationContext private val context: Context) {
    @Volatile private var cached: List<TranslationPack>? = null

    suspend fun packs(): List<TranslationPack> = cached ?: withContext(Dispatchers.IO) {
        val gson = Gson()
        val index = runCatching {
            context.assets.open("$DIR/index.json").bufferedReader(Charsets.UTF_8).use { gson.fromJson(it, TranslationIndex::class.java) }
        }.getOrNull()?.packs.orEmpty()
        val loaded = index.mapNotNull { id ->
            runCatching {
                context.assets.open("$DIR/$id.json").bufferedReader(Charsets.UTF_8).use { gson.fromJson(it, TranslationPack::class.java) }
            }.onFailure { Log.e("TranslationRepository", "Could not load translation pack $id", it) }.getOrNull()
        }
        loaded.also { if (it.isNotEmpty()) cached = it }
    }

    companion object {
        const val DIR = "gita/tr"
    }
}
