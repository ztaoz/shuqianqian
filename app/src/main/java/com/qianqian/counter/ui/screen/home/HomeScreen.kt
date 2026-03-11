package com.qianqian.counter.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qianqian.counter.ui.screen.settings.SettingsViewModel

@Composable
fun HomeScreen(
    settingsViewModel: SettingsViewModel,
    onStartClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onHelpClick: () -> Unit,
) {
    val settings by settingsViewModel.settings.collectAsState()

    Surface(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFF5EA), Color(0xFFFFE1C5)),
                    ),
                )
                .padding(20.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize(),
            ) {
                Text(
                    text = "数签签",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "拍照识别签签数量，确认后自动结算。",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("当前默认设置", style = MaterialTheme.typography.titleMedium)
                        Text("单签价格：¥${formatPrice(settings.unitPrice)}")
                        Text(
                            if (settings.storeName.isBlank()) "门店名称：未设置" else "门店名称：${settings.storeName}",
                        )
                    }
                }
                Button(onClick = onStartClick, modifier = Modifier.fillMaxWidth()) {
                    Text("开始计数")
                }
                OutlinedButton(onClick = onHistoryClick, modifier = Modifier.fillMaxWidth()) {
                    Text("历史记录")
                }
                OutlinedButton(onClick = onSettingsClick, modifier = Modifier.fillMaxWidth()) {
                    Text("价格设置")
                }
                OutlinedButton(onClick = onHelpClick, modifier = Modifier.fillMaxWidth()) {
                    Text("使用说明")
                }
            }
        }
    }
}

private fun formatPrice(price: Double): String =
    if (price % 1.0 == 0.0) price.toInt().toString() else String.format("%.2f", price)
