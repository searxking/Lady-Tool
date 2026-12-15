package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppStrings
import com.example.core.i18n.LocalStrings
import com.example.data.db.OutfitPlanEntity
import com.example.data.db.WardrobeItemEntity
import com.example.ui.components.PinkoraCard
import com.example.ui.components.PinkoraEmptyState
import com.example.ui.components.PinkoraTopBar
import com.example.ui.theme.PinkoraDanger
import com.example.ui.theme.PinkoraDarkText
import com.example.ui.theme.PinkoraLavender
import com.example.ui.theme.PinkoraLightPink
import com.example.ui.theme.PinkoraMutedText
import com.example.ui.theme.PinkoraPrimary
import com.example.ui.theme.PinkoraPrimaryDeep
import com.example.ui.theme.PinkoraWhite
import java.time.LocalDate

private val OCCASIONS = listOf("CASUAL", "WORK", "PARTY", "FESTIVE", "TRAVEL")
private val WARDROBE_CATS = listOf("TOP", "BOTTOM", "DRESS", "SHOES", "ACCESSORY", "SCARF")
private val SEASONS = listOf("ALL", "SUMMER", "WINTER")

private fun localizeOccasion(code: String, strings: AppStrings): String = when (code) {
    "WORK" -> strings.occWork
    "PARTY" -> strings.occParty
    "FESTIVE" -> strings.occFestive
    "TRAVEL" -> strings.occTravel
    else -> strings.occCasual
}

private fun localizeWardrobeCategory(code: String, strings: AppStrings): String = when (code) {
    "TOP" -> strings.wardTop
    "BOTTOM" -> strings.wardBottom
    "DRESS" -> strings.wardDress
    "SHOES" -> strings.wardShoes
    "ACCESSORY" -> strings.wardAccessory
    else -> strings.wardScarf
}

private fun localizeSeason(code: String, strings: AppStrings): String = when (code) {
    "SUMMER" -> strings.seasonSummer
    "WINTER" -> strings.seasonWinter
    else -> strings.seasonAll
}

@Composable
fun FashionPlannerScreen(
    outfits: List<OutfitPlanEntity>,
    wardrobe: List<WardrobeItemEntity>,
    onSaveOutfit: (OutfitPlanEntity) -> Unit,
    onDeleteOutfit: (OutfitPlanEntity) -> Unit,
    onSaveWardrobe: (WardrobeItemEntity) -> Unit,
    onDeleteWardrobe: (WardrobeItemEntity) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var occasionFilter by remember { mutableStateOf("ALL") }
    var favOnly by remember { mutableStateOf(false) }
    var editingOutfit by remember { mutableStateOf<OutfitPlanEntity?>(null) }
    var showOutfitDialog by remember { mutableStateOf(false) }
    var editingWardrobe by remember { mutableStateOf<WardrobeItemEntity?>(null) }
    var showWardrobeDialog by remember { mutableStateOf(false) }

    val filteredOutfits = remember(outfits, occasionFilter, favOnly) {
        outfits.filter { o ->
            (occasionFilter == "ALL" || o.occasion == occasionFilter) && (!favOnly || o.isFavorite)
        }
    }

    Scaffold(
        containerColor = PinkoraLightPink,
        topBar = {
            PinkoraTopBar(
                title = strings.featFashion,
                subtitle = strings.featFashionDesc,
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 0) {
                        editingOutfit = null
                        showOutfitDialog = true
                    } else {
                        editingWardrobe = null
                        showWardrobeDialog = true
                    }
                },
                containerColor = PinkoraPrimaryDeep,
                contentColor = PinkoraWhite,
                modifier = Modifier.testTag("fashion_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = strings.add)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = selectedTab, containerColor = PinkoraWhite) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(strings.outfitsTab) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(strings.wardrobeTab) }
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = favOnly,
                                    onClick = { favOnly = !favOnly },
                                    label = { Text(strings.favorites) }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = occasionFilter == "ALL",
                                    onClick = { occasionFilter = "ALL" },
                                    label = { Text(strings.all) }
                                )
                            }
                            items(OCCASIONS) { occ ->
                                FilterChip(
                                    selected = occasionFilter == occ,
                                    onClick = { occasionFilter = occ },
                                    label = { Text(localizeOccasion(occ, strings)) }
                                )
                            }
                        }
                    }

                    if (filteredOutfits.isEmpty()) {
                        item {
                            PinkoraEmptyState(
                                icon = Icons.Rounded.Checkroom,
                                title = strings.outfitsTab,
                                subtitle = strings.noOutfitsYet,
                                actionLabel = strings.addOutfit,
                                onAction = {
                                    editingOutfit = null
                                    showOutfitDialog = true
                                }
                            )
                        }
                    } else {
                        items(filteredOutfits, key = { it.id }) { outfit ->
                            PinkoraCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = outfit.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PinkoraDarkText
                                        )
                                        Text(
                                            text = buildString {
                                                append(localizeOccasion(outfit.occasion, strings))
                                                if (outfit.plannedDateIso.isNotBlank()) {
                                                    append(" • ")
                                                    append(outfit.plannedDateIso)
                                                }
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PinkoraLavender
                                        )
                                    }
                                    IconButton(onClick = {
                                        onSaveOutfit(outfit.copy(isFavorite = !outfit.isFavorite))
                                    }) {
                                        Icon(
                                            imageVector = if (outfit.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = strings.favorites,
                                            tint = PinkoraPrimary
                                        )
                                    }
                                    IconButton(onClick = {
                                        editingOutfit = outfit
                                        showOutfitDialog = true
                                    }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = PinkoraMutedText)
                                    }
                                    IconButton(onClick = { onDeleteOutfit(outfit) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = PinkoraDanger)
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = outfit.itemSummary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PinkoraDarkText
                                )
                                if (outfit.fashionNotes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = outfit.fashionNotes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PinkoraMutedText
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (wardrobe.isEmpty()) {
                        item {
                            PinkoraEmptyState(
                                icon = Icons.Rounded.Checkroom,
                                title = strings.wardrobeTab,
                                subtitle = strings.noWardrobeYet,
                                actionLabel = strings.addWardrobeItem,
                                onAction = {
                                    editingWardrobe = null
                                    showWardrobeDialog = true
                                }
                            )
                        }
                    } else {
                        items(wardrobe, key = { it.id }) { item ->
                            PinkoraCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = PinkoraDarkText
                                        )
                                        Text(
                                            text = listOfNotNull(
                                                localizeWardrobeCategory(item.category, strings),
                                                item.colorName.takeIf { it.isNotBlank() },
                                                localizeSeason(item.season, strings)
                                            ).joinToString(" • "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = PinkoraMutedText
                                        )
                                        if (item.notes.isNotBlank()) {
                                            Text(
                                                text = item.notes,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = PinkoraMutedText
                                            )
                                        }
                                    }
                                    IconButton(onClick = {
                                        editingWardrobe = item
                                        showWardrobeDialog = true
                                    }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = PinkoraMutedText)
                                    }
                                    IconButton(onClick = { onDeleteWardrobe(item) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = PinkoraDanger)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showOutfitDialog) {
        OutfitPlanDialog(
            initial = editingOutfit,
            wardrobe = wardrobe,
            strings = strings,
            onDismiss = { showOutfitDialog = false },
            onSave = {
                onSaveOutfit(it)
                showOutfitDialog = false
            }
        )
    }

    if (showWardrobeDialog) {
        WardrobeItemDialog(
            initial = editingWardrobe,
            strings = strings,
            onDismiss = { showWardrobeDialog = false },
            onSave = {
                onSaveWardrobe(it)
                showWardrobeDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OutfitPlanDialog(
    initial: OutfitPlanEntity?,
    wardrobe: List<WardrobeItemEntity>,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (OutfitPlanEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var occasion by remember { mutableStateOf(initial?.occasion ?: "CASUAL") }
    var itemSummary by remember { mutableStateOf(initial?.itemSummary ?: "") }
    var notes by remember { mutableStateOf(initial?.fashionNotes ?: "") }
    var dateIso by remember { mutableStateOf(initial?.plannedDateIso ?: LocalDate.now().toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.addOutfit else strings.editOutfit) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.outfitTitle) },
                    singleLine = true
                )
                Text(strings.occasionLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OCCASIONS.forEach { occ ->
                        FilterChip(
                            selected = occasion == occ,
                            onClick = { occasion = occ },
                            label = { Text(localizeOccasion(occ, strings)) }
                        )
                    }
                }
                if (wardrobe.isNotEmpty()) {
                    Text(strings.pickWardrobeItems, style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        wardrobe.forEach { wItem ->
                            FilterChip(
                                selected = itemSummary.contains(wItem.name, ignoreCase = true),
                                onClick = {
                                    itemSummary = if (itemSummary.isBlank()) wItem.name
                                    else if (itemSummary.contains(wItem.name, ignoreCase = true)) itemSummary
                                    else "$itemSummary + ${wItem.name}"
                                },
                                label = { Text(wItem.name) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = itemSummary,
                    onValueChange = { itemSummary = it },
                    label = { Text(strings.outfitItemsSummary) },
                    minLines = 2,
                    maxLines = 4
                )
                OutlinedTextField(
                    value = dateIso,
                    onValueChange = { dateIso = it },
                    label = { Text(strings.dateLabel) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.fashionNotes) },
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
                    if (title.isBlank() || itemSummary.isBlank()) {
                        error = strings.validationRequired
                    } else {
                        onSave(
                            OutfitPlanEntity(
                                id = initial?.id ?: 0,
                                title = title.trim(),
                                occasion = occasion,
                                itemSummary = itemSummary.trim(),
                                fashionNotes = notes.trim(),
                                plannedDateIso = dateIso.trim(),
                                isFavorite = initial?.isFavorite ?: false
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WardrobeItemDialog(
    initial: WardrobeItemEntity?,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (WardrobeItemEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "TOP") }
    var colorName by remember { mutableStateOf(initial?.colorName ?: "") }
    var season by remember { mutableStateOf(initial?.season ?: "ALL") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.addWardrobeItem else strings.editWardrobeItem) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.itemName) },
                    singleLine = true
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    WARDROBE_CATS.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(localizeWardrobeCategory(cat, strings)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = colorName,
                    onValueChange = { colorName = it },
                    label = { Text(strings.itemColor) },
                    singleLine = true
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SEASONS.forEach { s ->
                        FilterChip(
                            selected = season == s,
                            onClick = { season = s },
                            label = { Text(localizeSeason(s, strings)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.noteOptional) },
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
                    if (name.isBlank()) {
                        error = strings.validationRequired
                    } else {
                        onSave(
                            WardrobeItemEntity(
                                id = initial?.id ?: 0,
                                name = name.trim(),
                                category = category,
                                colorName = colorName.trim(),
                                season = season,
                                notes = notes.trim()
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
