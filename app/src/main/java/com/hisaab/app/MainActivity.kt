package com.hisaab.app

import android.app.KeyguardManager
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hisaab.app.data.repository.ThemeChoice
import com.hisaab.app.ui.components.LockScreen
import com.hisaab.app.ui.navigation.HisaabApp
import com.hisaab.app.ui.theme.HisaabTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    private val app: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val loaded by app.settings.collectAsStateWithLifecycle()
            val settings = loaded ?: return@setContent
            val dark = when (settings.theme) {
                ThemeChoice.SYSTEM -> isSystemInDarkTheme()
                ThemeChoice.LIGHT -> false
                ThemeChoice.DARK -> true
            }
            LaunchedEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            val secure = getSystemService(KeyguardManager::class.java).isDeviceSecure
            LaunchedEffect(settings.lock, secure) {
                if (!settings.lock) app.unlocked = true
                else if (!secure) app.turnLockOff()
            }
            val holder = rememberSaveableStateHolder()

            HisaabTheme(darkTheme = dark) {
                Surface(Modifier.fillMaxSize()) {
                    if (settings.lock && secure && !app.unlocked) {
                        LockScreen(this@MainActivity) { app.unlocked = true }
                    } else {
                        holder.SaveableStateProvider("app") { HisaabApp() }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        app.onReturn()
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) app.onLeave()
    }
}
