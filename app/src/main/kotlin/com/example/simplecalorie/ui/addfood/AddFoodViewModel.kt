package com.example.simplecalorie.ui.addfood

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.simplecalorie.data.FoodRepository
import com.example.simplecalorie.data.local.FoodItemEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

enum class AddFoodTab(val title: String) { FREQUENT("Häufig"), PINNED("Gemerkt"), SEARCH("Suche") }
data class CombinedSearchItem(val food: FoodItemEntity, val isStoredLocally: Boolean)

class AddFoodViewModel(private val repo: FoodRepository, initialMeal: String, val dateKey: String) : ViewModel() {
    private val _meal = MutableStateFlow(initialMeal)
    val selectedMeal: StateFlow<String> = _meal.asStateFlow()
    private val _tab = MutableStateFlow(AddFoodTab.SEARCH)
    val selectedTab: StateFlow<AddFoodTab> = _tab.asStateFlow()
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()
    private val _remote = MutableStateFlow<List<FoodItemEntity>>(emptyList())
    private val _searching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _searching.asStateFlow()
    private val _offline = MutableStateFlow(false)
    val isOffline: StateFlow<Boolean> = _offline.asStateFlow()
    private val _status = MutableStateFlow<String?>(null)
    val status: StateFlow<String?> = _status.asStateFlow()
    private val _toLog = MutableStateFlow<FoodItemEntity?>(null)
    val toLog: StateFlow<FoodItemEntity?> = _toLog.asStateFlow()

    val frequent: StateFlow<List<FoodItemEntity>> =
        repo.getQuickAccessFoods().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val pinned: StateFlow<List<FoodItemEntity>> =
        repo.getPinnedFoods().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val localFlow: Flow<List<FoodItemEntity>> = _query.flatMapLatest { q ->
        if (q.isBlank()) repo.getQuickAccessFoods() else repo.searchLocalFoods(q.trim())
    }
    val combined: StateFlow<List<CombinedSearchItem>> =
        combine(localFlow, _remote, repo.getAllLocalFoods()) { local, remote, all ->
            val byId = all.associateBy { it.id }
            val ids = local.map { it.id }.toSet()
            local.map { CombinedSearchItem(it, true) } + remote.filter { it.id !in ids }.map {
                val ex = byId[it.id]
                if (ex != null) CombinedSearchItem(ex, true) else CombinedSearchItem(it, false)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        observe()
    }

    @OptIn(FlowPreview::class)
    private fun observe() {
        viewModelScope.launch {
            _query.debounce(350).distinctUntilChanged().collectLatest { q ->
                val t = q.trim()
                if (t.length < 2) {
                    _remote.value = emptyList(); _searching.value = false; _offline.value = false; return@collectLatest
                }
                _searching.value = true
                val r = repo.searchRemoteFoods(t)
                _searching.value = false
                r.onSuccess { _remote.value = it; _offline.value = false }
                    .onFailure { _remote.value = emptyList(); _offline.value = true }
            }
        }
    }

    fun onQuery(s: String) {
        _query.value = s; if (s.isNotBlank()) _tab.value = AddFoodTab.SEARCH
    }

    fun selectTab(t: AddFoodTab) {
        _tab.value = t
    }

    fun selectMeal(m: String) {
        _meal.value = m
    }

    fun togglePin(f: FoodItemEntity) {
        viewModelScope.launch {
            repo.toggleOfflinePin(f); _status.value = if (!f.isOfflineSaved) "📌 Offline gespeichert" else "Pin entfernt"
        }
    }

    fun openLog(f: FoodItemEntity) {
        _toLog.value = f
    }

    fun dismissLog() {
        _toLog.value = null
    }

    fun log(f: FoodItemEntity, grams: Double) {
        viewModelScope.launch {
            repo.logMeal(f, _meal.value, grams, dateKey)
            _toLog.value = null; _status.value = "✅ ${grams.toInt()}g zu ${_meal.value} hinzugefügt"
        }
    }

    fun barcode(code: String) {
        if (code.isBlank()) return
        viewModelScope.launch {
            val r = repo.findByBarcode(code)
            if (r.food != null) {
                _status.value = "⚡ Gefunden (${r.durationMs}ms)"; _toLog.value = r.food
            } else _status.value = "❌ Nichts gefunden"
        }
    }

    fun createCustom(n: String, b: String, k: Double, pr: Double, cb: Double, fa: Double, s: Double) {
        viewModelScope.launch {
            repo.saveCustomFood(
                FoodItemEntity(
                    "custom_${UUID.randomUUID()}",
                    n.trim(),
                    b.ifBlank { "Eigenes Rezept" },
                    k,
                    pr,
                    cb,
                    fa,
                    0.0,
                    s,
                    true,
                    false,
                    true,
                    0,
                    System.currentTimeMillis()
                )
            )
            _status.value = "Gespeichert"; _tab.value = AddFoodTab.PINNED
        }
    }

    fun clearStatus() {
        _status.value = null
    }

    class Factory(private val r: FoodRepository, private val m: String, private val d: String) :
        ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(c: Class<T>): T = AddFoodViewModel(r, m, d) as T
    }
}
