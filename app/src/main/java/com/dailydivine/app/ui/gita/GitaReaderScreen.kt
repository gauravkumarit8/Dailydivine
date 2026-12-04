package com.dailydivine.app.ui.gita

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dailydivine.app.data.content.GitaChapter
import com.dailydivine.app.data.content.GitaPassage
import com.dailydivine.app.data.content.TranslationPack
import com.dailydivine.app.domain.GitaSearch
import com.dailydivine.app.domain.TranslationResolver
import java.util.Locale
import com.dailydivine.app.ui.theme.VerseTextStyle

/**
 * The whole Bhagavad Gita: 18 chapters, every verse in Sanskrit, with the translations of the language chosen in
 * Settings. Where that language has no text for a verse, English is shown with a plain note (see TranslationResolver).
 * The credits at the end are built from the translation packs themselves.
 */
@Composable
fun GitaReaderScreen(onBack: () -> Unit, viewModel: GitaReaderViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    var chapterNumber by rememberSaveable { mutableStateOf<Int?>(null) }
    val chapter = state.book.chapters.firstOrNull { it.number == chapterNumber }
    val credits = remember(state.packs) {
        "Sanskrit: public domain (text from github.com/gita/gita). " + TranslationResolver.credits(state.packs).joinToString(" ")
    }

    // Back from a chapter returns to the chapter list; back from the list leaves the reader.
    BackHandler(enabled = chapter != null) { chapterNumber = null }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (chapter != null) chapterNumber = null else onBack() }) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = if (chapter == null) "Bhagavad Gita" else "Chapter ${chapter.number}",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() }
            )
        }
        Spacer(Modifier.height(12.dp))
        when {
            state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            state.book.chapters.isEmpty() -> Text(
                "The Gita could not be loaded. Please reinstall the app, and let us know if it keeps happening.",
                style = MaterialTheme.typography.bodyLarge
            )
            chapter == null -> ReaderHome(state, credits, onOpen = { chapterNumber = it.number })
            else -> ChapterView(chapter, state.languageCode, state.packs, credits)
        }
    }
}

/** The chapter list, with a search box above it: typing replaces the list by the matching verses. */
@Composable
private fun ReaderHome(state: GitaReaderUiState, credits: String, onOpen: (GitaChapter) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val hits = remember(query, state.book, state.packs, state.languageCode) {
        GitaSearch.search(state.book, state.packs, state.languageCode, query)
    }
    Column {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            label = { Text("Search, or type a verse like 2.47") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        when {
            query.isBlank() -> ChapterList(state.book.chapters, credits, onOpen)
            hits.isEmpty() -> Text("No verse matches \u201C${query.trim()}\u201D.", style = MaterialTheme.typography.bodyLarge)
            else -> LazyColumn(contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(hits, key = { it.passage.id }) { hit ->
                    Column {
                        Text(
                            "Chapter ${hit.chapterNumber} \u00B7 ${hit.chapterTitle}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        PassageCard(hit.passage, state.languageCode, state.packs)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterList(chapters: List<GitaChapter>, credits: String, onOpen: (GitaChapter) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(chapters, key = { it.number }) { chapter ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable(role = Role.Button) { onOpen(chapter) },
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Chapter ${chapter.number}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(chapter.title, style = MaterialTheme.typography.titleMedium)
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null)
                }
            }
        }
        item { Text(credits, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
private fun ChapterView(chapter: GitaChapter, languageCode: String, packs: List<TranslationPack>, credits: String) {
    LazyColumn(contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text(chapter.title, style = MaterialTheme.typography.titleLarge) }
        items(chapter.passages, key = { it.id }) { passage -> PassageCard(passage, languageCode, packs) }
        item { Text(credits, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@Composable
private fun PassageCard(passage: GitaPassage, languageCode: String, packs: List<TranslationPack>) {
    val resolution = remember(passage.id, languageCode, packs) { TranslationResolver.resolve(passage.id, languageCode, packs) }
    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(passage.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            if (!passage.speaker.isNullOrBlank()) {
                Text(passage.speaker, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic)
            }
            Spacer(Modifier.height(8.dp))
            Text(passage.sanskrit, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            if (resolution.usedFallback) {
                // Never a blank, never a silent switch: say which language is missing and what is shown instead.
                val languageName = Locale.forLanguageTag(languageCode).getDisplayLanguage(Locale.ENGLISH)
                Spacer(Modifier.height(10.dp))
                Text(
                    "$languageName meaning not yet available for this verse. Showing English.",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            resolution.items.forEach { item ->
                Spacer(Modifier.height(10.dp))
                if (item.kind == "plain-words") {
                    // name who wrote it: the reader sees a different author for each text shown
                    Text("${item.title} \u00B7 ${item.translator}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(item.text, style = MaterialTheme.typography.bodyLarge)
                } else {
                    Text(item.title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(item.text, style = VerseTextStyle)
                }
            }
        }
    }
}
