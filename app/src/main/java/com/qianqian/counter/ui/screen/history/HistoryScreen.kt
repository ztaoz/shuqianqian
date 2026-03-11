package com.qianqian.counter.ui.screen.history

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("历史账单", style = MaterialTheme.typography.headlineMedium)
                OutlinedButton(onClick = onBack) { Text("返回") }
            }

            if (uiState.items.isEmpty()) {
                Text("还没有保存账单，先去完成一次结算。")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(uiState.items, key = { it.id }) { item ->
                        Card {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Image(
                                    painter = rememberAsyncImagePainter(item.imagePath),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                        .clip(RoundedCornerShape(16.dp)),
                                )
                                Text(formatTime(item.capturedAt), style = MaterialTheme.typography.bodyMedium)
                                if (item.storeName.isNotBlank()) {
                                    Text("门店：${item.storeName}")
                                }
                                Text("签签数量：${item.adjustedCount} 根")
                                Text("单签价格：¥${formatAmount(item.unitPrice)}")
                                Text("附加费用：¥${formatAmount(item.extraFee)}")
                                Text("优惠金额：¥${formatAmount(item.discount)}")
                                Text("总金额：¥${formatAmount(item.totalAmount)}", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    if (item.manualModified) "人工已修正识别结果" else "未人工修改",
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                OutlinedButton(
                                    onClick = { viewModel.delete(item.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("删除记录")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTime(timestamp: Long): String {
    val format = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    return format.format(Date(timestamp))
}

private fun formatAmount(value: Double): String = String.format("%.2f", value)
