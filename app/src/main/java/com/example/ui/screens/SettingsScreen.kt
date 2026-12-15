package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.core.preferences.AppLanguage
import com.example.core.preferences.UserPreferencesState
import com.example.ui.components.PinkoraCard
import com.example.ui.components.PinkoraTopBar
import com.example.ui.theme.PinkoraDanger
import com.example.ui.theme.PinkoraDarkText
import com.example.ui.theme.PinkoraLavender
import com.example.ui.theme.PinkoraLavenderSoft
import com.example.ui.theme.PinkoraLightPink
import com.example.ui.theme.PinkoraMutedText
import com.example.ui.theme.PinkoraPrimary
import com.example.ui.theme.PinkoraRoseTint
import com.example.ui.theme.PinkoraSuccess
import com.example.ui.theme.PinkoraWhite
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    preferences: UserPreferencesState,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetUserName: (String) -> Unit,
    onSetBudgetGoal: (Double, String) -> Unit,
    onSetWellnessGoals: (Int, Float) -> Unit,
    onSetCycleTracking: (Boolean, Int) -> Unit,
    onSetDiaryTimeout: (Int) -> Unit,
    onChangeDiaryPin: suspend (String, String) -> Boolean,
    onSetupDiaryPin: suspend (String) -> Unit,
    onDeleteAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()

    var nameDraft by remember(preferences.userName) { mutableStateOf(preferences.userName) }
    var budgetLimitDraft by remember(preferences.monthlyBudgetLimit) {
        mutableStateOf(
            if (preferences.monthlyBudgetLimit > 0) preferences.monthlyBudgetLimit.toInt().toString()
            else ""
        )
    }
    var currencyDraft by remember(preferences.currencySymbol) {
        mutableStateOf(preferences.currencySymbol)
    }
    var waterGoalDraft by remember(preferences.dailyWaterGoal) {
        mutableStateOf(preferences.dailyWaterGoal.toString())
    }
    var sleepGoalDraft by remember(preferences.dailySleepGoalHours) {
        mutableStateOf(preferences.dailySleepGoalHours.toString())
    }
    var cycleLenDraft by remember(preferences.averageCycleLength) {
        mutableStateOf(preferences.averageCycleLength.toString())
    }
    var showChangePinDialog by remember { mutableStateOf(false) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PinkoraLightPink)
    ) {
        PinkoraTopBar(title = strings.settingsTitle)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (statusMessage != null) {
                item {
                    PinkoraCard(containerColor = PinkoraRoseTint) {
                        Text(
                            text = statusMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = PinkoraDarkText
                        )
                    }
                }
            }

            // Language Switcher
            item {
                PinkoraCard {
                    Text(
                        text = strings.languageSection,
                        style = MaterialTheme.typography.titleMedium,
                        color = PinkoraDarkText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = preferences.language == AppLanguage.ENGLISH,
                            onClick = { onSetLanguage(AppLanguage.ENGLISH) },
                            label = { Text(strings.languageEnglish) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PinkoraPrimary,
                                selectedLabelColor = PinkoraWhite
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("settings_lang_en")
                        )
                        FilterChip(
                            selected = preferences.language == AppLanguage.URDU,
                            onClick = { onSetLanguage(AppLanguage.URDU) },
                            label = { Text(strings.languageUrdu) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PinkoraLavender,
                                selectedLabelColor = PinkoraWhite
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("settings_lang_ur")
                        )
                    }
                }
            }

            // Personalization & Budget Target
            item {
                PinkoraCard {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        label = { Text(strings.profileNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = currencyDraft,
                            onValueChange = { if (it.length <= 4) currencyDraft = it },
                            label = { Text(strings.currencyLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(0.35f)
                        )
                        OutlinedTextField(
                            value = budgetLimitDraft,
                            onValueChange = { budgetLimitDraft = it },
                            label = { Text(strings.monthlyBudgetGoal) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.65f)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onSetUserName(nameDraft)
                            onSetBudgetGoal(budgetLimitDraft.toDoubleOrNull() ?: 0.0, currencyDraft)
                            statusMessage = strings.save
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = PinkoraPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                    ) {
                        Text(strings.save)
                    }
                }
            }

            // Diary Security & Auto-Lock
            item {
                PinkoraCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = PinkoraLavender)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.securitySection,
                            style = MaterialTheme.typography.titleMedium,
                            color = PinkoraDarkText
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = strings.diaryTimeoutLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = PinkoraMutedText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val timeouts = listOf(
                        0 to strings.timeoutImmediate,
                        1 to strings.timeout1Min,
                        5 to strings.timeout5Min,
                        15 to strings.timeout15Min
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        timeouts.forEach { (mins, label) ->
                            FilterChip(
                                selected = preferences.diaryAutoLockMinutes == mins,
                                onClick = { onSetDiaryTimeout(mins) },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showChangePinDialog = true },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, PinkoraLavender),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("settings_change_pin_btn")
                    ) {
                        Text(
                            text = if (preferences.hasDiaryPin) strings.diaryChangePin else strings.diarySetupPinTitle,
                            color = PinkoraLavender
                        )
                    }
                }
            }

            // Wellness Targets & Cycle Toggle
            item {
                PinkoraCard {
                    Text(
                        text = strings.wellnessGoalsSection,
                        style = MaterialTheme.typography.titleMedium,
                        color = PinkoraDarkText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = waterGoalDraft,
                            onValueChange = { waterGoalDraft = it },
                            label = { Text(strings.waterGoalLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = sleepGoalDraft,
                            onValueChange = { sleepGoalDraft = it },
                            label = { Text(strings.sleepGoalLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.cycleEnableLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PinkoraDarkText
                        )
                        Switch(
                            checked = preferences.cycleTrackingEnabled,
                            onCheckedChange = { enabled ->
                                onSetCycleTracking(enabled, cycleLenDraft.toIntOrNull() ?: 28)
                            }
                        )
                    }
                    if (preferences.cycleTrackingEnabled) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = cycleLenDraft,
                            onValueChange = { cycleLenDraft = it },
                            label = { Text(strings.cycleLengthLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onSetWellnessGoals(
                                waterGoalDraft.toIntOrNull() ?: 8,
                                sleepGoalDraft.toFloatOrNull() ?: 8f
                            )
                            onSetCycleTracking(
                                preferences.cycleTrackingEnabled,
                                cycleLenDraft.toIntOrNull() ?: 28
                            )
                            statusMessage = strings.save
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = PinkoraLavender),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                    ) {
                        Text(strings.save)
                    }
                }
            }

            // Offline & Zero-Permission Guarantee + Data Deletion
            item {
                PinkoraCard(containerColor = PinkoraLavenderSoft) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = PinkoraSuccess
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.privacyGuaranteeTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = PinkoraDarkText
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.privacyGuaranteeBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = PinkoraMutedText
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = { showDeleteAllDialog = true },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, PinkoraDanger),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("erase_all_data_btn")
                    ) {
                        Icon(
                            Icons.Rounded.DeleteForever,
                            contentDescription = null,
                            tint = PinkoraDanger
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.deleteAllData, color = PinkoraDanger)
                    }
                }
            }
        }
    }

    if (showChangePinDialog) {
        var currentPin by remember { mutableStateOf("") }
        var newPin by remember { mutableStateOf("") }
        var confirmPin by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showChangePinDialog = false },
            title = {
                Text(if (preferences.hasDiaryPin) strings.diaryChangePin else strings.diarySetupPinTitle)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (preferences.hasDiaryPin) {
                        OutlinedTextField(
                            value = currentPin,
                            onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) currentPin = it },
                            label = { Text(strings.diaryCurrentPin) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true
                        )
                    }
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
                            if (preferences.hasDiaryPin) {
                                val ok = onChangeDiaryPin(currentPin, newPin)
                                if (!ok) {
                                    error = strings.diaryWrongPin
                                } else {
                                    statusMessage = strings.diaryPinUpdated
                                    showChangePinDialog = false
                                }
                            } else {
                                onSetupDiaryPin(newPin)
                                statusMessage = strings.diaryPinUpdated
                                showChangePinDialog = false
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

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = { Text(strings.deleteAllConfirmTitle) },
            text = { Text(strings.deleteAllConfirmBody) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = PinkoraDanger),
                    onClick = {
                        onDeleteAllData()
                        showDeleteAllDialog = false
                        statusMessage = strings.dataClearedMsg
                    }
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}
