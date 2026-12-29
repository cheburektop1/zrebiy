package com.example.zhrebiy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.zhrebiy.ui.AppNavigation
import com.example.zhrebiy.ui.theme.ZhrebiyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ZhrebiyTheme { AppNavigation() } }
    }
}
