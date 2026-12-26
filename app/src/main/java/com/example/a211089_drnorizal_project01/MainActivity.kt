package com.example.a211089_drnorizal_project01

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a211089_drnorizal_project01.ui.theme.NoorDailyTheme

private const val MATRIC_NO = "A211089"

private val PRAYER_TIMES = listOf("5:50 am", "1:15 pm", "4:30 pm", "7:20 pm", "8:12 pm")

private val MOODS = listOf("😌 Calm", "🤲 Grateful", "😴 Tired", "😟 Stressed")


enum class NoorScreen {
    Home,
    Prayers,
    Reflection,
    Journal,
    Detail
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            NoorDailyTheme {
                NoorApp()
            }
        }
    }
}


@Composable
fun NoorApp(
    viewModel: NoorViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    val uiState by viewModel.uiState.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        NavHost(
            navController = navController,
            startDestination = NoorScreen.Home.name,
            modifier = Modifier.safeDrawingPadding()
        ) {
            // Screen 1
            composable(route = NoorScreen.Home.name) {
                HomeScreen(
                    uiState = uiState,
                    onSaveName = { newName -> viewModel.saveName(newName) },
                    onOpenPrayers = { navController.navigate(NoorScreen.Prayers.name) },
                    onOpenReflection = { navController.navigate(NoorScreen.Reflection.name) },
                    onOpenJournal = { navController.navigate(NoorScreen.Journal.name) }
                )
            }
            // Screen 2
            composable(route = NoorScreen.Prayers.name) {
                PrayerLogScreen(
                    uiState = uiState,
                    onToggle = { index -> viewModel.togglePrayer(index) },
                    onNext = { navController.navigate(NoorScreen.Reflection.name) },
                    onBack = { navController.popBackStack() }
                )
            }
            // Screen 3
            composable(route = NoorScreen.Reflection.name) {
                ReflectionScreen(
                    uiState = uiState,
                    onMoodSelected = { mood -> viewModel.setMood(mood) },
                    onSaveReflection = { note -> viewModel.saveReflection(note) },
                    onFinish = {
                        // Go back to Home and remove the screens above it
                        navController.popBackStack(NoorScreen.Home.name, inclusive = false)
                    },
                    onOpenJournal = { navController.navigate(NoorScreen.Journal.name) },
                    onBack = { navController.popBackStack() }
                )
            }
            // Screen 4
            composable(route = NoorScreen.Journal.name) {
                JournalScreen(
                    uiState = uiState,
                    onOpenEntry = { id -> navController.navigate("${NoorScreen.Detail.name}/$id") },
                    onBack = { navController.popBackStack() }
                )
            }
            // Screen 5
            composable(
                route = "${NoorScreen.Detail.name}/{entryId}",
                arguments = listOf(navArgument("entryId") { type = NavType.IntType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("entryId") ?: -1
                EntryDetailScreen(
                    uiState = uiState,
                    entryId = id,
                    onDelete = { entryId ->
                        viewModel.deleteEntry(entryId)
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}


@Composable
fun noorCardColors(): CardColors =
    CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)

@Composable
fun noorCardElevation(): CardElevation =
    CardDefaults.cardElevation(defaultElevation = 6.dp)


@Composable
fun HomeScreen(
    uiState: NoorUiState,
    onSaveName: (String) -> Unit,
    onOpenPrayers: () -> Unit,
    onOpenReflection: () -> Unit,
    onOpenJournal: () -> Unit
) {
    var nameInput by rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            TopBar(name = uiState.name)
            MatricLine()
            NameCard(
                nameInput = nameInput,
                savedName = uiState.name,
                onNameChange = { newText -> nameInput = newText },
                onSave = {
                    if (nameInput.isNotBlank()) {
                        onSaveName(nameInput)
                        nameInput = ""
                    }
                }
            )
            PrayerCardsRow()
            TrackerCard(count = uiState.doneCount, onOpenLog = onOpenPrayers)
            FeaturesHeader()
            FeaturesRow(onReflections = onOpenReflection)
            ForYouSection()
        }
        BottomNav(onPrayersClick = onOpenPrayers, onJournalClick = onOpenJournal)
    }
}

@Composable
fun TopBar(name: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Image(
                    painter = painterResource(R.drawable.my_avatar),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Text(
                text = "Assalamualaikum, $name",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble("🔔")
        }
    }
}

@Composable
fun IconBubble(symbol: String) {
    Box(
        modifier = Modifier
            .padding(start = 8.dp)
            .size(40.dp)
            .background(MaterialTheme.colorScheme.surfaceContainer, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, fontSize = 18.sp)
    }
}

@Composable
fun MatricLine() {
    Text(
        text = "Matric No: $MATRIC_NO",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
fun NameCard(
    nameInput: String,
    savedName: String,
    onNameChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = noorCardColors(),
        elevation = noorCardElevation()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Welcome back, $savedName",
                style = MaterialTheme.typography.titleMedium
            )
            TextField(
                value = nameInput,
                onValueChange = onNameChange,
                label = { Text("Enter your name") },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )
            Button(
                onClick = onSave,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Text("Save name")
            }
        }
    }
}

@Composable
fun PrayerCardsRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        PrayerCard("Now", "Isha 🌙", "8:12 pm", Modifier.weight(1f).padding(end = 6.dp))
        PrayerCard("Tomorrow", "Fajr ✨", "View →", Modifier.weight(1f).padding(start = 6.dp))
    }
}

@Composable
fun PrayerCard(chip: String, prayer: String, big: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = noorCardColors(),
        elevation = noorCardElevation()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = chip,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
                Text(
                    text = prayer,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Text(
                text = big,
                style = MaterialTheme.typography.displaySmall,
                modifier = Modifier.padding(top = 14.dp)
            )
        }
    }
}

// Many Malaysian students juggle busy schedules and stress, and find it
// hard to keep a daily spiritual routine and notice their own mood.
// Noor Daily lets users track their five daily prayers and save a short
// daily reflection with their mood, which builds into a personal journal.
// Seeing their prayers and mood over time encourages consistent habits
// and better self-awareness.
@Composable
fun TrackerCard(count: Int, onOpenLog: () -> Unit) {
    val ringColor =
        if (count >= 5) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.outlineVariant

    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = noorCardColors(),
        elevation = noorCardElevation()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .border(6.dp, ringColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("$count", style = MaterialTheme.typography.titleMedium)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            ) {
                Text(
                    text = "Log your prayer",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "$count/5 completed",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Button(
                    onClick = onOpenLog,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Open prayer log →")
                }
            }
        }
    }
}

@Composable
fun FeaturesHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Features",
                style = MaterialTheme.typography.headlineSmall
            )
            Box(
                modifier = Modifier
                    .padding(start = 10.dp)
                    .size(34.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("✏️", fontSize = 14.sp)
            }
        }
        Text(
            text = "More",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(50))
                .padding(horizontal = 18.dp, vertical = 10.dp)
        )
    }
}

@Composable
fun FeaturesRow(onReflections: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        FeatureItem("🕋", "Qibla")
        FeatureItem("🤲", "Duas")
        FeatureItem("🌙", "Charity")
        FeatureItem("📿", "Tasbih")
        FeatureItem("📖", "Reflections", onClick = onReflections)
        FeatureItem("📔", "Journal")
    }
}

@Composable
fun FeatureItem(symbol: String, label: String, onClick: () -> Unit = {}) {
    Column(
        modifier = Modifier
            .width(84.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(symbol, fontSize = 38.sp)
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
fun ForYouSection() {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
        Text(
            text = "For You",
            style = MaterialTheme.typography.headlineSmall
        )
        Card(
            modifier = Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
                .animateContentSize(),
            shape = MaterialTheme.shapes.medium,
            colors = noorCardColors(),
            elevation = noorCardElevation()
        ) {
            Column(
                modifier = Modifier
                    .clickable { expanded = !expanded }
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Give a meal to a family in need this Friday",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (expanded) "▲" else "▼",
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                if (expanded) {
                    Text(
                        text = "Small acts of giving help others, and they also lift your own " +
                                "mood and sense of purpose. Pick a local charity, set aside a small " +
                                "amount, and invite a friend to join you.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BottomNav(onPrayersClick: () -> Unit, onJournalClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = MaterialTheme.shapes.large,
        colors = noorCardColors(),
        elevation = noorCardElevation()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp)
        ) {
            NavItem("🏠", "Home", true, Modifier.weight(1f))
            NavItem("🕌", "Prayers", false, Modifier.weight(1f), onClick = onPrayersClick)
            NavItem("📔", "Journal", false, Modifier.weight(1f), onClick = onJournalClick)
            NavItem("👥", "Community", false, Modifier.weight(1f))
        }
    }
}

@Composable
fun NavItem(
    symbol: String,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val bg = if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent
    val textColor =
        if (selected) MaterialTheme.colorScheme.onSecondaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(symbol, fontSize = 20.sp)
        Text(label, style = MaterialTheme.typography.labelSmall, color = textColor)
    }
}

@Composable
fun ScreenHeader(title: String, onBack: () -> Unit) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "←",
                fontSize = 26.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onBack)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
        Text(
            text = "Matric No: $MATRIC_NO",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}

// =====================================================
// SCREEN 2: PRAYER LOG
// Ticking a prayer calls onToggle, which changes the ViewModel.
// Home then shows the new count, because it reads the same ViewModel.
// =====================================================
@Composable
fun PrayerLogScreen(
    uiState: NoorUiState,
    onToggle: (Int) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        ScreenHeader(title = "Prayer Log", onBack = onBack)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = noorCardColors(),
            elevation = noorCardElevation()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "${uiState.name}, ${uiState.doneCount}/5 completed",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Tick each prayer you have performed today.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Card(
            modifier = Modifier
                .padding(top = 16.dp)
                .fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = noorCardColors(),
            elevation = noorCardElevation()
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                PRAYER_NAMES.forEachIndexed { index, prayerName ->
                    PrayerRow(
                        name = prayerName,
                        time = PRAYER_TIMES[index],
                        done = uiState.prayersDone[index],
                        onClick = { onToggle(index) }
                    )
                }
            }
        }

        Button(
            onClick = onNext,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Next: Reflection →")
        }
    }
}

@Composable
fun PrayerRow(name: String, time: String, done: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // The row handles the click, so the Checkbox is display only
        Checkbox(checked = done, onCheckedChange = null)
        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        )
        Text(
            text = time,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// =====================================================
// SCREEN 3: REFLECTION
// Shows a summary that uses data from screens 1 and 2 (name and prayers).
// Mood and note are saved into the same ViewModel.
// "Save reflection" adds a new entry to the list shown on the Journal screen.
// =====================================================
@Composable
fun ReflectionScreen(
    uiState: NoorUiState,
    onMoodSelected: (String) -> Unit,
    onSaveReflection: (String) -> Unit,
    onFinish: () -> Unit,
    onOpenJournal: () -> Unit,
    onBack: () -> Unit
) {
    // Text being typed (temporary). The saved entries live in the ViewModel.
    var note by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        ScreenHeader(title = "Daily Reflection", onBack = onBack)

        // Summary card: data collected from the other screens
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = noorCardColors(),
            elevation = noorCardElevation()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Summary for ${uiState.name}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Prayers: ${uiState.doneCount}/5",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text(
                    text = "Mood: ${if (uiState.mood.isBlank()) "Not set" else uiState.mood}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
                if (uiState.reflection.isNotBlank()) {
                    Text(
                        text = "Saved note: ${uiState.reflection}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // Mood card
        Card(
            modifier = Modifier
                .padding(top = 16.dp)
                .fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = noorCardColors(),
            elevation = noorCardElevation()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "How do you feel today?",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .horizontalScroll(rememberScrollState())
                ) {
                    MOODS.forEach { mood ->
                        MoodChip(
                            label = mood,
                            selected = uiState.mood == mood,
                            onClick = { onMoodSelected(mood) }
                        )
                    }
                }
            }
        }

        // Note card: TextField + Button
        Card(
            modifier = Modifier
                .padding(top = 16.dp)
                .fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = noorCardColors(),
            elevation = noorCardElevation()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                TextField(
                    value = note,
                    onValueChange = { newText -> note = newText },
                    label = { Text("Write a short reflection") },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onSaveReflection(note)
                        note = ""   // clear the field so the same note is not saved twice
                    },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    Text("Save reflection")
                }
            }
        }

        Button(
            onClick = onFinish,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Finish and go Home")
        }

        Button(
            onClick = onOpenJournal,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("View journal →")
        }
    }
}

@Composable
fun MoodChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val bg =
        if (selected) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.background
    val textColor =
        if (selected) MaterialTheme.colorScheme.onSecondaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant
    Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = textColor,
        modifier = Modifier
            .padding(end = 8.dp)
            .clip(RoundedCornerShape(50))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    )
}

@Preview(showBackground = true, heightDp = 800, widthDp = 380)
@Composable
fun HomeScreenPreview() {
    NoorDailyTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            HomeScreen(
                uiState = NoorUiState(),
                onSaveName = {},
                onOpenPrayers = {},
                onOpenReflection = {},
                onOpenJournal = {}
            )
        }
    }
}