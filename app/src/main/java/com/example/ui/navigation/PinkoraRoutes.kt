package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.core.i18n.AppStrings
import com.example.ui.theme.PinkoraAmber
import com.example.ui.theme.PinkoraAmberBg
import com.example.ui.theme.PinkoraLavender
import com.example.ui.theme.PinkoraLavenderSoft
import com.example.ui.theme.PinkoraPrimary
import com.example.ui.theme.PinkoraPrimaryDeep
import com.example.ui.theme.PinkoraRoseTint
import com.example.ui.theme.PinkoraSuccess
import com.example.ui.theme.PinkoraSuccessBg

object PinkoraRoutes {
    const val HOME = "home"
    const val TOOLS = "tools"
    const val SETTINGS = "settings"
    const val BUDGET = "budget"
    const val SHOPPING = "shopping"
    const val SKINCARE = "skincare"
    const val HABITS = "habits"
    const val RECIPES = "recipes"
    const val DIARY = "diary"
    const val FASHION = "fashion"
    const val WELLNESS = "wellness"
}

data class PinkoraFeatureMeta(
    val route: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color,
    val badgeBg: Color,
    val testTag: String
)

fun buildFeatureMetas(strings: AppStrings): List<PinkoraFeatureMeta> = listOf(
    PinkoraFeatureMeta(
        route = PinkoraRoutes.BUDGET,
        title = strings.featBudget,
        subtitle = strings.featBudgetDesc,
        icon = Icons.Rounded.AccountBalanceWallet,
        accentColor = PinkoraPrimaryDeep,
        badgeBg = PinkoraRoseTint,
        testTag = "card_budget"
    ),
    PinkoraFeatureMeta(
        route = PinkoraRoutes.SHOPPING,
        title = strings.featShopping,
        subtitle = strings.featShoppingDesc,
        icon = Icons.Rounded.ShoppingBag,
        accentColor = PinkoraLavender,
        badgeBg = PinkoraLavenderSoft,
        testTag = "card_shopping"
    ),
    PinkoraFeatureMeta(
        route = PinkoraRoutes.SKINCARE,
        title = strings.featSkincare,
        subtitle = strings.featSkincareDesc,
        icon = Icons.Rounded.FaceRetouchingNatural,
        accentColor = PinkoraPrimary,
        badgeBg = PinkoraRoseTint,
        testTag = "card_skincare"
    ),
    PinkoraFeatureMeta(
        route = PinkoraRoutes.HABITS,
        title = strings.featHabits,
        subtitle = strings.featHabitsDesc,
        icon = Icons.Rounded.TrackChanges,
        accentColor = PinkoraSuccess,
        badgeBg = PinkoraSuccessBg,
        testTag = "card_habits"
    ),
    PinkoraFeatureMeta(
        route = PinkoraRoutes.RECIPES,
        title = strings.featRecipes,
        subtitle = strings.featRecipesDesc,
        icon = Icons.Rounded.MenuBook,
        accentColor = PinkoraAmber,
        badgeBg = PinkoraAmberBg,
        testTag = "card_recipes"
    ),
    PinkoraFeatureMeta(
        route = PinkoraRoutes.DIARY,
        title = strings.featDiary,
        subtitle = strings.featDiaryDesc,
        icon = Icons.Rounded.Lock,
        accentColor = PinkoraLavender,
        badgeBg = PinkoraLavenderSoft,
        testTag = "card_diary"
    ),
    PinkoraFeatureMeta(
        route = PinkoraRoutes.FASHION,
        title = strings.featFashion,
        subtitle = strings.featFashionDesc,
        icon = Icons.Rounded.Checkroom,
        accentColor = PinkoraPrimaryDeep,
        badgeBg = PinkoraRoseTint,
        testTag = "card_fashion"
    ),
    PinkoraFeatureMeta(
        route = PinkoraRoutes.WELLNESS,
        title = strings.featWellness,
        subtitle = strings.featWellnessDesc,
        icon = Icons.Rounded.FavoriteBorder,
        accentColor = PinkoraSuccess,
        badgeBg = PinkoraSuccessBg,
        testTag = "card_wellness"
    )
)
