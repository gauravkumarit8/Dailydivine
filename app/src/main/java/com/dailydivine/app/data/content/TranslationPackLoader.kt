package com.dailydivine.app.data.content

import android.content.Context
import android.util.Log
import com.google.gson.Gson

/**
 * Reads the translation packs listed in assets/gita/tr/index.json. A pack that is missing or damaged is skipped
 * and logged, never fatal: its verses simply fall back to English. Blocking (a few hundred KB of assets), so
 * callers on the main path use TranslationRepository (off the main thread) or load once and keep the result.
 */
object TranslationPackLoader {
    const val DIR = "gita/tr"

    fun loadAll(context: Context): List<TranslationPack> {
        val gson = Gson()
        val index = runCatching {
            context.assets.open("$DIR/index.json").bufferedReader(Charsets.UTF_8).use { gson.fromJson(it, TranslationIndex::class.java) }
        }.getOrNull()?.packs.orEmpty()
        return index.mapNotNull { id ->
            runCatching {
                context.assets.open("$DIR/$id.json").bufferedReader(Charsets.UTF_8).use { gson.fromJson(it, TranslationPack::class.java) }
            }.onFailure { Log.e("TranslationPackLoader", "Could not load translation pack $id", it) }.getOrNull()
        }
    }
}
