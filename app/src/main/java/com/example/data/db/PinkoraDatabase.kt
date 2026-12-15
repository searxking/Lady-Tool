package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BudgetTransactionEntity::class,
        ShoppingListEntity::class,
        ShoppingItemEntity::class,
        SkincareStepEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        RecipeEntity::class,
        DiaryEntryEntity::class,
        WardrobeItemEntity::class,
        OutfitPlanEntity::class,
        WellnessDailyLogEntity::class,
        CycleLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PinkoraDatabase : RoomDatabase() {
    abstract fun budgetDao(): BudgetDao
    abstract fun shoppingDao(): ShoppingDao
    abstract fun skincareDao(): SkincareDao
    abstract fun habitDao(): HabitDao
    abstract fun recipeDao(): RecipeDao
    abstract fun diaryDao(): DiaryDao
    abstract fun fashionDao(): FashionDao
    abstract fun wellnessDao(): WellnessDao

    companion object {
        @Volatile
        private var INSTANCE: PinkoraDatabase? = null

        fun getInstance(context: Context): PinkoraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PinkoraDatabase::class.java,
                    "pinkora_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
