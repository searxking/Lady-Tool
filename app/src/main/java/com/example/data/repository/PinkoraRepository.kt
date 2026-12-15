package com.example.data.repository

import com.example.core.crypto.DiaryCryptoManager
import com.example.core.preferences.AppLanguage
import com.example.core.preferences.PinkoraPreferencesRepository
import com.example.core.preferences.UserPreferencesState
import com.example.data.db.BudgetDao
import com.example.data.db.BudgetTransactionEntity
import com.example.data.db.CycleLogEntity
import com.example.data.db.DiaryDao
import com.example.data.db.DiaryEntryEntity
import com.example.data.db.FashionDao
import com.example.data.db.HabitDao
import com.example.data.db.HabitEntity
import com.example.data.db.HabitLogEntity
import com.example.data.db.OutfitPlanEntity
import com.example.data.db.PinkoraDatabase
import com.example.data.db.RecipeDao
import com.example.data.db.RecipeEntity
import com.example.data.db.ShoppingDao
import com.example.data.db.ShoppingItemEntity
import com.example.data.db.ShoppingListEntity
import com.example.data.db.SkincareDao
import com.example.data.db.SkincareStepEntity
import com.example.data.db.WardrobeItemEntity
import com.example.data.db.WellnessDailyLogEntity
import com.example.data.db.WellnessDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalDate

data class DecryptedDiaryEntry(
    val id: Long,
    val title: String,
    val body: String,
    val moodTag: String,
    val dateIso: String,
    val updatedAt: Long
)

class PinkoraRepository(
    private val db: PinkoraDatabase,
    private val preferences: PinkoraPreferencesRepository,
    private val crypto: DiaryCryptoManager
) {
    private val budgetDao: BudgetDao = db.budgetDao()
    private val shoppingDao: ShoppingDao = db.shoppingDao()
    private val skincareDao: SkincareDao = db.skincareDao()
    private val habitDao: HabitDao = db.habitDao()
    private val recipeDao: RecipeDao = db.recipeDao()
    private val diaryDao: DiaryDao = db.diaryDao()
    private val fashionDao: FashionDao = db.fashionDao()
    private val wellnessDao: WellnessDao = db.wellnessDao()

    // Preferences
    val preferencesFlow: Flow<UserPreferencesState> = preferences.preferencesFlow
    suspend fun setLanguage(language: AppLanguage) = preferences.setLanguage(language)
    suspend fun setUserName(name: String) = preferences.setUserName(name)
    suspend fun setMonthlyBudgetLimit(limit: Double, currencySymbol: String) =
        preferences.setMonthlyBudgetLimit(limit, currencySymbol)

    suspend fun setWellnessGoals(waterGlasses: Int, sleepHours: Float) =
        preferences.setWellnessGoals(waterGlasses, sleepHours)

    suspend fun setCycleTracking(enabled: Boolean, cycleLength: Int) =
        preferences.setCycleTracking(enabled, cycleLength)

    suspend fun setDiaryAutoLockMinutes(minutes: Int) =
        preferences.setDiaryAutoLockMinutes(minutes)

    // Budget
    val budgetTransactions: Flow<List<BudgetTransactionEntity>> = budgetDao.observeAll()
    suspend fun saveTransaction(tx: BudgetTransactionEntity) = budgetDao.upsert(tx)
    suspend fun deleteTransaction(tx: BudgetTransactionEntity) = budgetDao.delete(tx)

    // Shopping
    val shoppingLists: Flow<List<ShoppingListEntity>> = shoppingDao.observeLists()
    val shoppingItems: Flow<List<ShoppingItemEntity>> = shoppingDao.observeAllItems()
    suspend fun saveShoppingList(list: ShoppingListEntity): Long = shoppingDao.upsertList(list)
    suspend fun deleteShoppingList(list: ShoppingListEntity) = shoppingDao.deleteList(list)
    suspend fun saveShoppingItem(item: ShoppingItemEntity): Long = shoppingDao.upsertItem(item)
    suspend fun deleteShoppingItem(item: ShoppingItemEntity) = shoppingDao.deleteItem(item)

    // Skincare
    val skincareSteps: Flow<List<SkincareStepEntity>> = skincareDao.observeAllSteps()
    suspend fun saveSkincareStep(step: SkincareStepEntity) = skincareDao.upsertStep(step)
    suspend fun deleteSkincareStep(step: SkincareStepEntity) = skincareDao.deleteStep(step)
    suspend fun toggleSkincareStepToday(step: SkincareStepEntity, todayIso: String) {
        val wasDoneToday = step.isCompletedToday && step.lastCompletedDateIso == todayIso
        val updated = if (wasDoneToday) {
            step.copy(isCompletedToday = false, lastCompletedDateIso = "")
        } else {
            step.copy(isCompletedToday = true, lastCompletedDateIso = todayIso)
        }
        skincareDao.upsertStep(updated)
    }

    // Habits
    val habits: Flow<List<HabitEntity>> = habitDao.observeHabits()
    val habitLogs: Flow<List<HabitLogEntity>> = habitDao.observeLogs()
    suspend fun saveHabit(habit: HabitEntity) = habitDao.upsertHabit(habit)
    suspend fun deleteHabit(habit: HabitEntity) = habitDao.deleteHabit(habit)
    suspend fun toggleHabitForDate(habitId: Long, dateIso: String) {
        val existing = habitDao.findLog(habitId, dateIso)
        if (existing != null) {
            habitDao.deleteLog(existing)
        } else {
            habitDao.upsertLog(HabitLogEntity(habitId = habitId, dateIso = dateIso, completed = true))
        }
    }

    // Recipes
    val recipes: Flow<List<RecipeEntity>> = recipeDao.observeRecipes()
    suspend fun saveRecipe(recipe: RecipeEntity) = recipeDao.upsertRecipe(recipe)
    suspend fun deleteRecipe(recipe: RecipeEntity) = recipeDao.deleteRecipe(recipe)

    // Private Diary (Encrypted at Rest)
    val encryptedDiaryEntries: Flow<List<DiaryEntryEntity>> = diaryDao.observeEntries()

    suspend fun createOrUpdateDiaryPin(pin: String) = withContext(Dispatchers.Default) {
        val salt = crypto.generateSalt()
        val hash = crypto.hashPin(pin, salt)
        preferences.setDiaryPin(hash, salt)
    }

    suspend fun verifyDiaryPin(
        pin: String,
        salt: String?,
        hash: String?
    ): Boolean = withContext(Dispatchers.Default) {
        if (salt.isNullOrBlank() || hash.isNullOrBlank()) return@withContext false
        crypto.verifyPin(pin, salt, hash)
    }

    suspend fun saveDiaryEntry(
        id: Long = 0,
        title: String,
        body: String,
        moodTag: String,
        dateIso: String
    ) = withContext(Dispatchers.Default) {
        val encTitle = crypto.encrypt(title)
        val encBody = crypto.encrypt(body)
        diaryDao.upsertEntry(
            DiaryEntryEntity(
                id = id,
                encryptedTitle = encTitle,
                encryptedBody = encBody,
                moodTag = moodTag,
                dateIso = dateIso,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun decryptDiaryEntries(entries: List<DiaryEntryEntity>): List<DecryptedDiaryEntry> =
        withContext(Dispatchers.Default) {
            entries.mapNotNull { entity ->
                runCatching {
                    DecryptedDiaryEntry(
                        id = entity.id,
                        title = crypto.decrypt(entity.encryptedTitle),
                        body = crypto.decrypt(entity.encryptedBody),
                        moodTag = entity.moodTag,
                        dateIso = entity.dateIso,
                        updatedAt = entity.updatedAt
                    )
                }.getOrNull()
            }
        }

    suspend fun deleteDiaryEntryById(entry: DiaryEntryEntity) = diaryDao.deleteEntry(entry)

    // Fashion
    val wardrobeItems: Flow<List<WardrobeItemEntity>> = fashionDao.observeWardrobe()
    val outfitPlans: Flow<List<OutfitPlanEntity>> = fashionDao.observeOutfits()
    suspend fun saveWardrobeItem(item: WardrobeItemEntity) = fashionDao.upsertWardrobeItem(item)
    suspend fun deleteWardrobeItem(item: WardrobeItemEntity) = fashionDao.deleteWardrobeItem(item)
    suspend fun saveOutfitPlan(outfit: OutfitPlanEntity) = fashionDao.upsertOutfit(outfit)
    suspend fun deleteOutfitPlan(outfit: OutfitPlanEntity) = fashionDao.deleteOutfit(outfit)

    // Wellness
    val wellnessLogs: Flow<List<WellnessDailyLogEntity>> = wellnessDao.observeDailyLogs()
    val cycleLogs: Flow<List<CycleLogEntity>> = wellnessDao.observeCycleLogs()
    suspend fun saveWellnessLog(log: WellnessDailyLogEntity) = wellnessDao.upsertDailyLog(log)
    suspend fun saveCycleLog(log: CycleLogEntity) = wellnessDao.upsertCycleLog(log)
    suspend fun deleteCycleLog(log: CycleLogEntity) = wellnessDao.deleteCycleLog(log)

    // Data management
    suspend fun clearAllLocalData() = withContext(Dispatchers.IO) {
        db.clearAllTables()
        preferences.clearAllPreferencesExceptLanguage()
    }
}
