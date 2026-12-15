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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.data.db.ShoppingItemEntity
import com.example.data.db.ShoppingListEntity
import com.example.ui.components.PinkoraCard
import com.example.ui.components.PinkoraEmptyState
import com.example.ui.components.PinkoraTopBar
import com.example.ui.theme.PinkoraDanger
import com.example.ui.theme.PinkoraDarkText
import com.example.ui.theme.PinkoraLavender
import com.example.ui.theme.PinkoraLightPink
import com.example.ui.theme.PinkoraMutedText
import com.example.ui.theme.PinkoraPrimary
import com.example.ui.theme.PinkoraRoseTint
import com.example.ui.theme.PinkoraSuccess
import com.example.ui.theme.PinkoraWhite
import kotlin.math.roundToInt

@Composable
fun ShoppingScreen(
    lists: List<ShoppingListEntity>,
    allItems: List<ShoppingItemEntity>,
    currencySymbol: String,
    onSaveList: (ShoppingListEntity, (Long) -> Unit) -> Unit,
    onDeleteList: (ShoppingListEntity) -> Unit,
    onSaveItem: (ShoppingItemEntity) -> Unit,
    onDeleteItem: (ShoppingItemEntity) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    var selectedListId by remember { mutableStateOf<Long?>(null) }
    var showNewListDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ShoppingItemEntity?>(null) }
    var showItemDialog by remember { mutableStateOf(false) }

    LaunchedEffect(lists) {
        if (selectedListId == null || lists.none { it.id == selectedListId }) {
            selectedListId = lists.firstOrNull()?.id
        }
    }

    val activeList = lists.firstOrNull { it.id == selectedListId }
    val listItems = remember(allItems, selectedListId) {
        allItems.filter { it.listId == selectedListId }
    }
    val totalEstimate = remember(listItems) { listItems.sumOf { it.quantity * it.unitPrice } }
    val purchasedTotal = remember(listItems) {
        listItems.filter { it.isPurchased }.sumOf { it.quantity * it.unitPrice }
    }
    val remainingTotal = (totalEstimate - purchasedTotal).coerceAtLeast(0.0)
    val doneCount = listItems.count { it.isPurchased }

    Scaffold(
        containerColor = PinkoraLightPink,
        topBar = {
            PinkoraTopBar(
                title = strings.featShopping,
                subtitle = activeList?.name ?: strings.shoppingLists,
                onBack = onBack,
                actions = {
                    if (activeList != null) {
                        IconButton(onClick = { onDeleteList(activeList) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = PinkoraDanger)
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (activeList != null) {
                FloatingActionButton(
                    onClick = {
                        editingItem = null
                        showItemDialog = true
                    },
                    containerColor = PinkoraLavender,
                    contentColor = PinkoraWhite,
                    modifier = Modifier.testTag("shopping_add_item_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = strings.addItem)
                }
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
            // Multiple Lists Selector
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(lists, key = { it.id }) { list ->
                        FilterChip(
                            selected = list.id == selectedListId,
                            onClick = { selectedListId = list.id },
                            label = { Text(list.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PinkoraPrimary,
                                selectedLabelColor = PinkoraWhite
                            )
                        )
                    }
                    item {
                        OutlinedButton(
                            onClick = { showNewListDialog = true },
                            shape = RoundedCornerShape(50)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.newList)
                        }
                    }
                }
            }

            if (activeList == null) {
                item {
                    PinkoraEmptyState(
                        icon = Icons.Rounded.ShoppingBag,
                        title = strings.shoppingLists,
                        subtitle = strings.noShoppingLists,
                        actionLabel = strings.newList,
                        onAction = { showNewListDialog = true }
                    )
                }
            } else {
                // Shopping Totals Card
                item {
                    PinkoraCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(strings.totalEstimate, style = MaterialTheme.typography.labelSmall, color = PinkoraMutedText)
                                Text("$currencySymbol${totalEstimate.roundToInt()}", style = MaterialTheme.typography.titleLarge, color = PinkoraDarkText)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(strings.purchasedTotal, style = MaterialTheme.typography.labelSmall, color = PinkoraSuccess)
                                Text("$currencySymbol${purchasedTotal.roundToInt()}", style = MaterialTheme.typography.titleMedium, color = PinkoraSuccess)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(strings.remainingTotal, style = MaterialTheme.typography.labelSmall, color = PinkoraPrimary)
                                Text("$currencySymbol${remainingTotal.roundToInt()}", style = MaterialTheme.typography.titleMedium, color = PinkoraPrimary)
                            }
                        }
                        if (listItems.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { doneCount.toFloat() / listItems.size },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = PinkoraSuccess,
                                trackColor = PinkoraRoseTint
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = strings.itemsCompleted(doneCount, listItems.size),
                                style = MaterialTheme.typography.labelMedium,
                                color = PinkoraMutedText
                            )
                        }
                    }
                }

                if (listItems.isEmpty()) {
                    item {
                        PinkoraEmptyState(
                            icon = Icons.Rounded.ShoppingBag,
                            title = activeList.name,
                            subtitle = strings.noShoppingItems,
                            actionLabel = strings.addItem,
                            onAction = {
                                editingItem = null
                                showItemDialog = true
                            }
                        )
                    }
                } else {
                    items(listItems, key = { it.id }) { item ->
                        PinkoraCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = item.isPurchased,
                                    onCheckedChange = { checked ->
                                        onSaveItem(item.copy(isPurchased = checked))
                                    }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        textDecoration = if (item.isPurchased) TextDecoration.LineThrough else TextDecoration.None,
                                        color = if (item.isPurchased) PinkoraMutedText else PinkoraDarkText
                                    )
                                    Text(
                                        text = "${item.quantity} × $currencySymbol${item.unitPrice.roundToInt()} = $currencySymbol${(item.quantity * item.unitPrice).roundToInt()}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PinkoraMutedText
                                    )
                                }
                                IconButton(onClick = {
                                    editingItem = item
                                    showItemDialog = true
                                }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = PinkoraMutedText)
                                }
                                IconButton(onClick = { onDeleteItem(item) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = PinkoraDanger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewListDialog) {
        var listName by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showNewListDialog = false },
            title = { Text(strings.newList) },
            text = {
                Column {
                    OutlinedTextField(
                        value = listName,
                        onValueChange = { listName = it },
                        label = { Text(strings.listName) },
                        singleLine = true
                    )
                    if (error != null) {
                        Text(error.orEmpty(), color = PinkoraDanger, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (listName.isBlank()) {
                        error = strings.validationRequired
                    } else {
                        onSaveList(ShoppingListEntity(name = listName.trim())) { newId ->
                            selectedListId = newId
                        }
                        showNewListDialog = false
                    }
                }) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewListDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showItemDialog && activeList != null) {
        var name by remember { mutableStateOf(editingItem?.name ?: "") }
        var qtyText by remember { mutableStateOf((editingItem?.quantity ?: 1).toString()) }
        var priceText by remember { mutableStateOf(editingItem?.unitPrice?.toString() ?: "") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showItemDialog = false },
            title = { Text(if (editingItem == null) strings.addItem else strings.editItem) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.itemName) },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = qtyText,
                            onValueChange = { qtyText = it },
                            label = { Text(strings.quantity) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it },
                            label = { Text(strings.unitPrice) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (error != null) {
                        Text(error.orEmpty(), color = PinkoraDanger, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = PinkoraLavender),
                    onClick = {
                        val qty = qtyText.toIntOrNull() ?: 0
                        val price = priceText.toDoubleOrNull() ?: 0.0
                        when {
                            name.isBlank() -> error = strings.validationRequired
                            qty <= 0 || price < 0.0 -> error = strings.validationPositiveNumber
                            else -> {
                                onSaveItem(
                                    ShoppingItemEntity(
                                        id = editingItem?.id ?: 0,
                                        listId = activeList.id,
                                        name = name.trim(),
                                        quantity = qty,
                                        unitPrice = price,
                                        isPurchased = editingItem?.isPurchased ?: false
                                    )
                                )
                                showItemDialog = false
                            }
                        }
                    }
                ) {
                    Text(strings.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showItemDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}
