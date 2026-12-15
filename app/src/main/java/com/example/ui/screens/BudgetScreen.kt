package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppStrings
import com.example.core.i18n.LocalStrings
import com.example.core.preferences.AppLanguage
import com.example.core.preferences.UserPreferencesState
import com.example.data.db.BudgetTransactionEntity
import com.example.ui.components.PinkoraCard
import com.example.ui.components.PinkoraEmptyState
import com.example.ui.components.PinkoraTopBar
import com.example.ui.theme.PinkoraDanger
import com.example.ui.theme.PinkoraDangerBg
import com.example.ui.theme.PinkoraDarkText
import com.example.ui.theme.PinkoraLavender
import com.example.ui.theme.PinkoraLightPink
import com.example.ui.theme.PinkoraMutedText
import com.example.ui.theme.PinkoraPrimary
import com.example.ui.theme.PinkoraRoseTint
import com.example.ui.theme.PinkoraSuccess
import com.example.ui.theme.PinkoraSuccessBg
import com.example.ui.theme.PinkoraWhite
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val BUDGET_CATEGORIES = listOf(
    "GROCERIES", "BEAUTY", "CLOTHING", "HOME", "HEALTH", "BILLS", "SALARY", "OTHER"
)

private fun localizeBudgetCategory(code: String, strings: AppStrings): String = when (code) {
    "GROCERIES" -> strings.catGroceries
    "BEAUTY" -> strings.catBeauty
    "CLOTHING" -> strings.catClothing
    "HOME" -> strings.catHome
    "HEALTH" -> strings.catHealth
    "BILLS" -> strings.catBills
    "SALARY" -> strings.catSalary
    else -> strings.catOther
}

@Composable
fun BudgetScreen(
    transactions: List<BudgetTransactionEntity>,
    preferences: UserPreferencesState,
    onSaveTransaction: (BudgetTransactionEntity) -> Unit,
    onDeleteTransaction: (BudgetTransactionEntity) -> Unit,
    onSetBudgetGoal: (Double, String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    var selectedMonth by remember { mutableStateOf(YearMonth.now()) }
    var editingTx by remember { mutableStateOf<BudgetTransactionEntity?>(null) }
    var showTxDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }

    val locale = if (preferences.language == AppLanguage.URDU) Locale("ur") else Locale.ENGLISH
    val monthLabel = remember(selectedMonth, preferences.language) {
        selectedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
    }

    val monthPrefix = selectedMonth.toString()
    val monthTxs = remember(transactions, monthPrefix) {
        transactions.filter { it.dateIso.startsWith(monthPrefix) }
    }
    val totalIncome = remember(monthTxs) { monthTxs.filter { it.isIncome }.sumOf { it.amount } }
    val totalExpense = remember(monthTxs) { monthTxs.filter { !it.isIncome }.sumOf { it.amount } }
    val netBalance = totalIncome - totalExpense
    val categoryTotals = remember(monthTxs) {
        monthTxs.filter { !it.isIncome }
            .groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
            .entries
            .sortedByDescending { it.value }
    }
    val currency = preferences.currencySymbol

    Scaffold(
        containerColor = PinkoraLightPink,
        topBar = {
            PinkoraTopBar(
                title = strings.featBudget,
                subtitle = monthLabel,
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { showGoalDialog = true },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = strings.setBudgetGoal,
                            tint = PinkoraDarkText
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTx = null
                    showTxDialog = true
                },
                containerColor = PinkoraPrimary,
                contentColor = PinkoraWhite,
                modifier = Modifier.testTag("budget_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = strings.addTransaction)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Month Navigator
            item {
                PinkoraCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { selectedMonth = selectedMonth.minusMonths(1) }) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = null)
                        }
                        Text(
                            text = monthLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = PinkoraDarkText
                        )
                        IconButton(onClick = { selectedMonth = selectedMonth.plusMonths(1) }) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
                        }
                    }
                }
            }

            // Monthly Report Summary Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = PinkoraWhite,
                    border = BorderStroke(1.dp, PinkoraRoseTint),
                    shadowElevation = 3.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(PinkoraWhite, PinkoraRoseTint.copy(alpha = 0.45f))
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Text(
                            text = strings.monthlyReport,
                            style = MaterialTheme.typography.labelLarge,
                            color = PinkoraMutedText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$currency${netBalance.roundToInt()}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = if (netBalance >= 0) PinkoraDarkText else PinkoraDanger,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.balance,
                            style = MaterialTheme.typography.bodySmall,
                            color = PinkoraMutedText
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = PinkoraSuccessBg,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(strings.income, style = MaterialTheme.typography.labelSmall, color = PinkoraSuccess)
                                    Text(
                                        "$currency${totalIncome.roundToInt()}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PinkoraDarkText
                                    )
                                }
                            }
                            Surface(
                                color = PinkoraDangerBg,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(strings.expense, style = MaterialTheme.typography.labelSmall, color = PinkoraDanger)
                                    Text(
                                        "$currency${totalExpense.roundToInt()}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PinkoraDarkText
                                    )
                                }
                            }
                        }
                        if (preferences.monthlyBudgetLimit > 0.0) {
                            Spacer(modifier = Modifier.height(14.dp))
                            val ratio = (totalExpense / preferences.monthlyBudgetLimit).toFloat().coerceIn(0f, 1f)
                            val pct = ((totalExpense / preferences.monthlyBudgetLimit) * 100).roundToInt()
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = if (pct > 90) PinkoraDanger else PinkoraPrimary,
                                trackColor = PinkoraRoseTint
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = strings.budgetUsedPercent(pct),
                                style = MaterialTheme.typography.labelMedium,
                                color = PinkoraMutedText
                            )
                        }
                    }
                }
            }

            // Spending Breakdown by Category
            if (categoryTotals.isNotEmpty()) {
                item {
                    PinkoraCard {
                        Text(
                            text = strings.spendingByCategory,
                            style = MaterialTheme.typography.titleMedium,
                            color = PinkoraDarkText
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        categoryTotals.forEach { (cat, sum) ->
                            val pct = if (totalExpense > 0) (sum / totalExpense).toFloat().coerceIn(0f, 1f) else 0f
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = localizeBudgetCategory(cat, strings),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PinkoraDarkText
                                    )
                                    Text(
                                        text = "$currency${sum.roundToInt()}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PinkoraDarkText
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { pct },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = PinkoraLavender,
                                    trackColor = PinkoraRoseTint
                                )
                            }
                        }
                    }
                }
            }

            if (monthTxs.isEmpty()) {
                item {
                    PinkoraEmptyState(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        title = strings.noTransactionsYet,
                        subtitle = strings.emptyHint,
                        actionLabel = strings.addTransaction,
                        onAction = {
                            editingTx = null
                            showTxDialog = true
                        }
                    )
                }
            } else {
                items(monthTxs, key = { it.id }) { tx ->
                    PinkoraCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(if (tx.isIncome) PinkoraSuccess else PinkoraPrimary)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tx.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PinkoraDarkText
                                )
                                Text(
                                    text = "${localizeBudgetCategory(tx.category, strings)} • ${tx.dateIso}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PinkoraMutedText
                                )
                                if (tx.note.isNotBlank()) {
                                    Text(
                                        text = tx.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PinkoraMutedText
                                    )
                                }
                            }
                            Text(
                                text = (if (tx.isIncome) "+" else "-") + "$currency${tx.amount.roundToInt()}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (tx.isIncome) PinkoraSuccess else PinkoraDanger
                            )
                            IconButton(onClick = {
                                editingTx = tx
                                showTxDialog = true
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = PinkoraMutedText)
                            }
                            IconButton(onClick = { onDeleteTransaction(tx) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = PinkoraDanger)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTxDialog) {
        BudgetTransactionDialog(
            initial = editingTx,
            strings = strings,
            onDismiss = { showTxDialog = false },
            onSave = {
                onSaveTransaction(it)
                showTxDialog = false
            }
        )
    }

    if (showGoalDialog) {
        var goalDraft by remember {
            mutableStateOf(
                if (preferences.monthlyBudgetLimit > 0) preferences.monthlyBudgetLimit.toInt().toString() else ""
            )
        }
        var currDraft by remember { mutableStateOf(preferences.currencySymbol) }
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            title = { Text(strings.setBudgetGoal) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = currDraft,
                        onValueChange = { if (it.length <= 4) currDraft = it },
                        label = { Text(strings.currencyLabel) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = goalDraft,
                        onValueChange = { goalDraft = it },
                        label = { Text(strings.monthlyBudgetGoal) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSetBudgetGoal(goalDraft.toDoubleOrNull() ?: 0.0, currDraft)
                    showGoalDialog = false
                }) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BudgetTransactionDialog(
    initial: BudgetTransactionEntity?,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (BudgetTransactionEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var amountText by remember { mutableStateOf(initial?.amount?.toString() ?: "") }
    var isIncome by remember { mutableStateOf(initial?.isIncome ?: false) }
    var category by remember { mutableStateOf(initial?.category ?: "GROCERIES") }
    var dateIso by remember { mutableStateOf(initial?.dateIso ?: LocalDate.now().toString()) }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.addTransaction else strings.editTransaction) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !isIncome,
                        onClick = { isIncome = false },
                        label = { Text(strings.expense) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = isIncome,
                        onClick = {
                            isIncome = true
                            category = "SALARY"
                        },
                        label = { Text(strings.income) },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.transactionTitle) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(strings.amount) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(strings.category, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BUDGET_CATEGORIES.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(localizeBudgetCategory(cat, strings)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = dateIso,
                    onValueChange = { dateIso = it },
                    label = { Text(strings.dateLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(strings.noteOptional) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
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
                    val parsedAmount = amountText.toDoubleOrNull()
                    val validDate = runCatching { LocalDate.parse(dateIso.trim()) }.isSuccess
                    when {
                        title.isBlank() -> error = strings.validationRequired
                        parsedAmount == null || parsedAmount <= 0.0 -> error = strings.validationPositiveNumber
                        !validDate -> error = strings.dateLabel
                        else -> onSave(
                            BudgetTransactionEntity(
                                id = initial?.id ?: 0,
                                title = title.trim(),
                                amount = parsedAmount,
                                isIncome = isIncome,
                                category = category,
                                note = note.trim(),
                                dateIso = dateIso.trim()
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
