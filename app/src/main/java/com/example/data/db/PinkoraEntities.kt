package com.example.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "budget_transactions")
data class BudgetTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val isIncome: Boolean,
    val category: String,
    val note: String = "",
    val dateIso: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "shopping_lists")
data class ShoppingListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "shopping_items",
    foreignKeys = [
        ForeignKey(
            entity = ShoppingListEntity::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["listId"])]
)
data class ShoppingItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val listId: Long,
    val name: String,
    val quantity: Int = 1,
    val unitPrice: Double = 0.0,
    val isPurchased: Boolean = false,
    val category: String = "GENERAL",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "skincare_steps")
data class SkincareStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineType: String, // MORNING, NIGHT, CUSTOM
    val title: String,
    val productName: String = "",
    val notes: String = "",
    val orderIndex: Int = 0,
    val isCompletedToday: Boolean = false,
    val lastCompletedDateIso: String = ""
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String = "WELLNESS",
    val targetDaysPerWeek: Int = 7,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_logs",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["habitId", "dateIso"], unique = true)]
)
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val dateIso: String,
    val completed: Boolean = true
)

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val prepMinutes: Int = 20,
    val servings: Int = 2,
    val ingredientsText: String,
    val instructionsText: String,
    val isFavorite: Boolean = false,
    val mealPlanDay: String = "NONE", // NONE, MON..SUN
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "diary_entries")
data class DiaryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val encryptedTitle: String,
    val encryptedBody: String,
    val moodTag: String = "CALM",
    val dateIso: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wardrobe_items")
data class WardrobeItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String, // TOP, BOTTOM, DRESS, SHOES, ACCESSORY, SCARF
    val colorName: String = "",
    val season: String = "ALL",
    val notes: String = ""
)

@Entity(tableName = "outfit_plans")
data class OutfitPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val occasion: String, // CASUAL, WORK, PARTY, FESTIVE, TRAVEL
    val itemSummary: String,
    val fashionNotes: String = "",
    val plannedDateIso: String = "",
    val isFavorite: Boolean = false
)

@Entity(tableName = "wellness_daily_logs")
data class WellnessDailyLogEntity(
    @PrimaryKey val dateIso: String,
    val waterGlasses: Int = 0,
    val sleepHours: Float = 0f,
    val sleepQuality: Int = 3,
    val moodNote: String = "",
    val mindfulnessDone: Boolean = false,
    val stretchDone: Boolean = false,
    val herbalTeaDone: Boolean = false,
    val screenFreeDone: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cycle_logs")
data class CycleLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startDateIso: String,
    val endDateIso: String = "",
    val flowIntensity: String = "MEDIUM",
    val symptomsNote: String = ""
)
