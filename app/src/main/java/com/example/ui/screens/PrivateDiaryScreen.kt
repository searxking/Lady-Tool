package com.example.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppStrings
import com.example.core.i18n.LocalStrings
import com.example.data.repository.DecryptedDiaryEntry
import com.example.ui.components.PinkoraCard
import com.example.ui.components.PinkoraEmptyState
import com.example.ui.components.PinkoraTopBar
import com.example.ui.theme.PinkoraBorder
import com.example.ui.theme.PinkoraDanger
import com.example.ui.theme.PinkoraDarkText
import com.example.ui.theme.PinkoraLavender
import com.example.ui.theme.PinkoraLavenderSoft
import com.example.ui.theme.PinkoraLightPink
import com.example.ui.theme.PinkoraMutedText
import com.example.ui.theme.PinkoraPrimary
import com.example.ui.theme.PinkoraWhite
import kotlinx.coroutines.launch
import java.time.LocalDate

private val DIARY_MOODS = listOf("HAPPY", "CALM", "GRATEFUL", "REFLECTIVE", "TIRED", "INSPIRED")

private fun localizeMood(code: String, strings: AppStrings): String = when (code) {
    "HAPPY" -> strings.moodHappy
    "CALM" -> strings.moodCalm
    "GRATEFUL" -> strings.moodGrateful
    "REFLECTIVE" -> strings.moodReflective
    "TIRED" -> strings.moodTired
    else -> strings.moodInspired
}

@Composable
fun PrivateDiaryScreen(
    hasPin: Boolean,
    isUnlocked: Boolean,
    entries: List<DecryptedDiaryEntry>,
    onSetupPin: suspend (String) -> Unit,
    onVerifyPin: suspend (String) -> Boolean,
    onChangePin: suspend (String, String) -> Boolean,
    onLockNow: () -> Unit,
    onSaveEntry: (id: Long, title: String, body: String, moodTag: String, dateIso: String) -> Unit,
    onDeleteEntry: (Long) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Prevent screenshots / recent apps preview of sensitive diary content
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    var moodFilter by remember { mutableStateOf("ALL") }
    var editingEntry by remember { mutableStateOf<DecryptedDiaryEntry?>(null) }
    var showEntryDialog by remember { mutableStateOf(false) }
    var showChangePinDialog by remember { mutableStateOf(false) }

    if (!isUnlocked) {
        DiaryPinGate(
            hasPin = hasPin,
            onSetupPin = { pin -> scope.launch { onSetupPin(pin) } },
            onVerifyPin = onVerifyPin,
            onBack = onBack
        )
        return
    }

    val filtered = remember(entries, moodFilter) {
        if (moodFilter == "ALL") entries else entries.filter { it.moodTag == moodFilter }
    }

    Scaffold(
        containerColor = PinkoraLightPink,
        topBar = {
            PinkoraTopBar(
                title = strings.featDiary,
                subtitle = strings.diaryEncryptedNote,
                onBack = onBack,
                actions = {
                    TextButton(onClick = { showChangePinDialog = true }) {
                        Text(strings.diaryChangePin, color = PinkoraLavender)
                    }
                    IconButton(
                        onClick = onLockNow,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("diary_lock_now_btn")
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = strings.diaryLockNow, tint = PinkoraPrimary)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingEntry = null
                    showEntryDialog = true
                },
                containerColor = PinkoraLavender,
                contentColor = PinkoraWhite,
                modifier = Modifier.testTag("diary_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = strings.diaryNewEntry)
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
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = moodFilter == "ALL",
                            onClick = { moodFilter = "ALL" },
                            label = { Text(strings.all) }
                        )
                    }
                    items(DIARY_MOODS) { mood ->
                        FilterChip(
                            selected = moodFilter == mood,
                            onClick = { moodFilter = mood },
                            label = { Text(localizeMood(mood, strings)) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    PinkoraEmptyState(
                        icon = Icons.Rounded.LockOpen,
                        title = strings.featDiary,
                        subtitle = strings.diaryNoEntries,
                        actionLabel = strings.diaryNewEntry,
                        onAction = {
                            editingEntry = null
                            showEntryDialog = true
                        }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { entry ->
                    PinkoraCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PinkoraDarkText
                                )
                                Text(
                                    text = "${entry.dateIso} • ${localizeMood(entry.moodTag, strings)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PinkoraLavender
                                )
                            }
                            IconButton(onClick = {
                                editingEntry = entry
                                showEntryDialog = true
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = PinkoraMutedText)
                            }
                            IconButton(onClick = { onDeleteEntry(entry.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = PinkoraDanger)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = entry.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PinkoraDarkText
                        )
                    }
                }
            }
        }
    }

    if (showEntryDialog) {
        DiaryEntryDialog(
            initial = editingEntry,
            strings = strings,
            onDismiss = { showEntryDialog = false },
            onSave = { title, body, mood, dateIso ->
                onSaveEntry(editingEntry?.id ?: 0, title, body, mood, dateIso)
                showEntryDialog = false
            }
        )
    }

    if (showChangePinDialog) {
        var currentPin by remember { mutableStateOf("") }
        var newPin by remember { mutableStateOf("") }
        var confirmPin by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showChangePinDialog = false },
            title = { Text(strings.diaryChangePin) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = currentPin,
                        onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) currentPin = it },
                        label = { Text(strings.diaryCurrentPin) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) newPin = it },
                        label = { Text(strings.diaryNewPin) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) confirmPin = it },
                        label = { Text(strings.diaryConfirmPinHint) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true
                    )
                    if (error != null) {
                        Text(error.orEmpty(), color = PinkoraDanger, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    when {
                        newPin.length !in 4..6 -> error = strings.diaryPinLengthError
                        newPin != confirmPin -> error = strings.diaryPinMismatch
                        else -> scope.launch {
                            val ok = onChangePin(currentPin, newPin)
                            if (ok) {
                                showChangePinDialog = false
                            } else {
                                error = strings.diaryWrongPin
                            }
                        }
                    }
                }) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangePinDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
private fun DiaryPinGate(
    hasPin: Boolean,
    onSetupPin: (String) -> Unit,
    onVerifyPin: suspend (String) -> Boolean,
    onBack: (() -> Unit)?
) {
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PinkoraLightPink)
    ) {
        PinkoraTopBar(title = strings.featDiary, onBack = onBack)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            PinkoraCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(PinkoraLavenderSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = PinkoraLavender,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (hasPin) strings.diaryLockedTitle else strings.diarySetupPinTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = PinkoraDarkText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (hasPin) strings.diaryEnterPinSubtitle else strings.diarySetupPinSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PinkoraMutedText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    OutlinedTextField(
                        value = pin,
                        onValueChange = {
                            if (it.length <= 6 && it.all(Char::isDigit)) {
                                pin = it
                                error = null
                            }
                        },
                        label = { Text(if (hasPin) strings.diaryCurrentPin else strings.diaryNewPin) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("diary_pin_input")
                    )
                    if (!hasPin) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = confirmPin,
                            onValueChange = {
                                if (it.length <= 6 && it.all(Char::isDigit)) {
                                    confirmPin = it
                                    error = null
                                }
                            },
                            label = { Text(strings.diaryConfirmPinHint) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("diary_confirm_pin_input")
                        )
                    }
                    if (error != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(error.orEmpty(), color = PinkoraDanger, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (pin.length !in 4..6) {
                                error = strings.diaryPinLengthError
                            } else if (!hasPin) {
                                if (pin != confirmPin) {
                                    error = strings.diaryPinMismatch
                                } else {
                                    onSetupPin(pin)
                                }
                            } else {
                                scope.launch {
                                    val valid = onVerifyPin(pin)
                                    if (!valid) {
                                        error = strings.diaryWrongPin
                                        pin = ""
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = PinkoraLavender),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("diary_unlock_btn")
                    ) {
                        Text(strings.confirm)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = PinkoraLightPink,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PinkoraBorder)
                    ) {
                        Text(
                            text = strings.diaryEncryptedNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = PinkoraMutedText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiaryEntryDialog(
    initial: DecryptedDiaryEntry?,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (title: String, body: String, mood: String, dateIso: String) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var body by remember { mutableStateOf(initial?.body ?: "") }
    var mood by remember { mutableStateOf(initial?.moodTag ?: "CALM") }
    var dateIso by remember { mutableStateOf(initial?.dateIso ?: LocalDate.now().toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.diaryNewEntry else strings.diaryEditEntry) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.diaryEntryTitle) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text(strings.diaryEntryBody) },
                    minLines = 4,
                    maxLines = 7
                )
                Text(strings.diaryMoodLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DIARY_MOODS.forEach { m ->
                        FilterChip(
                            selected = mood == m,
                            onClick = { mood = m },
                            label = { Text(localizeMood(m, strings)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = dateIso,
                    onValueChange = { dateIso = it },
                    label = { Text(strings.dateLabel) },
                    singleLine = true
                )
                if (error != null) {
                    Text(error.orEmpty(), color = PinkoraDanger, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = PinkoraLavender),
                onClick = {
                    if (title.isBlank() || body.isBlank()) {
                        error = strings.validationRequired
                    } else {
                        onSave(title.trim(), body.trim(), mood, dateIso.trim())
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
