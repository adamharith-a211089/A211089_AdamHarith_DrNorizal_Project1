package com.example.a211089_drnorizal_project01

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

// =====================================================
// SCREEN 4: JOURNAL (summary list)
// Reads uiState.entries from the ViewModel, so every reflection saved
// on the Reflection screen appears here.
// =====================================================
@Composable
fun JournalScreen(
    uiState: NoorUiState,
    onOpenEntry: (Int) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        ScreenHeader(title = "Journal", onBack = onBack)

        Text(
            text = "${uiState.entries.size} entries",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 12.dp)
        )

        if (uiState.entries.isEmpty()) {
            Text(
                text = "No entries yet. Save a reflection and it will appear here.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp, top = 16.dp)
            )
        } else {
            // Count entries per mood, e.g. "😌 Calm: 2  ·  🤲 Grateful: 1"
            val moodCounts = uiState.entries.groupingBy { it.mood }.eachCount()
            Text(
                text = moodCounts.entries.joinToString("  ·  ") { "${it.key}: ${it.value}" },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp)
            )

            LazyColumn(modifier = Modifier.padding(top = 12.dp)) {
                items(uiState.entries, key = { it.id }) { entry ->
                    Card(
                        modifier = Modifier
                            .padding(bottom = 10.dp)
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { onOpenEntry(entry.id) },
                        shape = MaterialTheme.shapes.medium,
                        colors = noorCardColors(),
                        elevation = noorCardElevation()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = entry.mood,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = entry.note,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// =====================================================
// SCREEN 5: ENTRY DETAIL (item detail)
// Receives the entry id from the route (Detail/{entryId})
// and finds that entry in uiState.entries.
// =====================================================
@Composable
fun EntryDetailScreen(
    uiState: NoorUiState,
    entryId: Int,
    onDelete: (Int) -> Unit,
    onBack: () -> Unit
) {
    val entry = uiState.entries.find { it.id == entryId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        ScreenHeader(title = "Entry", onBack = onBack)

        if (entry == null) {
            Text(
                text = "Entry not found.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 12.dp)
            )
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = noorCardColors(),
                elevation = noorCardElevation()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Mood: ${entry.mood}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = entry.note,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    Button(
                        onClick = { onDelete(entry.id) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.padding(top = 18.dp)
                    ) {
                        Text("Delete entry")
                    }
                }
            }
        }
    }
}