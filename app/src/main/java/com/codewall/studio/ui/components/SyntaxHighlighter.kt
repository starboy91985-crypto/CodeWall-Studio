package com.codewall.studio.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.codewall.studio.runtime.CodeType

class CodeSyntaxTransformation(
    private val codeType: CodeType,
    private val isDark: Boolean
) : VisualTransformation {

    private val keywordColor = if (isDark) Color(0xFFC792EA) else Color(0xFF7B1FA2)
    private val stringColor = if (isDark) Color(0xFFC3E88D) else Color(0xFF2E7D32)
    private val numberColor = if (isDark) Color(0xFFF78C6C) else Color(0xFFD84315)
    private val commentColor = if (isDark) Color(0xFF676E95) else Color(0xFF78909C)
    private val tagColor = if (isDark) Color(0xFF00E5FF) else Color(0xFF0277BD)
    private val funcColor = if (isDark) Color(0xFF82AAFF) else Color(0xFF1565C0)

    private val keywordRegex = Regex(
        "\\b(const|let|var|function|return|if|else|elif|for|while|break|continue|def|import|from|in|and|or|not|True|False|None|true|false|null|void|uniform|precision|float|vec2|vec3|vec4|int|new|class|try|catch)\\b"
    )
    private val tagRegex = Regex("</?[A-Za-z0-9\\-]+|>")
    private val stringRegex = Regex("(\"([^\"\\\\]|\\\\.)*\"|'([^'\\\\]|\\\\.)*'|`([^`\\\\]|\\\\.)*`)")
    private val numberRegex = Regex("\\b\\d+(\\.\\d+)?\\b")
    private val commentRegex = Regex("(//[^\\n]*|#[^\\n]*|/\\*[\\s\\S]*?\\*/)")
    private val callRegex = Regex("\\b([A-Za-z_][A-Za-z0-9_]*)\\s*(?=\\()")

    override fun filter(text: AnnotatedString): TransformedText {
        val src = text.text
        val builder = AnnotatedString.Builder(src)

        if (codeType == CodeType.SINGLE_HTML || codeType == CodeType.SPLIT_WEB) {
            tagRegex.findAll(src).forEach {
                builder.addStyle(SpanStyle(color = tagColor), it.range.first, it.range.last + 1)
            }
        }
        callRegex.findAll(src).forEach {
            val group = it.groups[1] ?: return@forEach
            builder.addStyle(SpanStyle(color = funcColor), group.range.first, group.range.last + 1)
        }
        keywordRegex.findAll(src).forEach {
            builder.addStyle(SpanStyle(color = keywordColor), it.range.first, it.range.last + 1)
        }
        numberRegex.findAll(src).forEach {
            builder.addStyle(SpanStyle(color = numberColor), it.range.first, it.range.last + 1)
        }
        stringRegex.findAll(src).forEach {
            builder.addStyle(SpanStyle(color = stringColor), it.range.first, it.range.last + 1)
        }
        commentRegex.findAll(src).forEach {
            builder.addStyle(SpanStyle(color = commentColor), it.range.first, it.range.last + 1)
        }

        return TransformedText(builder.toAnnotatedString(), OffsetMapping.Identity)
    }
}
