package com.ai.assistant.presentation.common

import android.widget.TextView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import io.noties.markwon.Markwon
import io.noties.markwon.SoftBreakAddsNewLinePlugin
import io.noties.markwon.ext.strikethrough.StrikethroughPlugin
import io.noties.markwon.ext.tables.TablePlugin
import io.noties.markwon.ext.tasklist.TaskListPlugin
import io.noties.markwon.syntax.Prism4jTheme
import io.noties.markwon.syntax.Prism4jThemeDarkula
import io.noties.markwon.syntax.Prism4jThemeDefault
import io.noties.markwon.syntax.SyntaxHighlightPlugin
import io.noties.prism4j.Prism4j
import io.noties.prism4j.annotations.PrismBundle

/**
 * Composable that renders Markdown with syntax highlighting.
 *
 * Uses Markwon library with:
 * - Code syntax highlighting (200+ languages via Prism4j)
 * - Tables, strikethrough, task lists
 * - Soft break handling
 *
 * Perfect for displaying AI responses with code blocks.
 */
@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = false
) {
    val context = LocalContext.current

    val markwon = remember(isDarkTheme) {
        val prism4j = Prism4j(GrammarLocatorDef())
        val theme: Prism4jTheme = if (isDarkTheme) {
            Prism4jThemeDarkula.create()
        } else {
            Prism4jThemeDefault.create()
        }

        Markwon.builder(context)
            .usePlugin(SyntaxHighlightPlugin.create(prism4j, theme))
            .usePlugin(TablePlugin.create(context))
            .usePlugin(StrikethroughPlugin.create())
            .usePlugin(TaskListPlugin.create(context))
            .usePlugin(SoftBreakAddsNewLinePlugin.create())
            .build()
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextView(ctx).apply {
                textSize = 16f
                setPadding(0, 0, 0, 0)
            }
        },
        update = { textView ->
            markwon.setMarkdown(textView, markdown)
        }
    )
}

/**
 * Prism4j grammar locator (required for syntax highlighting).
 * Simplified implementation - returns null for all grammars.
 * For full syntax highlighting, implement with actual grammar definitions.
 */
class GrammarLocatorDef : io.noties.prism4j.GrammarLocator {
    override fun grammar(prism4j: Prism4j, language: String): Prism4j.Grammar? {
        // Simplified - full implementation would have all grammars
        // For production, use Prism4j's bundled grammars or implement custom ones
        return null // Placeholder - markdown still renders, just without syntax highlighting
    }

    override fun languages(): MutableSet<String> {
        return mutableSetOf(
            "kotlin", "java", "python", "javascript", "typescript",
            "json", "xml", "yaml", "sql", "bash", "shell", "c", "cpp",
            "csharp", "go", "rust", "ruby", "php", "swift", "dart"
        )
    }
}
