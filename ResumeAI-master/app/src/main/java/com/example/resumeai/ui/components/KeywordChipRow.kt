package com.example.resumeai.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.resumeai.ui.theme.ResumeAITheme

/**
 * Horizontally scrollable row of keyword chips.
 *
 * @param keywords List of keywords to display.
 * @param highlightMissing If true, chips are styled as "missing" (red tint).
 */
@Composable
fun KeywordChipRow(
    keywords: List<String>,
    modifier: Modifier = Modifier,
    highlightMissing: Boolean = false,
    label: String = "Keywords"
) {
    val chipColor = if (highlightMissing)
        Color(0xFFF44336).copy(alpha = 0.15f)
    else
        MaterialTheme.colorScheme.primaryContainer

    val textColor = if (highlightMissing)
        Color(0xFFC62828)
    else
        MaterialTheme.colorScheme.onPrimaryContainer

    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .semantics { contentDescription = "$label: ${keywords.joinToString(", ")}" },
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        keywords.forEach { keyword ->
            AssistChip(
                onClick = { /* no-op for now */ },
                label = {
                    Text(
                        text = keyword,
                        style = MaterialTheme.typography.labelMedium,
                        color = textColor
                    )
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = chipColor
                )
            )
        }
    }
}

// ── Previews ──────────────────────────────────────────────────────
@Preview(showBackground = true)
@Composable
private fun KeywordChipRowFoundPreview() {
    ResumeAITheme {
        KeywordChipRow(
            keywords = listOf("Kotlin", "Android", "MVVM", "Coroutines"),
            modifier = Modifier.padding(16.dp),
            label = "Found Keywords"
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun KeywordChipRowMissingPreview() {
    ResumeAITheme {
        KeywordChipRow(
            keywords = listOf("Hilt", "Room", "CI/CD"),
            highlightMissing = true,
            modifier = Modifier.padding(16.dp),
            label = "Missing Keywords"
        )
    }
}

