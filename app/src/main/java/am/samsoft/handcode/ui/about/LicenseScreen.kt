package am.samsoft.handcode.ui.about

import am.samsoft.handcode.R
import am.samsoft.handcode.ui.common.Screen
import am.samsoft.handcode.ui.common.TopBar
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Полный текст лицензии из assets/licenses/[file]. Лицензии — юридические тексты,
 * поэтому они на английском, как их опубликовали авторы, без перевода.
 */
@Composable
fun LicenseScreen(title: String, file: String, onBack: () -> Unit) {
    val assets = LocalContext.current.assets
    val missing = stringResource(R.string.license_missing)
    // Файл читаем не на главном потоке: лицензия GPL — это 35 КБ текста.
    val text by produceState<String?>(initialValue = null, file) {
        value = withContext(Dispatchers.IO) {
            try {
                LicenseText.reflow(assets.open("licenses/$file").bufferedReader().use { it.readText() })
            } catch (_: IOException) {
                missing
            }
        }
    }

    Screen {
        TopBar(title = title, onBack = onBack)
        val current = text
        if (current == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            // Текст можно выделить и скопировать.
            SelectionContainer {
                Text(
                    current,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                )
            }
        }
    }
}
