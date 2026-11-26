package com.appblock

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.appblock.ui.AppblockTheme
import com.appblock.ui.HomeScreen
import com.appblock.ui.MainViewModel

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent { AppblockTheme { HomeScreen(vm) } }
    }

    override fun onResume() {
        super.onResume()
        // После возвращения из системных настроек обновляем статусы разрешений.
        vm.refresh()
    }
}
