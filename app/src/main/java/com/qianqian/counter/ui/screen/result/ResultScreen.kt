package com.qianqian.counter.ui.screen.result

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import coil.compose.rememberAsyncImagePainter

@Composable
fun ResultScreen(
    viewModel: ResultViewModel,
    onBack: () -> Unit,
    onRetake: () -> Unit,
    onSettle: (String, Int, Int, String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("识别结果", style = MaterialTheme.typography.headlineMedium)
            Image(
                painter = rememberAsyncImagePainter(uiState.imagePath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(20.dp)),
            )

            if (uiState.isLoading) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    CircularProgressIndicator()
                    Text("正在估算签签数量...", modifier = Modifier.padding(top = 12.dp))
                }
            } else if (uiState.errorMessage != null) {
                Text(uiState.errorMessage ?: "", color = MaterialTheme.colorScheme.error)
            } else {
                Text("系统识别 ${uiState.estimatedCount} 根", style = MaterialTheme.typography.headlineSmall)
                Text(uiState.confidenceLabel, color = MaterialTheme.colorScheme.primary)
                OutlinedTextField(
                    value = uiState.adjustedCount.toString(),
                    onValueChange = viewModel::setAdjustedCount,
                    label = { Text("最终确认数量") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    AdjustButton(text = "-5", onClick = { viewModel.adjust(-5) })
                    AdjustButton(text = "-1", onClick = { viewModel.adjust(-1) })
                    AdjustButton(text = "+1", onClick = { viewModel.adjust(1) })
                    AdjustButton(text = "+5", onClick = { viewModel.adjust(5) })
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                    Text("返回")
                }
                OutlinedButton(onClick = onRetake, modifier = Modifier.weight(1f)) {
                    Text("重新识别")
                }
            }
            Button(
                onClick = {
                    onSettle(
                        uiState.imagePath,
                        uiState.estimatedCount,
                        uiState.adjustedCount,
                        uiState.confidenceLabel,
                    )
                },
                enabled = !uiState.isLoading && uiState.errorMessage == null,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("下一步结算")
            }
        }
    }
}

@Composable
private fun RowScope.AdjustButton(
    text: String,
    onClick: () -> Unit,
) {
    Button(onClick = onClick, modifier = Modifier.weight(1f)) {
        Text(text)
    }
}
