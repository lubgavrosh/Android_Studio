package com.example.taskflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ───────────── KOLORY ─────────────
private val DarkBg = Color(0xFF0C1020)
private val CardBg = Color(0xFF1A2035)
private val Purple = Color(0xFFAD7AFF)
private val Gold = Color(0xFFFFD580)
private val Green = Color(0xFF36C996)
private val Red = Color(0xFFF06477)
private val Blue = Color(0xFF6CB6FF)
private val LightText = Color(0xFFF6EFFF)
private val MutedText = Color(0xFFA9A2C2)
private val Outline = Color(0xFF343A52)

// ───────────── MODEL DANYCH ─────────────
// Dwa niezależne typy wyliczeniowe:
// priorytet = ważność zadania, status = etap realizacji.
enum class TaskPriority(val label: String, val color: Color) {
    LOW("Niski", Green),
    MEDIUM("Średni", Gold),
    HIGH("Wysoki", Red)
}

enum class TaskStatus(val label: String, val color: Color) {
    TODO("Do zrobienia", MutedText),
    IN_PROGRESS("W toku", Blue),
    DONE("Zrobione", Green)
}

data class ProjectTask(
    val id: Int,
    val name: String,
    val priority: TaskPriority,
    val status: TaskStatus,
    val points: Int
)

// ───────────── LOGIKA (czyste funkcje) ─────────────
fun List<ProjectTask>.completedCount(): Int =
    count { it.status == TaskStatus.DONE }

fun List<ProjectTask>.completedPoints(): Int =
    filter { it.status == TaskStatus.DONE }.sumOf { it.points }

fun List<ProjectTask>.completedPercent(): Int =
    if (isEmpty()) 0 else completedCount() * 100 / size

// ───────────── AKTYWNOŚĆ ─────────────
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Purple,
                    secondary = Gold,
                    background = DarkBg,
                    surface = CardBg,
                    onSurface = LightText,
                    onBackground = LightText
                )
            ) {
                TaskFlowScreen()
            }
        }
    }
}

// ───────────── MAŁY PRZYCISK-"PIGUŁKA" ─────────────
@Composable
fun Pill(
    text: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accent else Outline,
                shape = shape
            )
            .background(
                if (selected) accent.copy(alpha = 0.18f)
                else Color.Transparent,
                shape
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) accent else MutedText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

// ───────────── KARTA ZADANIA ─────────────
@Composable
fun TaskCard(
    task: ProjectTask,
    onStatusChange: (TaskStatus) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = task.name,
                    color = if (task.status == TaskStatus.DONE)
                        MutedText else LightText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "🗑",
                    fontSize = 18.sp,
                    modifier = Modifier
                        .clickable { onDelete() }
                        .padding(start = 8.dp)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "● ${task.priority.label}",
                    color = task.priority.color,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "· ${task.points} pkt",
                    color = Gold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TaskStatus.entries.forEach { status ->
                    Pill(
                        text = status.label,
                        selected = task.status == status,
                        accent = status.color.let {
                            if (status == TaskStatus.TODO) Purple else it
                        },
                        onClick = { onStatusChange(status) }
                    )
                }
            }
        }
    }
}

// ───────────── EKRAN GŁÓWNY ─────────────
@Composable
fun TaskFlowScreen() {
    var nextId by remember { mutableIntStateOf(4) }
    var tasks by remember {
        mutableStateOf(
            listOf(
                ProjectTask(1, "Zaprojektować ekran logowania",
                    TaskPriority.HIGH, TaskStatus.DONE, 5),
                ProjectTask(2, "Napisać testy jednostkowe",
                    TaskPriority.MEDIUM, TaskStatus.IN_PROGRESS, 3),
                ProjectTask(3, "Uzupełnić dokumentację",
                    TaskPriority.LOW, TaskStatus.TODO, 2)
            )
        )
    }

    // formularz
    var newName by remember { mutableStateOf("") }
    var newPriority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var newPoints by remember { mutableIntStateOf(3) }
    var error by remember { mutableStateOf<String?>(null) }

    // filtr: null = wszystkie
    var filter by remember { mutableStateOf<TaskStatus?>(null) }

    val visibleTasks = tasks.filter { filter == null || it.status == filter }
    val percent = tasks.completedPercent()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF17122D),
                        DarkBg,
                        Color(0xFF11182B)
                    )
                )
            )
            .statusBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp)
    ) {

        // NAGŁÓWEK
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "✅", fontSize = 34.sp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "TaskFlow Pro",
                        color = LightText,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "ZARZĄDZANIE ZADANIAMI PROJEKTU",
                        color = MutedText,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // STATYSTYKI
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(Modifier.fillMaxWidth()) {
                        StatBox(
                            value = "${tasks.completedCount()}/${tasks.size}",
                            label = "UKOŃCZONE",
                            color = Green,
                            modifier = Modifier.weight(1f)
                        )
                        StatBox(
                            value = "${tasks.completedPoints()}",
                            label = "PUNKTY",
                            color = Gold,
                            modifier = Modifier.weight(1f)
                        )
                        StatBox(
                            value = "$percent%",
                            label = "POSTĘP",
                            color = Purple,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    LinearProgressIndicator(
                        progress = { percent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp),
                        color = Purple,
                        trackColor = Color(0xFF35384E)
                    )
                }
            }
        }

        // FORMULARZ DODAWANIA
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardBg)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "NOWE ZADANIE",
                        color = Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = newName,
                        onValueChange = {
                            newName = it
                            error = null
                        },
                        label = { Text("Nazwa zadania") },
                        singleLine = true,
                        isError = error != null,
                        supportingText = {
                            error?.let { Text(it, color = Red) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Priorytet", color = MutedText, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TaskPriority.entries.forEach { p ->
                            Pill(
                                text = p.label,
                                selected = newPriority == p,
                                accent = p.color,
                                onClick = { newPriority = p }
                            )
                        }
                    }

                    Text("Trudność (punkty)", color = MutedText, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1, 2, 3, 5, 8).forEach { pts ->
                            Pill(
                                text = "$pts",
                                selected = newPoints == pts,
                                accent = Gold,
                                onClick = { newPoints = pts }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val name = newName.trim()
                            if (name.isEmpty()) {
                                error = "Nazwa nie może być pusta"
                            } else {
                                tasks = tasks + ProjectTask(
                                    id = nextId,
                                    name = name,
                                    priority = newPriority,
                                    status = TaskStatus.TODO,
                                    points = newPoints
                                )
                                nextId++
                                newName = ""
                                error = null
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Purple,
                            contentColor = DarkBg
                        )
                    ) {
                        Text("＋  DODAJ ZADANIE", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // FILTR
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "FILTR WEDŁUG STATUSU",
                    color = Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Pill(
                        text = "Wszystkie",
                        selected = filter == null,
                        accent = Purple,
                        onClick = { filter = null }
                    )
                    TaskStatus.entries.forEach { s ->
                        Pill(
                            text = s.label,
                            selected = filter == s,
                            accent = if (s == TaskStatus.TODO) Purple else s.color,
                            onClick = { filter = s }
                        )
                    }
                }
            }
        }

        // LISTA ZADAŃ
        if (visibleTasks.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Brak zadań do wyświetlenia.",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        color = MutedText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        items(visibleTasks, key = { it.id }) { task ->
            TaskCard(
                task = task,
                onStatusChange = { newStatus ->
                    tasks = tasks.map {
                        if (it.id == task.id) it.copy(status = newStatus) else it
                    }
                },
                onDelete = {
                    tasks = tasks.filter { it.id != task.id }
                }
            )
        }
    }
}

@Composable
fun StatBox(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = color,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(text = label, color = MutedText, fontSize = 10.sp)
    }
}
