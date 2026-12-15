package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budget_transactions ORDER BY dateIso DESC, createdAt DESC")
    fun observeAll(): Flow<List<BudgetTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: BudgetTransactionEntity): Long

    @Delete
    suspend fun delete(item: BudgetTransactionEntity)
}

@Dao
interface ShoppingDao {
    @Query("SELECT * FROM shopping_lists ORDER BY createdAt DESC")
    fun observeLists(): Flow<List<ShoppingListEntity>>

    @Query("SELECT * FROM shopping_items ORDER BY isPurchased ASC, createdAt DESC")
    fun observeAllItems(): Flow<List<ShoppingItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertList(list: ShoppingListEntity): Long

    @Delete
    suspend fun deleteList(list: ShoppingListEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: ShoppingItemEntity): Long

    @Delete
    suspend fun deleteItem(item: ShoppingItemEntity)
}

@Dao
interface SkincareDao {
    @Query("SELECT * FROM skincare_steps ORDER BY orderIndex ASC, id ASC")
    fun observeAllSteps(): Flow<List<SkincareStepEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStep(step: SkincareStepEntity): Long

    @Delete
    suspend fun deleteStep(step: SkincareStepEntity)
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY createdAt DESC")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habit_logs ORDER BY dateIso DESC")
    fun observeLogs(): Flow<List<HabitLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabit(habit: HabitEntity): Long

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND dateIso = :dateIso LIMIT 1")
    suspend fun findLog(habitId: Long, dateIso: String): HabitLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: HabitLogEntity): Long

    @Delete
    suspend fun deleteLog(log: HabitLogEntity)
}

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipes ORDER BY isFavorite DESC, createdAt DESC")
    fun observeRecipes(): Flow<List<RecipeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecipe(recipe: RecipeEntity): Long

    @Delete
    suspend fun deleteRecipe(recipe: RecipeEntity)
}

@Dao
interface DiaryDao {
    @Query("SELECT * FROM diary_entries ORDER BY dateIso DESC, updatedAt DESC")
    fun observeEntries(): Flow<List<DiaryEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEntry(entry: DiaryEntryEntity): Long

    @Delete
    suspend fun deleteEntry(entry: DiaryEntryEntity)

    @Query("DELETE FROM diary_entries")
    suspend fun deleteAllEntries()
}

@Dao
interface FashionDao {
    @Query("SELECT * FROM wardrobe_items ORDER BY category ASC, name ASC")
    fun observeWardrobe(): Flow<List<WardrobeItemEntity>>

    @Query("SELECT * FROM outfit_plans ORDER BY isFavorite DESC, id DESC")
    fun observeOutfits(): Flow<List<OutfitPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWardrobeItem(item: WardrobeItemEntity): Long

    @Delete
    suspend fun deleteWardrobeItem(item: WardrobeItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOutfit(outfit: OutfitPlanEntity): Long

    @Delete
    suspend fun deleteOutfit(outfit: OutfitPlanEntity)
}

@Dao
interface WellnessDao {
    @Query("SELECT * FROM wellness_daily_logs ORDER BY dateIso DESC")
    fun observeDailyLogs(): Flow<List<WellnessDailyLogEntity>>

    @Query("SELECT * FROM cycle_logs ORDER BY startDateIso DESC")
    fun observeCycleLogs(): Flow<List<CycleLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyLog(log: WellnessDailyLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCycleLog(log: CycleLogEntity): Long

    @Delete
    suspend fun deleteCycleLog(log: CycleLogEntity)
}
