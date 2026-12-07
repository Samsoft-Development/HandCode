package am.samsoft.handcode

import am.samsoft.handcode.settings.ThemeMode
import am.samsoft.handcode.ui.HandCodeNavigation
import am.samsoft.handcode.ui.theme.HandCodeTheme
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// Единственная Activity приложения. Android открывает её по значку,
// а все экраны — обычные функции Compose, которые рисуются внутри неё.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Рисуем и под системными панелями (часы, жесты). Новые версии Android
        // включают этот режим принудительно, поэтому сразу делаем экраны под него.
        enableEdgeToEdge()
        val settingsFlow = (application as HandCodeApp).settings.settings
        // Настройки читаются с диска за доли секунды. Пока их нет, держим на экране заставку,
        // чтобы он не мигнул сначала пустым окном, а потом уже нужной темой.
        var settingsLoaded = false
        val content = findViewById<View>(android.R.id.content)
        content.viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                if (settingsLoaded) content.viewTreeObserver.removeOnPreDrawListener(this)
                return settingsLoaded
            }
        })
        setContent {
            val settings by settingsFlow.collectAsStateWithLifecycle(initialValue = null)
            val current = settings ?: return@setContent
            settingsLoaded = true
            val dark = when (current.theme) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }
            // Значки часов и батареи: тёмные на светлой теме, светлые — на тёмной.
            DisposableEffect(dark) {
                val style = if (dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose {}
            }
            // Тема оборачивает всё приложение, чтобы цвета и шрифты были едиными на всех экранах.
            HandCodeTheme(darkTheme = dark, codeFontSize = current.codeFontSize.sp.sp) {
                // Все экраны и переходы между ними: главная, уроки, задачи, песочница, настройки.
                HandCodeNavigation()
            }
        }
    }
}
