package com.qianqian.counter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.qianqian.counter.ui.QianQianApp
import com.qianqian.counter.ui.theme.QianQianTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QianQianTheme {
                QianQianApp()
            }
        }
    }
}
