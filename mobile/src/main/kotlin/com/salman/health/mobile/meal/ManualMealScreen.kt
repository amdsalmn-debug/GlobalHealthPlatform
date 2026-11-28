package com.salman.health.mobile.meal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.salman.health.shared.db.entity.FoodItemEntity

@Composable
fun ManualMealScreen(viewModel: ManualMealViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedItem by remember { mutableStateOf<FoodItemEntity?>(null) }
    var grams by remember { mutableStateOf("100") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Besin Ara (isim veya barkod)", style = MaterialTheme.typography.titleMedium)
        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            OutlinedTextField(
                value = uiState.query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                label = { Text("ör. muz, 8690504...") },
            )
            Button(onClick = viewModel::search, modifier = Modifier.padding(start = 8.dp)) {
                Text("Ara")
            }
        }

        if (uiState.saved) {
            Text(
                "Öğüne eklendi.",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        if (selectedItem == null) {
            LazyColumn(modifier = Modifier.weight(1f).padding(top = 12.dp)) {
                items(uiState.results) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        onClick = { selectedItem = item },
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(item.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${item.caloriesPer100g.toInt()} kcal / 100g · Kaynak: ${item.source}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        } else {
            val item = selectedItem!!
            Column(modifier = Modifier.weight(1f).padding(top = 16.dp)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = grams,
                    onValueChange = { grams = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Porsiyon (gram)") },
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                )
                val gramsValue = grams.toDoubleOrNull() ?: 0.0
                Text(
                    "Tahmini: ${(item.caloriesPer100g * gramsValue / 100).toInt()} kcal",
                    modifier = Modifier.padding(top = 8.dp),
                )
                Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                    Button(
                        onClick = {
                            viewModel.addToMeal(item, gramsValue, mealSlot = "SNACK")
                            selectedItem = null
                        },
                        modifier = Modifier.weight(1f),
                    ) { Text("Öğüne Ekle") }
                    Button(onClick = { selectedItem = null }, modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                        Text("Vazgeç")
                    }
                }
            }
        }
    }
}
