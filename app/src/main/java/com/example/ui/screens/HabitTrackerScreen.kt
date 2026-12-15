package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppStrings
import com.example.core.i18n.LocalStrings
import com.example.data.db.HabitEntity
import com.example.data.db.HabitLogEntity
import com.example.ui.components.PinkoraCard
import com.example.ui.components.PinkoraEmptyState
import com.example.ui.components.PinkoraTopBar
import com.example.ui.theme.PinkoraAmber
import com.example.ui.theme.PinkoraDanger
import com.example.ui.theme.PinkoraDarkText
import com.example.ui.theme.PinkoraLightPink
import com.example.ui.theme.PinkoraMutedText
import com.example.ui.theme.PinkoraPrimary
import com.example.ui.theme.PinkoraRoseTint
import com.example.ui.theme.PinkoraSuccess
import com.example.ui.theme.PinkoraSuccessBg
import com.example.ui.theme.PinkoraWhite
import java.time.LocalDate
import kotlin.math.roundToInt

private val HABIT_CATEGORIES = listOf("HEALTH", "SELFCARE", "STUDY", "HOME")

private fun localizeHabitCategory(code: String, strings: AppStrings): String = when (code) {
    "HEALTH" -> strings.habitCatHealth
    "SELFCARE" -> strings.habitCatSelfCare
    "STUDY" -> strings.habitCatStudy
    else -> strings.habitCatHome
}

data class HabitStats(
    val currentStreak: Int,
    val bestStreak: Int,
    val weeklyPercent: Int,
    val monthlyPercent: Int
)

fun calculateHabitStats(completedDates: Set<LocalDate>, today: LocalDate = LocalDate.now()): HabitStats {
    var current = 0
    var cursor = if (completedDates.contains(today)) today else today.minusDays(1)
    while (completedDates.contains(cursor)) {
        current++
        cursor = cursor.minusDays(1)
    }

    val sorted = completedDates.sorted()
    var best = 0
    var run = 0
    var prev: LocalDate? = null
    for (d in sorted) {
        run = if (prev != null && d == prev.plusDays(1)) run + 1 else 1
        if (run > best) best = run
        prev = d
    }

    val last7 = (0L..6L).count { completedDates.contains(today.minusDays(it)) }
    val last30 = (0L..29L).count { completedDates.contains(today.minusDays(it)) }
    return HabitStats(
        currentStreak = current,
        bestStreak = best,
        weeklyPercent = ((last7 / 7.0) * 100).roundToInt(),
        monthlyPercent = ((last30 / 30.0) * 100).roundToInt()
    )
}

@Composable
fun HabitTrackerScreen(
    habits: List<HabitEntity>,
    logs: List<HabitLogEntity>,
    onSaveHabit: (HabitEntity) -> Unit,
    onDeleteHabit: (HabitEntity) -> Unit,
    onToggleDate: (Long, String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    val today = remember { LocalDate.now() }
    val last7Dates = remember(today) { (6L downTo 0L).map { today.minusDays(it) } }
    var editingHabit by remember { mutableStateOf<HabitEntity?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    val logsByHabit = remember(logs) {
        logs.filter { it.completed }
            .groupBy { it.habitId }
            .mapValues { (_, list) ->
                list.mapNotNull { runCatching { LocalDate.parse(it.dateIso) }.getOrNull() }.toSet()
            }
    }

    val overallWeekly = remember(habits, logsByHabit) {
        if (habits.isEmpty()) 0
        else habits.map { h ->
            calculateHabitStats(logsByHabit[h.id].orEmpty(), today).weeklyPercent
        }.average().roundToInt()
    }

    Scaffold(
        containerColor = PinkoraLightPink,
        topBar = {
            PinkoraTopBar(
                title = strings.featHabits,
                subtitle = "${strings.weeklyRate}: $overallWeekly%",
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingHabit = null
                    showDialog = true
                },
                containerColor = PinkoraSuccess,
                contentColor = PinkoraWhite,
                modifier = Modifier.testTag("habit_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = strings.addHabit)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (habits.isEmpty()) {
                item {
                    PinkoraEmptyState(
                        icon = Icons.Rounded.TrackChanges,
                        title = strings.featHabits,
                        subtitle = strings.noHabitsYet,
                        actionLabel = strings.addHabit,
                        onAction = {
                            editingHabit = null
                            showDialog = true
                        }
                    )
                }
            } else {
                items(habits, key = { it.id }) { habit ->
                    val dates = logsByHabit[habit.id].orEmpty()
                    val stats = remember(dates) { calculateHabitStats(dates, today) }
                    val doneToday = dates.contains(today)

                    PinkoraCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { onToggleDate(habit.id, today.toString()) },
                                shape = CircleShape,
                                color = if (doneToday) PinkoraSuccess else PinkoraRoseTint,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = habit.name,
                                        tint = if (doneToday) PinkoraWhite else PinkoraMutedText
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = habit.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PinkoraDarkText
                                )
                                Text(
                                    text = localizeHabitCategory(habit.category, strings),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PinkoraMutedText
                                )
                            }
                            IconButton(onClick = {
                                editingHabit = habit
                                showDialog = true
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = PinkoraMutedText)
                            }
                            IconButton(onClick = { onDeleteHabit(habit) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = PinkoraDanger)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        // 7-Day Interactive Dot Strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            last7Dates.forEach { d ->
                                val done = dates.contains(d)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onToggleDate(habit.id, d.toString()) }
                                        .padding(4.dp)
                                ) {
                                    Text(
                                        text = d.dayOfWeek.name.take(2),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PinkoraMutedText
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(if (done) PinkoraSuccess else PinkoraRoseTint),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (done) {
                                            Icon(
                                                Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = PinkoraWhite,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        // Streak & Weekly/Monthly Statistics
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = PinkoraSuccessBg,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = PinkoraAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${stats.currentStreak} ${strings.daysUnit}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PinkoraDarkText
                                    )
                                }
                            }
                            Surface(
                                color = PinkoraLightPink,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "${strings.weeklyRate}: ${stats.weeklyPercent}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PinkoraDarkText,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                            Surface(
                                color = PinkoraLightPink,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "${strings.monthlyRate}: ${stats.monthlyPercent}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PinkoraDarkText,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        HabitDialog(
            initial = editingHabit,
            strings = strings,
            onDismiss = { showDialog = false },
            onSave = {
                onSaveHabit(it)
                showDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HabitDialog(
    initial: HabitEntity?,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (HabitEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "HEALTH") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.addHabit else strings.editHabit) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.habitName) },
                    singleLine = true
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HABIT_CATEGORIES.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(localizeHabitCategory(cat, strings)) }
                        )
                    }
                }
                if (error != null) {
                    Text(error.orEmpty(), color = PinkoraDanger, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = PinkoraPrimary),
                onClick = {
                    if (name.isBlank()) {
                        error = strings.validationRequired
                    } else {
                        onSave(
                            HabitEntity(
                                id = initial?.id ?: 0,
                                name = name.trim(),
                                category = category
                            )
                        )
                    }
                }
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
