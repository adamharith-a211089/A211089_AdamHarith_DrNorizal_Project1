package com.example.a211089_drnorizal_project01

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

val PRAYER_NAMES = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")

// One saved reflection (shown in the Journal list and the Detail screen)
data class ReflectionEntry(
    val id: Int,
    val mood: String,
    val note: String
)

data class NoorUiState(
    val name: String = "Guest",
    val prayersDone: List<Boolean> = List(5) { false },
    val mood: String = "",
    val reflection: String = "",
    val entries: List<ReflectionEntry> = emptyList()   // NEW: all saved reflections
) {
    val doneCount: Int get() = prayersDone.count { it }
}

class NoorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(NoorUiState())

    val uiState: StateFlow<NoorUiState> = _uiState.asStateFlow()

    fun saveName(newName: String) {
        if (newName.isNotBlank()) {
            _uiState.update { current -> current.copy(name = newName.trim()) }
        }
    }

    fun togglePrayer(index: Int) {
        _uiState.update { current ->
            current.copy(
                prayersDone = current.prayersDone.mapIndexed { i, done ->
                    if (i == index) !done else done
                }
            )
        }
    }

    fun setMood(newMood: String) {
        _uiState.update { current -> current.copy(mood = newMood) }
    }

    // CHANGED: besides keeping the latest note, it now ADDS a new entry to the list
    fun saveReflection(note: String) {
        if (note.isBlank()) return
        _uiState.update { current ->
            val newId = (current.entries.maxOfOrNull { it.id } ?: 0) + 1
            val entry = ReflectionEntry(
                id = newId,
                mood = current.mood.ifBlank { "No mood" },
                note = note.trim()
            )
            current.copy(
                reflection = note.trim(),
                entries = listOf(entry) + current.entries   // newest first
            )
        }
    }

    // NEW: remove one entry by its id
    fun deleteEntry(id: Int) {
        _uiState.update { current ->
            current.copy(entries = current.entries.filter { it.id != id })
        }
    }
}