package com.qianqian.counter.ui.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val settings by viewModel.settings.collectAsState()
    var unitPriceInput by remember { mutableStateOf("") }
    var storeNameInput by remember { mutableStateOf("") }

    LaunchedEffect(settings) {
        unitPriceInput = if (settings.unitPrice % 1.0 == 0.0) settings.unitPrice.toInt().toString() else settings.unitPrice.toString()
        storeNameInput = settings.storeName
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("价格设置")
            OutlinedTextField(
                value = unitPriceInput,
                onValueChange = { unitPriceInput = it },
                label = { Text("默认单签价格") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = storeNameInput,
                onValueChange = { storeNameInput = it },
                label = { Text("门店名称（可选）") },
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = { viewModel.save(unitPriceInput.toDoubleOrNull() ?: 0.0, storeNameInput) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("保存设置")
            }
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("返回")
            }
        }
    }
}
