package am.samsoft.handcode.ui.settings

import am.samsoft.handcode.R
import am.samsoft.handcode.settings.CodeFontSize
import am.samsoft.handcode.settings.Settings
import am.samsoft.handcode.settings.ThemeMode
import am.samsoft.handcode.ui.common.Screen
import am.samsoft.handcode.ui.common.TopBar
import am.samsoft.handcode.ui.course.handCodeApp
import am.samsoft.handcode.ui.theme.JetBrainsMono
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Настройки: тема, размер шрифта кода и вход на экран «О приложении». */
@Composable
fun SettingsScreen(onBack: () -> Unit, onAbout: () -> Unit) {
    val store = handCodeApp().settings
    // Настройки уже прочитаны при запуске (см. MainActivity), поэтому значение по умолчанию
    // здесь видно только долю секунды, если вообще видно.
    val settings by store.settings.collectAsStateWithLifecycle(initialValue = Settings())

    Screen {
        TopBar(title = stringResource(R.string.settings_title), onBack = onBack)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            SectionTitle(stringResource(R.string.settings_theme))
            Column(Modifier.selectableGroup()) {
                ThemeMode.entries.forEach { mode ->
                    Choice(
                        text = stringResource(mode.label()),
                        selected = settings.theme == mode,
                        onSelect = { store.setTheme(mode) },
                    )
                }
            }

            HorizontalDivider(Modifier.padding(top = 8.dp))
            SectionTitle(stringResource(R.string.settings_code_font))
            Column(Modifier.selectableGroup()) {
                CodeFontSize.entries.forEach { size ->
                    Choice(
                        text = stringResource(size.label()),
                        selected = settings.codeFontSize == size,
                        onSelect = { store.setCodeFontSize(size) },
                    )
                }
            }
            // Пример строки кода выбранным размером: сразу видно, как будет в редакторе.
            Text(
                stringResource(R.string.settings_code_font_sample),
                style = TextStyle(fontFamily = JetBrainsMono, fontSize = settings.codeFontSize.sp.sp),
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                    .padding(16.dp),
            )

            HorizontalDivider(Modifier.padding(top = 8.dp))
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_about)) },
                trailingContent = {
                    Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null)
                },
                modifier = Modifier.clickable(onClick = onAbout),
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
    )
}

/** Строка выбора: кружок слева и текст. Нажать можно на всю строку, а не только на кружок. */
@Composable
private fun Choice(text: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Нажатие обрабатывает вся строка, поэтому у самого кружка обработчика нет.
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(16.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

private fun ThemeMode.label(): Int = when (this) {
    ThemeMode.System -> R.string.settings_theme_system
    ThemeMode.Light -> R.string.settings_theme_light
    ThemeMode.Dark -> R.string.settings_theme_dark
}

private fun CodeFontSize.label(): Int = when (this) {
    CodeFontSize.Small -> R.string.settings_code_font_small
    CodeFontSize.Medium -> R.string.settings_code_font_medium
    CodeFontSize.Large -> R.string.settings_code_font_large
}
