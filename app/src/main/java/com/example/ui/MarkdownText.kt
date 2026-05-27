package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val lines = markdown.split("\n")
    Column(modifier = modifier) {
        lines.forEach { line ->
            when {
                line.startsWith("# ") -> {
                    Text(
                        text = line.substring(2),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
                line.startsWith("## ") -> {
                    Text(
                        text = line.substring(3),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                line.startsWith("### ") -> {
                    Text(
                        text = line.substring(4),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
                line.startsWith("- ") || line.startsWith("* ") -> {
                    val content = if (line.startsWith("- ")) line.substring(2) else line.substring(2)
                    Row(
                        modifier = Modifier.padding(vertical = 2.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = parseBoldItalic(content, textColor),
                            style = MaterialTheme.typography.bodyLarge,
                            color = textColor
                        )
                    }
                }
                line.trim() == "---" -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                line.startsWith("> ") -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp, horizontal = 4.dp)
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(24.dp)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = parseBoldItalic(line.substring(2), textColor),
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = textColor,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
                else -> {
                    if (line.isNotEmpty()) {
                        Text(
                            text = parseBoldItalic(line, textColor),
                            style = MaterialTheme.typography.bodyLarge,
                            color = textColor,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    } else {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }
    }
}

/**
 * Basic parsing helper for inline Bold (**) and Italic (*) markdown markup
 */
private fun parseBoldItalic(text: String, defaultColor: Color): AnnotatedString {
    return buildAnnotatedString {
        var cursor = 0
        while (cursor < text.length) {
            val nextDoubleAsterisk = text.indexOf("**", cursor)
            val nextSingleAsterisk = text.indexOf("*", cursor)

            if (nextDoubleAsterisk != -1 && (nextSingleAsterisk == -1 || nextDoubleAsterisk <= nextSingleAsterisk)) {
                // Handle bold
                append(text.substring(cursor, nextDoubleAsterisk))
                val endBold = text.indexOf("**", nextDoubleAsterisk + 2)
                if (endBold != -1) {
                    val boldContent = text.substring(nextDoubleAsterisk + 2, endBold)
                    val boldStart = length
                    append(boldContent)
                    addStyle(
                        style = SpanStyle(fontWeight = FontWeight.Bold, color = defaultColor),
                        start = boldStart,
                        end = length
                    )
                    cursor = endBold + 2
                } else {
                    append("**")
                    cursor = nextDoubleAsterisk + 2
                }
            } else if (nextSingleAsterisk != -1) {
                // Handle italic
                append(text.substring(cursor, nextSingleAsterisk))
                val endItalic = text.indexOf("*", nextSingleAsterisk + 1)
                if (endItalic != -1) {
                    val italicContent = text.substring(nextSingleAsterisk + 1, endItalic)
                    val italicStart = length
                    append(italicContent)
                    addStyle(
                        style = SpanStyle(fontStyle = FontStyle.Italic, color = defaultColor),
                        start = italicStart,
                        end = length
                    )
                    cursor = endItalic + 1
                } else {
                    append("*")
                    cursor = nextSingleAsterisk + 1
                }
            } else {
                append(text.substring(cursor))
                break
            }
        }
    }
}
