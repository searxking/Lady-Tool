package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MenuBook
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppStrings
import com.example.core.i18n.LocalStrings
import com.example.data.db.RecipeEntity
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
import com.example.ui.theme.PinkoraWhite

private val RECIPE_CATEGORIES = listOf("BREAKFAST", "LUNCH", "DINNER", "DESSERT", "DRINKS", "SNACKS")
private val MEAL_DAYS = listOf("NONE", "MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")

private fun localizeRecipeCategory(code: String, strings: AppStrings): String = when (code) {
    "BREAKFAST" -> strings.catBreakfast
    "LUNCH" -> strings.catLunch
    "DINNER" -> strings.catDinner
    "DESSERT" -> strings.catDessert
    "DRINKS" -> strings.catDrinks
    else -> strings.catSnacks
}

private fun localizeMealDay(code: String, strings: AppStrings): String = when (code) {
    "MON" -> strings.dayNamesShort[0]
    "TUE" -> strings.dayNamesShort[1]
    "WED" -> strings.dayNamesShort[2]
    "THU" -> strings.dayNamesShort[3]
    "FRI" -> strings.dayNamesShort[4]
    "SAT" -> strings.dayNamesShort[5]
    "SUN" -> strings.dayNamesShort[6]
    else -> strings.dayNone
}

@Composable
fun RecipeBookScreen(
    recipes: List<RecipeEntity>,
    onSaveRecipe: (RecipeEntity) -> Unit,
    onDeleteRecipe: (RecipeEntity) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") }
    var favOnly by remember { mutableStateOf(false) }
    var expandedId by remember { mutableStateOf<Long?>(null) }
    var editingRecipe by remember { mutableStateOf<RecipeEntity?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    val filtered = remember(recipes, searchQuery, selectedCategory, favOnly) {
        recipes.filter { r ->
            val matchQuery = searchQuery.isBlank() ||
                r.title.contains(searchQuery, ignoreCase = true) ||
                r.ingredientsText.contains(searchQuery, ignoreCase = true)
            val matchCat = selectedCategory == "ALL" || r.category == selectedCategory
            val matchFav = !favOnly || r.isFavorite
            matchQuery && matchCat && matchFav
        }
    }

    Scaffold(
        containerColor = PinkoraLightPink,
        topBar = {
            PinkoraTopBar(
                title = strings.featRecipes,
                subtitle = strings.featRecipesDesc,
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingRecipe = null
                    showDialog = true
                },
                containerColor = PinkoraAmber,
                contentColor = PinkoraWhite,
                modifier = Modifier.testTag("recipe_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = strings.addRecipe)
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
                    text = { Text(strings.recipesTab) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(strings.mealPlanTab) }
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text(strings.search) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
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
                                    selected = selectedCategory == "ALL",
                                    onClick = { selectedCategory = "ALL" },
                                    label = { Text(strings.all) }
                                )
                            }
                            items(RECIPE_CATEGORIES) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(localizeRecipeCategory(cat, strings)) }
                                )
                            }
                        }
                    }

                    if (filtered.isEmpty()) {
                        item {
                            PinkoraEmptyState(
                                icon = Icons.Rounded.MenuBook,
                                title = strings.featRecipes,
                                subtitle = strings.noRecipesYet,
                                actionLabel = strings.addRecipe,
                                onAction = {
                                    editingRecipe = null
                                    showDialog = true
                                }
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { recipe ->
                            val isExpanded = expandedId == recipe.id
                            PinkoraCard(onClick = {
                                expandedId = if (isExpanded) null else recipe.id
                            }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = recipe.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PinkoraDarkText
                                        )
                                        Text(
                                            text = "${localizeRecipeCategory(recipe.category, strings)} • ${recipe.prepMinutes} min • ${recipe.servings} srv",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = PinkoraMutedText
                                        )
                                    }
                                    IconButton(onClick = {
                                        onSaveRecipe(recipe.copy(isFavorite = !recipe.isFavorite))
                                    }) {
                                        Icon(
                                            imageVector = if (recipe.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = strings.favorites,
                                            tint = PinkoraPrimary
                                        )
                                    }
                                    IconButton(onClick = {
                                        editingRecipe = recipe
                                        showDialog = true
                                    }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = PinkoraMutedText)
                                    }
                                    IconButton(onClick = { onDeleteRecipe(recipe) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = PinkoraDanger)
                                    }
                                }
                                AnimatedVisibility(visible = isExpanded) {
                                    Column(modifier = Modifier.padding(top = 12.dp)) {
                                        Text(
                                            text = strings.ingredientsLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PinkoraPrimary
                                        )
                                        Text(
                                            text = recipe.ingredientsText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = PinkoraDarkText
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = strings.instructionsLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PinkoraPrimary
                                        )
                                        Text(
                                            text = recipe.instructionsText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = PinkoraDarkText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Weekly Meal Plan Tab
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val days = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
                    items(days) { dayCode ->
                        val dayRecipes = recipes.filter { it.mealPlanDay == dayCode }
                        PinkoraCard {
                            Text(
                                text = localizeMealDay(dayCode, strings),
                                style = MaterialTheme.typography.titleMedium,
                                color = PinkoraPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            if (dayRecipes.isEmpty()) {
                                Text(
                                    text = strings.dayNone,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PinkoraMutedText
                                )
                            } else {
                                dayRecipes.forEach { r ->
                                    Surface(
                                        color = PinkoraRoseTint,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(r.title, style = MaterialTheme.typography.bodyMedium, color = PinkoraDarkText)
                                            Text(
                                                localizeRecipeCategory(r.category, strings),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PinkoraMutedText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        RecipeDialog(
            initial = editingRecipe,
            strings = strings,
            onDismiss = { showDialog = false },
            onSave = {
                onSaveRecipe(it)
                showDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecipeDialog(
    initial: RecipeEntity?,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (RecipeEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "DINNER") }
    var prepText by remember { mutableStateOf((initial?.prepMinutes ?: 20).toString()) }
    var servingsText by remember { mutableStateOf((initial?.servings ?: 2).toString()) }
    var ingredients by remember { mutableStateOf(initial?.ingredientsText ?: "") }
    var instructions by remember { mutableStateOf(initial?.instructionsText ?: "") }
    var mealDay by remember { mutableStateOf(initial?.mealPlanDay ?: "NONE") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) strings.addRecipe else strings.editRecipe) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.recipeTitle) },
                    singleLine = true
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RECIPE_CATEGORIES.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(localizeRecipeCategory(cat, strings)) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = prepText,
                        onValueChange = { prepText = it },
                        label = { Text(strings.prepMinutes) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = servingsText,
                        onValueChange = { servingsText = it },
                        label = { Text(strings.servings) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = ingredients,
                    onValueChange = { ingredients = it },
                    label = { Text(strings.ingredientsLabel) },
                    minLines = 3,
                    maxLines = 5
                )
                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text(strings.instructionsLabel) },
                    minLines = 3,
                    maxLines = 5
                )
                Text(strings.mealPlanDayLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MEAL_DAYS.forEach { d ->
                        FilterChip(
                            selected = mealDay == d,
                            onClick = { mealDay = d },
                            label = { Text(localizeMealDay(d, strings)) }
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
                    when {
                        title.isBlank() || ingredients.isBlank() || instructions.isBlank() ->
                            error = strings.validationRequired
                        else -> onSave(
                            RecipeEntity(
                                id = initial?.id ?: 0,
                                title = title.trim(),
                                category = category,
                                prepMinutes = (prepText.toIntOrNull() ?: 20).coerceAtLeast(1),
                                servings = (servingsText.toIntOrNull() ?: 2).coerceAtLeast(1),
                                ingredientsText = ingredients.trim(),
                                instructionsText = instructions.trim(),
                                isFavorite = initial?.isFavorite ?: false,
                                mealPlanDay = mealDay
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
