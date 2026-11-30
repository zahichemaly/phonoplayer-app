package com.zc.phonoplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.zc.phonoplayer.lab.SoundLabScreen
import com.zc.phonoplayer.ui.theme.PhonoplayerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhonoplayerTheme {
                SoundLabScreen()
            }
        }
    }
}
