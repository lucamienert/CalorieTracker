package com.example.simplecalorie.ui.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.simplecalorie.data.FoodRepository
import com.example.simplecalorie.data.local.MealLogEntity
import com.example.simplecalorie.data.local.MealLogWithFood
import com.example.simplecalorie.data.local.UserProfileEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class DiaryViewModel(private val repo: FoodRepository) : ViewModel() {
    private fun startOfToday(): Long {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(
            Calendar.SECOND,
            0
        ); c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private val _millis = MutableStateFlow(startOfToday())
    private val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.GERMANY)
    private val labelFmt = SimpleDateFormat("EEEE, d. MMM", Locale.GERMANY)

    val selectedDateKey: StateFlow<String> = _millis.map { keyFmt.format(Date(it)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), keyFmt.format(Date(startOfToday())))

    val selectedDateLabel: StateFlow<String> = _millis.map {
        val today = keyFmt.format(Date(startOfToday()))
        val cur = keyFmt.format(Date(it))
        if (cur == today) "Heute" else labelFmt.format(Date(it))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Heute")

    @OptIn(ExperimentalCoroutinesApi::class)
    val meals: StateFlow<List<MealLogWithFood>> = selectedDateKey
        .flatMapLatest { repo.getMealsForDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val profile: StateFlow<UserProfileEntity?> = repo.getProfileFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch { repo.ensureDefaultProfile() }
    }

    fun shiftDay(d: Int) {
        val c = Calendar.getInstance(); c.timeInMillis = _millis.value
        c.add(Calendar.DAY_OF_YEAR, d); _millis.value = c.timeInMillis
    }

    fun goToday() {
        _millis.value = startOfToday()
    }

    fun deleteMeal(l: MealLogEntity) {
        viewModelScope.launch { repo.deleteMealLog(l) }
    }

    class Factory(private val r: FoodRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(c: Class<T>): T = DiaryViewModel(r) as T
    }
}
