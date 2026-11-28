package com.example.simplecalorie.ui.addfood

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.simplecalorie.data.local.FoodItemEntity
import com.example.simplecalorie.ui.components.*
import com.example.simplecalorie.ui.navigation.MealTypes
import com.example.simplecalorie.ui.theme.SimpleCalorieColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFoodScreen(vm: AddFoodViewModel, onBack: () -> Unit) {
    val meal by vm.selectedMeal.collectAsStateWithLifecycle()
    val tab by vm.selectedTab.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()
    val frequent by vm.frequent.collectAsStateWithLifecycle()
    val pinned by vm.pinned.collectAsStateWithLifecycle()
    val combined by vm.combined.collectAsStateWithLifecycle()
    val searching by vm.isSearching.collectAsStateWithLifecycle()
    val offline by vm.isOffline.collectAsStateWithLifecycle()
    val status by vm.status.collectAsStateWithLifecycle()
    val toLog by vm.toLog.collectAsStateWithLifecycle()
    var showBarcode by remember { mutableStateOf(false) }
    var showCustom by remember { mutableStateOf(false) }
    val snack = remember { SnackbarHostState() }
    LaunchedEffect(status) { status?.let { snack.showSnackbar(it); vm.clearStatus() } }

    Scaffold(
        snackbarHost = { SnackbarHost(snack) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Essen hinzufügen",
                            fontWeight = FontWeight.Bold
                        ); Text(
                        "${vm.dateKey} • $meal ${MealTypes.emojiFor(meal)}",
                        fontSize = 12.sp,
                        color = SimpleCalorieColors.TextGray
                    )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            "Zurück"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showBarcode = true }) { Icon(Icons.Default.QrCodeScanner, "Barcode") }
                    IconButton(onClick = { showCustom = true }) { Icon(Icons.Default.Add, "Eigenes") }
                }
            )
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).background(SimpleCalorieColors.Background)) {
            // Mahlzeit
            Row(Modifier.fillMaxWidth().padding(16.dp, 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MealTypes.all.forEach { m ->
                    FilterChip(
                        selected = meal == m,
                        onClick = { vm.selectMeal(m) },
                        label = { Text("${MealTypes.emojiFor(m)} ${m.take(6)}", fontSize = 12.sp) })
                }
            }
            OutlinedTextField(
                query,
                vm::onQuery,
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("Suchen oder EAN...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (query.isNotEmpty()) IconButton(onClick = { vm.onQuery("") }) {
                        Icon(
                            Icons.Default.Clear,
                            "X"
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AddFoodTab.entries.forEach { t ->
                    FilterChip(
                        selected = tab == t,
                        onClick = { vm.selectTab(t) },
                        label = {
                            Text(
                                t.title,
                                fontSize = 12.sp,
                                fontWeight = if (tab == t) FontWeight.Bold else FontWeight.Normal
                            )
                        })
                }
            }
            AnimatedVisibility(searching) { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            AnimatedVisibility(offline) {
                Row(
                    Modifier.fillMaxWidth().background(Color(0xFFFFF3E0)).padding(12.dp, 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.WifiOff, null, tint = Color(0xFFE65100), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp)); Text(
                    "Offline – nur lokale Treffer",
                    fontSize = 12.sp,
                    color = Color(0xFFE65100)
                )
                }
            }
            val items: List<CombinedSearchItem> = when (tab) {
                AddFoodTab.FREQUENT -> frequent.map { CombinedSearchItem(it, true) }
                AddFoodTab.PINNED -> pinned.map { CombinedSearchItem(it, true) }
                AddFoodTab.SEARCH -> combined
            }
            if (items.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text(
                        if (tab == AddFoodTab.SEARCH && query.length < 2) "Tippe zum Suchen (lokal 0ms + Open Food Facts)..." else "Keine Einträge",
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(items, key = { it.food.id }) { it2: CombinedSearchItem ->
                        FoodRow(
                            it2.food,
                            it2.isStoredLocally,
                            onAdd = { vm.openLog(it2.food) },
                            onPin = { vm.togglePin(it2.food) },
                            onClick = { vm.openLog(it2.food) })
                        HorizontalDivider(color = Color.LightGray.copy(0.4f))
                    }
                }
            }
        }
    }
    toLog?.let { f: FoodItemEntity ->
        LogMealDialog(
            f,
            meal,
            onDismiss = vm::dismissLog,
            onConfirm = { g -> vm.log(f, g) },
            onTogglePin = { vm.togglePin(f) })
    }
    if (showBarcode) BarcodeLookupDialog(
        onDismiss = { showBarcode = false },
        onLookup = { showBarcode = false; vm.barcode(it) })
    if (showCustom) CreateCustomFoodDialog(
        onDismiss = { showCustom = false },
        onSave = { n, b, k, pr, cb, fa, s -> showCustom = false; vm.createCustom(n, b, k, pr, cb, fa, s) })
}
