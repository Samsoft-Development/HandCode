package am.samsoft.handcode.ui.console

import am.samsoft.handcode.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Консоль на весь экран: кнопка возврата ([backLabel]), заголовок, «Стоп» или «Ещё раз»,
 * строка состояния Python и сама консоль. Её показывают песочница, урок и задача.
 */
@Composable
fun ColumnScope.ConsolePane(
    title: String,
    backLabel: String,
    console: ConsoleState,
    onBack: () -> Unit,
    onStop: () -> Unit,
    onRunAgain: () -> Unit,
    onInputChange: (String) -> Unit,
    onSubmitInput: () -> Unit,
    onGoToLine: ((Int) -> Unit)?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TextButton(onClick = onBack) {
            Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(backLabel)
        }
        Text(
            title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        if (console.canStop) {
            OutlinedButton(onClick = onStop) {
                Icon(painterResource(R.drawable.ic_stop), contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_stop))
            }
        } else {
            Button(onClick = onRunAgain, enabled = console.canRun) {
                Icon(painterResource(R.drawable.ic_play), contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.action_run_again))
            }
        }
    }
    Text(
        consoleStatusText(console),
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(horizontal = 16.dp),
    )
    ConsolePanel(
        state = console,
        onInputChange = onInputChange,
        onSubmitInput = onSubmitInput,
        onGoToLine = onGoToLine,
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(8.dp),
    )
}
