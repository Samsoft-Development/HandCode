package am.samsoft.handcode.ui.sandbox

import am.samsoft.handcode.R
import am.samsoft.handcode.sandbox.SandboxFiles
import am.samsoft.handcode.sandbox.SandboxFiles.NameCheck
import android.text.format.DateFormat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Date

/** Список своих файлов — программ и текстовых: открыть, создать, переименовать, удалить. */
@Composable
fun ColumnScope.FilesPane(
    state: SandboxUiState,
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
    /** Создать файл: true — текстовый, false — программу. */
    onNew: (text: Boolean) -> Unit,
    onCheckName: (input: String, current: String) -> NameCheck,
    onRename: (from: String, input: String) -> Unit,
    onDelete: (String) -> Unit,
) {
    // Какой файл сейчас переименовывают или удаляют (null — окно закрыто).
    var renaming by rememberSaveable { mutableStateOf<String?>(null) }
    var deleting by rememberSaveable { mutableStateOf<String?>(null) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.action_back))
        }
        Text(
            stringResource(R.string.files_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f),
        )
        // Кнопка «Создать» спрашивает, что нужно: программа или текстовый файл.
        Box {
            var choosing by remember { mutableStateOf(false) }
            Button(onClick = { choosing = true }) {
                Icon(painterResource(R.drawable.ic_add), contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_new_file))
            }
            DropdownMenu(expanded = choosing, onDismissRequest = { choosing = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.action_new_program)) },
                    onClick = {
                        choosing = false
                        onNew(false)
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.action_new_text)) },
                    onClick = {
                        choosing = false
                        onNew(true)
                    },
                )
            }
        }
    }
    HorizontalDivider()
    LazyColumn(Modifier.weight(1f)) {
        items(state.files, key = { it.name }) { file ->
            FileRow(
                file = file,
                isOpen = file.name == state.fileName,
                onOpen = { onOpen(file.name) },
                onRename = { renaming = file.name },
                onDelete = { deleting = file.name },
            )
            HorizontalDivider()
        }
    }

    renaming?.let { name ->
        RenameDialog(
            name = name,
            onCheck = { onCheckName(it, name) },
            onConfirm = { input ->
                onRename(name, input)
                renaming = null
            },
            onDismiss = { renaming = null },
        )
    }
    deleting?.let { name ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.delete_title, name)) },
            text = { Text(stringResource(R.string.delete_text)) },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(name)
                    deleting = null
                }) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@Composable
private fun FileRow(
    file: SandboxFiles.Entry,
    isOpen: Boolean,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                file.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isOpen) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val changed = changedText(file.lastModified)
            Text(
                if (isOpen) "$changed · ${stringResource(R.string.files_current)}" else changed,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onRename) {
            Icon(painterResource(R.drawable.ic_edit), contentDescription = stringResource(R.string.action_rename))
        }
        IconButton(onClick = onDelete) {
            Icon(painterResource(R.drawable.ic_delete), contentDescription = stringResource(R.string.action_delete))
        }
    }
}

@Composable
private fun RenameDialog(
    name: String,
    onCheck: (String) -> NameCheck,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var input by rememberSaveable { mutableStateOf(SandboxFiles.baseName(name)) }
    val check = onCheck(input)
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.rename_title)) },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text(stringResource(R.string.rename_label)) },
                // Расширение при переименовании не меняется: программа остаётся программой.
                suffix = { Text(SandboxFiles.extensionOf(name) ?: SandboxFiles.EXTENSION) },
                singleLine = true,
                isError = check !is NameCheck.Ok,
                supportingText = {
                    val error = when (check) {
                        NameCheck.Empty -> R.string.name_error_empty
                        NameCheck.Invalid -> R.string.name_error_invalid
                        NameCheck.Exists -> R.string.name_error_exists
                        is NameCheck.Ok -> null
                    }
                    if (error != null) Text(stringResource(error))
                },
                modifier = Modifier.focusRequester(focus),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(input) }, enabled = check is NameCheck.Ok) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

/** Подпись «когда изменена»: «только что», «5 мин назад», «сегодня, 16:43», «вчера, 09:10» или дата. */
@Composable
private fun changedText(lastModified: Long): String {
    val context = LocalContext.current
    // Формат времени и даты — как в настройках телефона (24 или 12 часов, порядок дня и месяца).
    fun time(at: Long) = DateFormat.getTimeFormat(context).format(Date(at))
    return when (val changed = ChangedTime.of(lastModified, System.currentTimeMillis())) {
        ChangedTime.JustNow -> stringResource(R.string.changed_just_now)
        is ChangedTime.MinutesAgo -> stringResource(R.string.changed_minutes_ago, changed.minutes)
        is ChangedTime.Today -> stringResource(R.string.changed_today, time(changed.time))
        is ChangedTime.Yesterday -> stringResource(R.string.changed_yesterday, time(changed.time))
        is ChangedTime.Earlier -> DateFormat.getDateFormat(context).format(Date(changed.time))
    }
}
