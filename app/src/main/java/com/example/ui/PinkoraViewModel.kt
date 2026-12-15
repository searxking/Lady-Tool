package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.crypto.DiaryCryptoManager
import com.example.core.preferences.AppLanguage
import com.example.core.preferences.PinkoraPreferencesRepository
import com.example.core.preferences.UserPreferencesState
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
import com.example.data.repository.DecryptedDiaryEntry
import com.example.data.repository.PinkoraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class DashboardSummary(
    val todayWaterGlasses: Int = 0,
    val waterGoal: Int = 8,
    val habitsDoneToday: Int = 0,
    val totalHabits: Int = 0,
    val skincareDoneToday: Int = 0,
    val totalSkincareSteps: Int = 0,
    val monthlySavings: Double = 0.0,
    val currencySymbol: String = "$"
)

class PinkoraViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PinkoraRepository = PinkoraRepository(
        db = PinkoraDatabase.getInstance(application),
        preferences = PinkoraPreferencesRepository(application),
        crypto = DiaryCryptoManager()
    )

    val preferences: StateFlow<UserPreferencesState> = repository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferencesState())

    val budgetTransactions: StateFlow<List<BudgetTransactionEntity>> = repository.budgetTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shoppingLists: StateFlow<List<ShoppingListEntity>> = repository.shoppingLists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shoppingItems: StateFlow<List<ShoppingItemEntity>> = repository.shoppingItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val skincareSteps: StateFlow<List<SkincareStepEntity>> = repository.skincareSteps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habits: StateFlow<List<HabitEntity>> = repository.habits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habitLogs: StateFlow<List<HabitLogEntity>> = repository.habitLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recipes: StateFlow<List<RecipeEntity>> = repository.recipes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wardrobeItems: StateFlow<List<WardrobeItemEntity>> = repository.wardrobeItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val outfitPlans: StateFlow<List<OutfitPlanEntity>> = repository.outfitPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wellnessLogs: StateFlow<List<WellnessDailyLogEntity>> = repository.wellnessLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cycleLogs: StateFlow<List<CycleLogEntity>> = repository.cycleLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val encryptedDiaryEntries: StateFlow<List<DiaryEntryEntity>> =
        repository.encryptedDiaryEntries
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isDiaryUnlocked = MutableStateFlow(false)
    val isDiaryUnlocked: StateFlow<Boolean> = _isDiaryUnlocked.asStateFlow()

    private val _decryptedDiaryEntries = MutableStateFlow<List<DecryptedDiaryEntry>>(emptyList())
    val decryptedDiaryEntries: StateFlow<List<DecryptedDiaryEntry>> =
        _decryptedDiaryEntries.asStateFlow()

    private var backgroundedAtMillis: Long? = null

    init {
        viewModelScope.launch {
            combine(encryptedDiaryEntries, _isDiaryUnlocked) { entries, unlocked ->
                entries to unlocked
            }.collect { (entries, unlocked) ->
                _decryptedDiaryEntries.value = if (unlocked) {
                    repository.decryptDiaryEntries(entries)
                } else {
                    emptyList()
                }
            }
        }
    }

    val dashboardSummary: StateFlow<DashboardSummary> = combine(
        preferences,
        wellnessLogs,
        habits,
        habitLogs,
        skincareSteps
    ) { prefs, wLogs, habitList, hLogs, skinSteps ->
        val today = LocalDate.now().toString()
        val todayWellness = wLogs.firstOrNull { it.dateIso == today }
        val doneHabits = hLogs.count { it.dateIso == today && it.completed }
        val doneSkin = skinSteps.count { it.isCompletedToday && it.lastCompletedDateIso == today }
        DashboardSummary(
            todayWaterGlasses = todayWellness?.waterGlasses ?: 0,
            waterGoal = prefs.dailyWaterGoal,
            habitsDoneToday = doneHabits,
            totalHabits = habitList.size,
            skincareDoneToday = doneSkin,
            totalSkincareSteps = skinSteps.size,
            monthlySavings = 0.0,
            currencySymbol = prefs.currencySymbol
        )
    }.combine(budgetTransactions) { summary, txs ->
        val currentMonthPrefix = YearMonth.now().toString()
        val monthTxs = txs.filter { it.dateIso.startsWith(currentMonthPrefix) }
        val inc = monthTxs.filter { it.isIncome }.sumOf { it.amount }
        val exp = monthTxs.filter { !it.isIncome }.sumOf { it.amount }
        summary.copy(monthlySavings = inc - exp)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardSummary())

    // Lifecycle auto-lock for Private Diary
    fun onAppBackgrounded() {
        if (_isDiaryUnlocked.value) {
            backgroundedAtMillis = System.currentTimeMillis()
        }
    }

    fun onAppForegrounded() {
        val bgAt = backgroundedAtMillis ?: return
        backgroundedAtMillis = null
        val timeoutMinutes = preferences.value.diaryAutoLockMinutes
        val elapsedMillis = System.currentTimeMillis() - bgAt
        if (timeoutMinutes == 0 || elapsedMillis >= timeoutMinutes * 60_000L) {
            lockDiary()
        }
    }

    fun lockDiary() {
        _isDiaryUnlocked.value = false
        _decryptedDiaryEntries.value = emptyList()
    }

    suspend fun setupDiaryPin(pin: String) {
        repository.createOrUpdateDiaryPin(pin)
        _isDiaryUnlocked.value = true
    }

    suspend fun verifyAndUnlockDiary(pin: String): Boolean {
        val prefs = preferences.value
        val valid = repository.verifyDiaryPin(pin, prefs.diaryPinSalt, prefs.diaryPinHash)
        if (valid) {
            _isDiaryUnlocked.value = true
        }
        return valid
    }

    suspend fun changeDiaryPin(currentPin: String, newPin: String): Boolean {
        val prefs = preferences.value
        val valid = repository.verifyDiaryPin(currentPin, prefs.diaryPinSalt, prefs.diaryPinHash)
        if (!valid) return false
        repository.createOrUpdateDiaryPin(newPin)
        return true
    }

    fun saveDiaryEntry(id: Long = 0, title: String, body: String, moodTag: String, dateIso: String) {
        viewModelScope.launch {
            repository.saveDiaryEntry(id, title, body, moodTag, dateIso)
        }
    }

    fun deleteDiaryEntry(entryId: Long) {
        viewModelScope.launch {
            val entity = encryptedDiaryEntries.value.firstOrNull { it.id == entryId } ?: return@launch
            repository.deleteDiaryEntryById(entity)
        }
    }

    // Preferences
    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun toggleLanguage() {
        val next = if (preferences.value.language == AppLanguage.ENGLISH) {
            AppLanguage.URDU
        } else {
            AppLanguage.ENGLISH
        }
        setLanguage(next)
    }

    fun setUserName(name: String) {
        viewModelScope.launch { repository.setUserName(name) }
    }

    fun setMonthlyBudgetLimit(limit: Double, currencySymbol: String) {
        viewModelScope.launch { repository.setMonthlyBudgetLimit(limit, currencySymbol) }
    }

    fun setWellnessGoals(waterGlasses: Int, sleepHours: Float) {
        viewModelScope.launch { repository.setWellnessGoals(waterGlasses, sleepHours) }
    }

    fun setCycleTracking(enabled: Boolean, cycleLength: Int) {
        viewModelScope.launch { repository.setCycleTracking(enabled, cycleLength) }
    }

    fun setDiaryAutoLockMinutes(minutes: Int) {
        viewModelScope.launch { repository.setDiaryAutoLockMinutes(minutes) }
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            lockDiary()
            repository.clearAllLocalData()
        }
    }

    // Budget
    fun saveTransaction(tx: BudgetTransactionEntity) {
        viewModelScope.launch { repository.saveTransaction(tx) }
    }

    fun deleteTransaction(tx: BudgetTransactionEntity) {
        viewModelScope.launch { repository.deleteTransaction(tx) }
    }

    // Shopping
    fun saveShoppingList(list: ShoppingListEntity, onCreated: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.saveShoppingList(list)
            onCreated(id)
        }
    }

    fun deleteShoppingList(list: ShoppingListEntity) {
        viewModelScope.launch { repository.deleteShoppingList(list) }
    }

    fun saveShoppingItem(item: ShoppingItemEntity) {
        viewModelScope.launch { repository.saveShoppingItem(item) }
    }

    fun deleteShoppingItem(item: ShoppingItemEntity) {
        viewModelScope.launch { repository.deleteShoppingItem(item) }
    }

    // Skincare
    fun saveSkincareStep(step: SkincareStepEntity) {
        viewModelScope.launch { repository.saveSkincareStep(step) }
    }

    fun deleteSkincareStep(step: SkincareStepEntity) {
        viewModelScope.launch { repository.deleteSkincareStep(step) }
    }

    fun toggleSkincareStepToday(step: SkincareStepEntity) {
        viewModelScope.launch {
            repository.toggleSkincareStepToday(step, LocalDate.now().toString())
        }
    }

    // Habits
    fun saveHabit(habit: HabitEntity) {
        viewModelScope.launch { repository.saveHabit(habit) }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch { repository.deleteHabit(habit) }
    }

    fun toggleHabitToday(habitId: Long, dateIso: String = LocalDate.now().toString()) {
        viewModelScope.launch { repository.toggleHabitForDate(habitId, dateIso) }
    }

    // Recipes
    fun saveRecipe(recipe: RecipeEntity) {
        viewModelScope.launch { repository.saveRecipe(recipe) }
    }

    fun deleteRecipe(recipe: RecipeEntity) {
        viewModelScope.launch { repository.deleteRecipe(recipe) }
    }

    // Fashion
    fun saveWardrobeItem(item: WardrobeItemEntity) {
        viewModelScope.launch { repository.saveWardrobeItem(item) }
    }

    fun deleteWardrobeItem(item: WardrobeItemEntity) {
        viewModelScope.launch { repository.deleteWardrobeItem(item) }
    }

    fun saveOutfitPlan(outfit: OutfitPlanEntity) {
        viewModelScope.launch { repository.saveOutfitPlan(outfit) }
    }

    fun deleteOutfitPlan(outfit: OutfitPlanEntity) {
        viewModelScope.launch { repository.deleteOutfitPlan(outfit) }
    }

    // Wellness
    fun saveWellnessLog(log: WellnessDailyLogEntity) {
        viewModelScope.launch { repository.saveWellnessLog(log) }
    }

    fun saveCycleLog(log: CycleLogEntity) {
        viewModelScope.launch { repository.saveCycleLog(log) }
    }

    fun deleteCycleLog(log: CycleLogEntity) {
        viewModelScope.launch { repository.deleteCycleLog(log) }
    }
}
