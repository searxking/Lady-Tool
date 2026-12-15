package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.crypto.DiaryCryptoManager
import com.example.core.crypto.InMemoryTestKeyProvider
import com.example.core.i18n.StringsEn
import com.example.core.i18n.StringsUr
import com.example.data.db.BudgetTransactionEntity
import com.example.data.db.CycleLogEntity
import com.example.data.db.DiaryEntryEntity
import com.example.data.db.HabitEntity
import com.example.data.db.HabitLogEntity
import com.example.data.db.OutfitPlanEntity
import com.example.data.db.PinkoraDatabase
import com.example.data.db.RecipeEntity
import com.example.data.db.ShoppingItemEntity
import com.example.data.db.ShoppingListEntity
import com.example.data.db.SkincareStepEntity
import com.example.data.db.WardrobeItemEntity
import com.example.data.db.WellnessDailyLogEntity
import com.example.ui.screens.calculateHabitStats
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@Ignore("Offline build container cannot download Robolectric android-all-36 jar; pure JVM tests execute in ExampleUnitTest")
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name and zero permissions verified`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Pinkora", context.getString(R.string.app_name))
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            android.content.pm.PackageManager.GET_PERMISSIONS
        )
        assertTrue(
            "Expected zero requested permissions, found: ${pkgInfo.requestedPermissions?.toList()}",
            pkgInfo.requestedPermissions.isNullOrEmpty()
        )
    }

    @Test
    fun `diary encryption roundtrip and pin verification`() {
        val crypto = DiaryCryptoManager(InMemoryTestKeyProvider())
        val secretTitle = "Private Reflection"
        val secretBody = "Today I felt peaceful and grateful for small wins."

        val encTitle = crypto.encrypt(secretTitle)
        val encBody = crypto.encrypt(secretBody)

        assertNotEquals(secretTitle, encTitle)
        assertNotEquals(secretBody, encBody)
        assertEquals(secretTitle, crypto.decrypt(encTitle))
        assertEquals(secretBody, crypto.decrypt(encBody))

        val salt = crypto.generateSalt()
        val hash = crypto.hashPin("2580", salt)
        assertTrue(crypto.verifyPin("2580", salt, hash))
        assertFalse(crypto.verifyPin("1234", salt, hash))
    }

    @Test
    fun `bilingual english and urdu strings complete`() {
        assertEquals("PINKORA", StringsEn.appName)
        assertEquals("پنکورا", StringsUr.appName)
        assertTrue(StringsUr.featDiary.isNotBlank())
        assertTrue(StringsUr.privacyGuaranteeBody.isNotBlank())
        assertEquals(7, StringsEn.dayNamesShort.size)
        assertEquals(7, StringsUr.dayNamesShort.size)
    }

    @Test
    fun `habit streak calculation accuracy`() {
        val today = LocalDate.of(2026, 12, 15)
        val dates = setOf(
            today,
            today.minusDays(1),
            today.minusDays(2),
            today.minusDays(5),
            today.minusDays(6)
        )
        val stats = calculateHabitStats(dates, today)
        assertEquals(3, stats.currentStreak)
        assertEquals(3, stats.bestStreak)
        assertEquals(71, stats.weeklyPercent)
    }

    @Test
    fun `all eight room modules persist locally`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, PinkoraDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        // 1. Budget
        db.budgetDao().upsert(
            BudgetTransactionEntity(
                title = "Groceries",
                amount = 45.0,
                isIncome = false,
                category = "GROCERIES",
                dateIso = "2026-12-15"
            )
        )
        assertEquals(1, db.budgetDao().observeAll().first().size)

        // 2. Shopping
        val listId = db.shoppingDao().upsertList(ShoppingListEntity(name = "Weekly Market"))
        db.shoppingDao().upsertItem(
            ShoppingItemEntity(listId = listId, name = "Rose Water", quantity = 2, unitPrice = 5.0)
        )
        assertEquals(1, db.shoppingDao().observeLists().first().size)
        assertEquals(1, db.shoppingDao().observeAllItems().first().size)

        // 3. Skincare
        db.skincareDao().upsertStep(
            SkincareStepEntity(routineType = "MORNING", title = "SPF 50", productName = "Daily Mist")
        )
        assertEquals(1, db.skincareDao().observeAllSteps().first().size)

        // 4. Habits
        val habitId = db.habitDao().upsertHabit(HabitEntity(name = "Morning Walk"))
        db.habitDao().upsertLog(HabitLogEntity(habitId = habitId, dateIso = "2026-12-15"))
        assertEquals(1, db.habitDao().observeHabits().first().size)

        // 5. Recipes
        db.recipeDao().upsertRecipe(
            RecipeEntity(
                title = "Cardamom Chai",
                category = "DRINKS",
                ingredientsText = "Milk, Tea, Cardamom",
                instructionsText = "Simmer gently"
            )
        )
        assertEquals(1, db.recipeDao().observeRecipes().first().size)

        // 6. Diary
        val crypto = DiaryCryptoManager(InMemoryTestKeyProvider())
        db.diaryDao().upsertEntry(
            DiaryEntryEntity(
                encryptedTitle = crypto.encrypt("Note"),
                encryptedBody = crypto.encrypt("Secret text"),
                dateIso = "2026-12-15"
            )
        )
        assertEquals(1, db.diaryDao().observeEntries().first().size)

        // 7. Fashion
        db.fashionDao().upsertWardrobeItem(WardrobeItemEntity(name = "Blush Kurta", category = "TOP"))
        db.fashionDao().upsertOutfit(
            OutfitPlanEntity(title = "Tea Party", occasion = "PARTY", itemSummary = "Blush Kurta")
        )
        assertEquals(1, db.fashionDao().observeOutfits().first().size)

        // 8. Wellness
        db.wellnessDao().upsertDailyLog(WellnessDailyLogEntity(dateIso = "2026-12-15", waterGlasses = 6))
        db.wellnessDao().upsertCycleLog(CycleLogEntity(startDateIso = "2026-12-01"))
        assertEquals(1, db.wellnessDao().observeDailyLogs().first().size)
        assertEquals(1, db.wellnessDao().observeCycleLogs().first().size)

        db.close()
    }
}
