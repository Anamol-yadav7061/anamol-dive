package com.anamoldive.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.anamoldive.app.ui.AnamolDiveAppUI
import com.anamoldive.app.ui.theme.AnamolDiveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AnamolDiveTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    AnamolDiveAppUI()
                }
            }
        }
    }
}
