package am.samsoft.handcode.editor

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString

/** Код с подсветкой — для показа без редактирования: примеры в уроке, решение задачи. */
fun highlightPython(code: String, colors: CodeColors): AnnotatedString = buildAnnotatedString {
    append(code)
    for (token in PythonHighlighter.tokenize(code)) {
        addStyle(colors.styleFor(token.kind), token.start, token.end)
    }
}
