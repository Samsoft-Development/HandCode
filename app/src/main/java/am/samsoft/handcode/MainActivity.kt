package am.samsoft.handcode

import am.samsoft.handcode.ui.HandCodeNavigation
import am.samsoft.handcode.ui.theme.HandCodeTheme
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

// Единственная Activity приложения. Android открывает её по значку,
// а все экраны — обычные функции Compose, которые рисуются внутри неё.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Рисуем и под системными панелями (часы, жесты). Новые версии Android
        // включают этот режим принудительно, поэтому сразу делаем экраны под него.
        enableEdgeToEdge()
        setContent {
            // Тема оборачивает всё приложение, чтобы цвета и шрифты были едиными на всех экранах.
            HandCodeTheme {
                // Все экраны и переходы между ними: главная, уроки, задачи, песочница.
                HandCodeNavigation()
            }
        }
    }
}
