package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.core.preferences.UserPreferencesState
import com.example.data.db.CycleLogEntity
import com.example.data.db.WellnessDailyLogEntity
import com.example.ui.components.PinkoraCard
import com.example.ui.components.PinkoraTopBar
import com.example.ui.theme.PinkoraAmber
import com.example.ui.theme.PinkoraDanger
import com.example.ui.theme.PinkoraDarkText
import com.example.ui.theme.PinkoraLavender
import com.example.ui.theme.PinkoraLavenderSoft
import com.example.ui.theme.PinkoraLightPink
import com.example.ui.theme.PinkoraMutedText
import com.example.ui.theme.PinkoraPrimary
import com.example.ui.theme.PinkoraRoseTint
import com.example.ui.theme.PinkoraSuccess
import java.time.LocalDate
import kotlin.math.roundToInt

private val FLOW_LEVELS = listOf("LIGHT", "MEDIUM", "HEAVY")

private fun localizeFlow(code: String, strings: AppStrings): String = when (code) {
    "LIGHT" -> strings.flowLight
    "HEAVY" -> strings.flowHeavy
    else -> strings.flowMedium
}

@Composable
fun WellnessTrackerScreen(
    dailyLogs: List<WellnessDailyLogEntity>,
    cycleLogs: List<CycleLogEntity>,
    preferences: UserPreferencesState,
    onSaveDailyLog: (WellnessDailyLogEntity) -> Unit,
    onSaveCycleLog: (CycleLogEntity) -> Unit,
    onDeleteCycleLog: (CycleLogEntity) -> Unit,
    onToggleCycleTracking: (Boolean, Int) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    val todayIso = remember { LocalDate.now().toString() }
    val todayLog = dailyLogs.firstOrNull { it.dateIso == todayIso }
        ?: WellnessDailyLogEntity(dateIso = todayIso)

    var showCycleDialog by remember { mutableStateOf(false) }

    val last7AvgWater = remember(dailyLogs) {
        val recent = dailyLogs.take(7)
        if (recent.isEmpty()) 0 else recent.map { it.waterGlasses }.average().roundToInt()
    }
    val last7AvgSleep = remember(dailyLogs) {
        val recent = dailyLogs.take(7).filter { it.sleepHours > 0f }
        if (recent.isEmpty()) 0f else (recent.map { it.sleepHours }.average().toFloat() * 10).roundToInt() / 10f
    }

    Scaffold(
        containerColor = PinkoraLightPink,
        topBar = {
            PinkoraTopBar(
                title = strings.featWellness,
                subtitle = "${strings.weeklyWellnessAvg}: $last7AvgWater • ${last7AvgSleep}h",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Daily Water Intake
            item {
                PinkoraCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = PinkoraLavender)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.waterIntake,
                            style = MaterialTheme.typography.titleMedium,
                            color = PinkoraDarkText,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = strings.glassesUnit(todayLog.waterGlasses, preferences.dailyWaterGoal),
                            style = MaterialTheme.typography.labelLarge,
                            color = PinkoraLavender
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = {
                            (todayLog.waterGlasses.toFloat() / preferences.dailyWaterGoal.coerceAtLeast(1))
                                .coerceIn(0f, 1f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = PinkoraLavender,
                        trackColor = PinkoraRoseTint
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalIconButton(
                            onClick = {
                                val next = (todayLog.waterGlasses - 1).coerceAtLeast(0)
                                onSaveDailyLog(todayLog.copy(waterGlasses = next, updatedAt = System.currentTimeMillis()))
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("water_minus_btn")
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = null)
                        }
                        Spacer(modifier = Modifier.width(24.dp))
                        Text(
                            text = "${todayLog.waterGlasses}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PinkoraDarkText
                        )
                        Spacer(modifier = Modifier.width(24.dp))
                        FilledTonalIconButton(
                            onClick = {
                                val next = (todayLog.waterGlasses + 1).coerceAtMost(30)
                                onSaveDailyLog(todayLog.copy(waterGlasses = next, updatedAt = System.currentTimeMillis()))
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("water_plus_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                        }
                    }
                }
            }

            // Sleep Journal
            item {
                var moodDraft by remember(todayLog.moodNote) { mutableStateOf(todayLog.moodNote) }
                PinkoraCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = PinkoraPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.sleepJournal,
                            style = MaterialTheme.typography.titleMedium,
                            color = PinkoraDarkText,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = strings.sleepHoursLabel(((todayLog.sleepHours * 2).roundToInt() / 2f).toString()),
                            style = MaterialTheme.typography.labelLarge,
                            color = PinkoraPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Slider(
                        value = todayLog.sleepHours,
                        onValueChange = { hrs ->
                            val rounded = (hrs * 2).roundToInt() / 2f
                            onSaveDailyLog(todayLog.copy(sleepHours = rounded, updatedAt = System.currentTimeMillis()))
                        },
                        valueRange = 0f..12f,
                        steps = 23
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.sleepQualityLabel, style = MaterialTheme.typography.bodyMedium, color = PinkoraMutedText)
                        Row {
                            (1..5).forEach { star ->
                                IconButton(onClick = {
                                    onSaveDailyLog(todayLog.copy(sleepQuality = star, updatedAt = System.currentTimeMillis()))
                                }) {
                                    Icon(
                                        imageVector = if (star <= todayLog.sleepQuality) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = "$star",
                                        tint = PinkoraAmber
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = moodDraft,
                        onValueChange = {
                            moodDraft = it
                            onSaveDailyLog(todayLog.copy(moodNote = it, updatedAt = System.currentTimeMillis()))
                        },
                        label = { Text(strings.moodNoteHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Daily Wellness Goals Check-in
            item {
                PinkoraCard {
                    Text(
                        text = strings.dailyWellnessGoals,
                        style = MaterialTheme.typography.titleMedium,
                        color = PinkoraDarkText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    WellnessCheckRow(
                        label = strings.goalMindfulness,
                        checked = todayLog.mindfulnessDone,
                        onToggle = {
                            onSaveDailyLog(todayLog.copy(mindfulnessDone = it, updatedAt = System.currentTimeMillis()))
                        }
                    )
                    WellnessCheckRow(
                        label = strings.goalStretch,
                        checked = todayLog.stretchDone,
                        onToggle = {
                            onSaveDailyLog(todayLog.copy(stretchDone = it, updatedAt = System.currentTimeMillis()))
                        }
                    )
                    WellnessCheckRow(
                        label = strings.goalHerbalTea,
                        checked = todayLog.herbalTeaDone,
                        onToggle = {
                            onSaveDailyLog(todayLog.copy(herbalTeaDone = it, updatedAt = System.currentTimeMillis()))
                        }
                    )
                    WellnessCheckRow(
                        label = strings.goalScreenFree,
                        checked = todayLog.screenFreeDone,
                        onToggle = {
                            onSaveDailyLog(todayLog.copy(screenFreeDone = it, updatedAt = System.currentTimeMillis()))
                        }
                    )
                }
            }

            // Optional Menstrual Cycle Log (Strictly Private Local Storage, Non-Medical Disclaimer)
            item {
                PinkoraCard(containerColor = PinkoraLavenderSoft) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.cycleTrackerTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = PinkoraDarkText,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = preferences.cycleTrackingEnabled,
                            onCheckedChange = { enabled ->
                                onToggleCycleTracking(enabled, preferences.averageCycleLength)
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.cycleDisclaimer,
                        style = MaterialTheme.typography.bodySmall,
                        color = PinkoraMutedText
                    )
                    if (preferences.cycleTrackingEnabled) {
                        val latestStart = cycleLogs.firstOrNull()?.startDateIso
                        val estimatedNext = remember(latestStart, preferences.averageCycleLength) {
                            latestStart?.let { iso ->
                                runCatching {
                                    LocalDate.parse(iso).plusDays(preferences.averageCycleLength.toLong()).toString()
                                }.getOrNull()
                            }
                        }
                        if (estimatedNext != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                color = PinkoraRoseTint,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = strings.cycleEstimateNext(estimatedNext),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PinkoraPrimary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { showCycleDialog = true },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.cycleLogPeriod)
                        }
                    }
                }
            }

            if (preferences.cycleTrackingEnabled && cycleLogs.isNotEmpty()) {
                items(cycleLogs, key = { it.id }) { log ->
                    PinkoraCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (log.endDateIso.isNotBlank()) {
                                        "${log.startDateIso} → ${log.endDateIso}"
                                    } else {
                                        log.startDateIso
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PinkoraDarkText
                                )
                                Text(
                                    text = listOfNotNull(
                                        localizeFlow(log.flowIntensity, strings),
                                        log.symptomsNote.takeIf { it.isNotBlank() }
                                    ).joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PinkoraMutedText
                                )
                            }
                            IconButton(onClick = { onDeleteCycleLog(log) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = PinkoraDanger)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCycleDialog) {
        var startDate by remember { mutableStateOf(todayIso) }
        var endDate by remember { mutableStateOf("") }
        var flow by remember { mutableStateOf("MEDIUM") }
        var symptoms by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showCycleDialog = false },
            title = { Text(strings.cycleLogPeriod) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text(strings.cycleStartDate) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        label = { Text(strings.cycleEndDate) },
                        singleLine = true
                    )
                    Text(strings.cycleFlowLabel, style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FLOW_LEVELS.forEach { lvl ->
                            FilterChip(
                                selected = flow == lvl,
                                onClick = { flow = lvl },
                                label = { Text(localizeFlow(lvl, strings)) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = symptoms,
                        onValueChange = { symptoms = it },
                        label = { Text(strings.cycleSymptomsHint) },
                        maxLines = 2
                    )
                    if (error != null) {
                        Text(error.orEmpty(), color = PinkoraDanger, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = PinkoraPrimary),
                    onClick = {
                        val validStart = runCatching { LocalDate.parse(startDate.trim()) }.isSuccess
                        val validEnd = endDate.isBlank() || runCatching { LocalDate.parse(endDate.trim()) }.isSuccess
                        if (!validStart || !validEnd) {
                            error = strings.dateLabel
                        } else {
                            onSaveCycleLog(
                                CycleLogEntity(
                                    startDateIso = startDate.trim(),
                                    endDateIso = endDate.trim(),
                                    flowIntensity = flow,
                                    symptomsNote = symptoms.trim()
                                )
                            )
                            showCycleDialog = false
                        }
                    }
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCycleDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
private fun WellnessCheckRow(
    label: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onToggle)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (checked) PinkoraSuccess else PinkoraDarkText
        )
    }
}
