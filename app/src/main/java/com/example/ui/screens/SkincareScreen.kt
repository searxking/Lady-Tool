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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.data.db.SkincareStepEntity
import com.example.ui.components.PinkoraCard
import com.example.ui.components.PinkoraEmptyState
import com.example.ui.components.PinkoraTopBar
import com.example.ui.theme.PinkoraDanger
import com.example.ui.theme.PinkoraDarkText
import com.example.ui.theme.PinkoraLightPink
import com.example.ui.theme.PinkoraMutedText
import com.example.ui.theme.PinkoraPrimary
import com.example.ui.theme.PinkoraRoseTint
import com.example.ui.theme.PinkoraWhite
import java.time.LocalDate

private val ROUTINE_KEYS = listOf("MORNING", "NIGHT", "CUSTOM")

@Composable
fun SkincareScreen(
    steps: List<SkincareStepEntity>,
    onSaveStep: (SkincareStepEntity) -> Unit,
    onDeleteStep: (SkincareStepEntity) -> Unit,
    onToggleToday: (SkincareStepEntity) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    val todayIso = remember { LocalDate.now().toString() }
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingStep by remember { mutableStateOf<SkincareStepEntity?>(null) }
    var showStepDialog by remember { mutableStateOf(false) }

    val routineType = ROUTINE_KEYS[selectedTab]
    val routineSteps = remember(steps, routineType) {
        steps.filter { it.routineType == routineType }
    }
    val completedCount = routineSteps.count { it.isCompletedToday && it.lastCompletedDateIso == todayIso }

    Scaffold(
        containerColor = PinkoraLightPink,
        topBar = {
            PinkoraTopBar(
                title = strings.featSkincare,
                subtitle = strings.featSkincareDesc,
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingStep = null
                    showStepDialog = true
                },
                containerColor = PinkoraPrimary,
                contentColor = PinkoraWhite,
                modifier = Modifier.testTag("skincare_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = strings.addSkincareStep)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val tabLabels = listOf(strings.morningRoutine, strings.nightRoutine, strings.customChecklist)
            TabRow(selectedTabIndex = selectedTab, containerColor = PinkoraWhite) {
                tabLabels.forEachIndexed { index, label ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(label) }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (routineSteps.isNotEmpty()) {
                    item {
                        PinkoraCard {
                            Text(
                                text = strings.routineProgress(completedCount, routineSteps.size),
                                style = MaterialTheme.typography.titleSmall,
                                color = PinkoraDarkText
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { completedCount.toFloat() / routineSteps.size },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = PinkoraPrimary,
                                trackColor = PinkoraRoseTint
                            )
                        }
                    }
                }

                if (routineSteps.isEmpty()) {
                    item {
                        PinkoraEmptyState(
                            icon = Icons.Rounded.FaceRetouchingNatural,
                            title = tabLabels[selectedTab],
                            subtitle = strings.noSkincareSteps,
                            actionLabel = strings.addSkincareStep,
                            onAction = {
                                editingStep = null
                                showStepDialog = true
                            }
                        )
                    }
                } else {
                    items(routineSteps, key = { it.id }) { step ->
                        val isDoneToday = step.isCompletedToday && step.lastCompletedDateIso == todayIso
                        PinkoraCard(onClick = { onToggleToday(step) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isDoneToday,
                                    onCheckedChange = { onToggleToday(step) }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = step.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        textDecoration = if (isDoneToday) TextDecoration.LineThrough else TextDecoration.None,
                                        color = if (isDoneToday) PinkoraMutedText else PinkoraDarkText
                                    )
                                    if (step.productName.isNotBlank()) {
                                        Text(
                                            text = step.productName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = PinkoraPrimary
                                        )
                                    }
                                    if (step.notes.isNotBlank()) {
                                        Text(
                                            text = step.notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = PinkoraMutedText
                                        )
                                    }
                                }
                                IconButton(onClick = {
                                    editingStep = step
                                    showStepDialog = true
                                }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = PinkoraMutedText)
                                }
                                IconButton(onClick = { onDeleteStep(step) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = PinkoraDanger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStepDialog) {
        var title by remember { mutableStateOf(editingStep?.title ?: "") }
        var product by remember { mutableStateOf(editingStep?.productName ?: "") }
        var notes by remember { mutableStateOf(editingStep?.notes ?: "") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showStepDialog = false },
            title = { Text(if (editingStep == null) strings.addSkincareStep else strings.editSkincareStep) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(strings.stepTitle) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = product,
                        onValueChange = { product = it },
                        label = { Text(strings.productName) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(strings.productNotes) },
                        maxLines = 3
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
                        if (title.isBlank()) {
                            error = strings.validationRequired
                        } else {
                            onSaveStep(
                                SkincareStepEntity(
                                    id = editingStep?.id ?: 0,
                                    routineType = editingStep?.routineType ?: routineType,
                                    title = title.trim(),
                                    productName = product.trim(),
                                    notes = notes.trim(),
                                    orderIndex = editingStep?.orderIndex ?: routineSteps.size,
                                    isCompletedToday = editingStep?.isCompletedToday ?: false,
                                    lastCompletedDateIso = editingStep?.lastCompletedDateIso ?: ""
                                )
                            )
                            showStepDialog = false
                        }
                    }
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showStepDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}
