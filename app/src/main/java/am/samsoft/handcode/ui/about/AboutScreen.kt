package am.samsoft.handcode.ui.about

import am.samsoft.handcode.BuildConfig
import am.samsoft.handcode.R
import am.samsoft.handcode.ui.common.Screen
import am.samsoft.handcode.ui.common.TopBar
import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

// Адреса страниц. Само приложение в интернет не ходит: ссылки открывает браузер телефона.
private const val SOURCE_URL = "https://github.com/Samsoft-Development/HandCode"
private const val SITE_URL = "https://samsoft.am"

/** О приложении: версия, студия, честно про ИИ, ссылки и лицензии. */
@Composable
fun AboutScreen(onBack: () -> Unit, onLicense: (Component) -> Unit) {
    val openLink = linkOpener()
    Screen {
        TopBar(title = stringResource(R.string.settings_about), onBack = onBack)
        LazyColumn(Modifier.fillMaxSize()) {
            item {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppIcon()
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
                    Text(
                        stringResource(R.string.home_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(stringResource(R.string.about_studio), style = MaterialTheme.typography.titleMedium)
                    Paragraph(stringResource(R.string.about_free))
                    Paragraph(stringResource(R.string.about_ai))
                }
            }
            item { SectionTitle(stringResource(R.string.about_links)) }
            item { LinkItem(stringResource(R.string.about_source)) { openLink(SOURCE_URL) } }
            item { LinkItem(stringResource(R.string.about_site)) { openLink(SITE_URL) } }
            item {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.about_updates), style = MaterialTheme.typography.titleMedium)
                    Paragraph(stringResource(R.string.about_updates_text))
                }
            }
            item { HorizontalDivider() }
            item { SectionTitle(stringResource(R.string.about_licenses)) }
            item {
                Paragraph(
                    stringResource(R.string.about_licenses_text),
                    Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                )
            }
            items(OpenSourceComponents, key = { it.name }) { component ->
                ListItem(
                    headlineContent = { Text(component.name) },
                    supportingContent = { Text(component.license) },
                    trailingContent = {
                        Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = null)
                    },
                    modifier = Modifier.clickable { onLicense(component) },
                )
            }
        }
    }
}

/**
 * Значок приложения. Сам значок Android собирает из слоёв (adaptive icon), а Compose такие
 * не рисует, поэтому складываем его сами: чёрный круг и знак поверх.
 * Холст знака — 108 dp, а видна только середина 72 dp, как на рабочем столе телефона.
 */
@Composable
private fun AppIcon() {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.requiredSize(108.dp),
        )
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

@Composable
private fun Paragraph(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.bodyMedium, modifier = modifier)
}

@Composable
private fun LinkItem(text: String, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(text) },
        trailingContent = { Icon(painterResource(R.drawable.ic_open_in_new), contentDescription = null) },
        modifier = Modifier.clickable(onClick = onClick),
    )
}

/** Открывает ссылку в браузере. Если браузера нет, коротко говорит об этом и не падает. */
@Composable
private fun linkOpener(): (String) -> Unit {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val noBrowser = stringResource(R.string.about_no_browser)
    return { url ->
        try {
            uriHandler.openUri(url)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, noBrowser, Toast.LENGTH_SHORT).show()
        } catch (_: IllegalArgumentException) {
            // Compose сообщает так же: ссылку открыть нечем.
            Toast.makeText(context, noBrowser, Toast.LENGTH_SHORT).show()
        }
    }
}
