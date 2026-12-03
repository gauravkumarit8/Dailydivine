package com.dailydivine.app.data.repository

import android.content.Context
import com.dailydivine.app.data.content.TranslationPack
import com.dailydivine.app.data.content.TranslationPackLoader
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** The translation packs, loaded once off the main thread and kept in memory (see [TranslationPackLoader]). */
@Singleton
class TranslationRepository @Inject constructor(@ApplicationContext private val context: Context) {
    @Volatile private var cached: List<TranslationPack>? = null

    suspend fun packs(): List<TranslationPack> = cached ?: withContext(Dispatchers.IO) {
        TranslationPackLoader.loadAll(context).also { if (it.isNotEmpty()) cached = it }
    }
}
