package com.example.simplecalorie.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.simplecalorie.data.FoodRepository
import com.example.simplecalorie.data.local.UserProfileEntity
import com.example.simplecalorie.data.local.WeightEntryEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(private val repo: FoodRepository) : ViewModel() {
    val profile: StateFlow<UserProfileEntity?> =
        repo.getProfileFlow().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val weights: StateFlow<List<WeightEntryEntity>> =
        repo.getWeightHistory().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch { repo.ensureDefaultProfile() }
    }

    fun addWeight(w: Double) {
        viewModelScope.launch { repo.addWeight(w) }
    }

    fun updateHeight(h: Double) {
        viewModelScope.launch { repo.updateHeight(h) }
    }

    fun updateGoals(k: Int, p: Int, c: Int, f: Int) {
        viewModelScope.launch { repo.updateGoals(k, p, c, f) }
    }

    fun deleteWeight(e: WeightEntryEntity) {
        viewModelScope.launch { repo.deleteWeight(e) }
    }

    class Factory(private val r: FoodRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(c: Class<T>): T = ProfileViewModel(r) as T
    }
}
