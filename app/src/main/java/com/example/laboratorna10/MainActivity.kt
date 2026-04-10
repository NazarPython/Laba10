package com.example.laboratorna10

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview


// одна нотатка
data class Note(val id: Int, val title: String, val text: String)

// список нотаток (база даних)
val sampleNotes = listOf(
    Note(1, "Перша нотатка", "Олійник Назар Лабораторна 10"),
    Note(2, "Завдання на день", "Приготувати звіт та вивчити Kotlin."),
    Note(3, "Accessibility", "Перевірити контраст кольорів у додатку.")
)

// --- 2. ГОЛОВНИЙ ЕКРАН (ЛОГІКА) ---
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Тут магія: програма сама дізнається розмір екрану
            val windowSize = calculateWindowSizeClass(this)

            MaterialTheme {
                AdaptiveNotesApp(windowSize.widthSizeClass)
            }
        }
    }
}

@Composable
fun AdaptiveNotesApp(widthSizeClass: WindowWidthSizeClass) {
    // Якщо ширина екрана тонка (Compact) — це телефон.
    // Якщо Medium або Expanded — це планшет або комп'ютер.
    if (widthSizeClass == WindowWidthSizeClass.Compact) {
        NotesPhoneLayout()
    } else {
        NotesTabletLayout()
    }
}

// --- 3. МАКЕТ ДЛЯ ТЕЛЕФОНУ ---
@Composable
fun NotesPhoneLayout() {
    var selectedNote by remember { mutableStateOf<Note?>(null) }

    // Якщо нотатка не обрана — показуємо список. Якщо обрана — деталі.
    if (selectedNote == null) {
        NotesList(notes = sampleNotes, onNoteClick = { selectedNote = it })
    } else {
        NoteDetails(note = selectedNote!!, onBackClick = { selectedNote = null })
    }
}

// --- 4. МАКЕТ ДЛЯ ПЛАНШЕТУ ---
@Composable
fun NotesTabletLayout() {
    var selectedNote by remember { mutableStateOf(sampleNotes.first()) }

    // Row — це рядок. Список зліва, деталі справа.
    Row(Modifier.fillMaxSize()) {
        NotesList(
            notes = sampleNotes,
            onNoteClick = { selectedNote = it },
            modifier = Modifier.weight(1f) // Займає 1 частину екрана
        )
        VerticalDivider() // Лінія розділювач
        NoteDetails(
            note = selectedNote,
            onBackClick = null, // На планшеті кнопка "Назад" не потрібна
            modifier = Modifier.weight(2f) // Займає 2 частини екрана
        )
    }
}

// --- 5. МАЛЕНЬКІ ЧАСТИНИ (UI КОМПОНЕНТИ) ---

@Composable
fun NotesList(notes: List<Note>, onNoteClick: (Note) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize().then(modifier)) {
        items(notes) { note ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clickable { onNoteClick(note) }
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(text = note.title, style = MaterialTheme.typography.titleLarge)
                    Text(text = note.text, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun NoteDetails(note: Note, onBackClick: (() -> Unit)?, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(16.dp).then(modifier)) {
        // Якщо передали функцію "назад", малюємо кнопку
        if (onBackClick != null) {
            Button(onClick = onBackClick) {
                Text(stringResource(R.string.back))
            }
            Spacer(Modifier.height(16.dp))
        }

        Text(text = note.title, style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text(text = note.text, style = MaterialTheme.typography.bodyLarge)
    }
}

// --- 6. ПЕРЕГЛЯД В СТУДІЇ ---
@Preview(showBackground = true, widthDp = 400)
@Composable
fun PreviewPhone() {
    AdaptiveNotesApp(WindowWidthSizeClass.Compact)
}

@Preview(showBackground = true, widthDp = 900)
@Composable
fun PreviewTablet() {
    AdaptiveNotesApp(WindowWidthSizeClass.Expanded)
}