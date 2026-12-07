package am.samsoft.handcode

import am.samsoft.handcode.ui.theme.HandCodeTheme
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview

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
                StartScreen()
            }
        }
    }
}

// Временный стартовый экран этапа 1: только название приложения по центру.
// Настоящая главная появится на этапе 4.
@Composable
fun StartScreen(modifier: Modifier = Modifier) {
    // Scaffold — каркас экрана Material 3. innerPadding — отступы, чтобы текст
    // не залезал под системные панели.
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayMedium
            )
        }
    }
}

// Превью: Android Studio рисует этот экран прямо в редакторе, без запуска на телефоне.
@Preview(showBackground = true)
@Composable
private fun StartScreenPreview() {
    HandCodeTheme {
        StartScreen()
    }
}
