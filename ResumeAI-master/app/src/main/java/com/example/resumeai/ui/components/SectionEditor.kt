package com.example.resumeai.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.resumeai.ui.theme.ResumeAITheme

/**
 * Reusable editor for a list of string entries (education, certifications, skills, etc.).
 * Users can add new entries and remove existing ones.
 *
 * @param title   Section title (e.g. "Education").
 * @param entries Current list of entries.
 * @param onEntriesChanged Callback when the list changes.
 * @param placeholder Hint text for the input field.
 * @param maxEntries Maximum number of entries allowed.
 */
@Composable
fun SectionEditor(
    title: String,
    entries: List<String>,
    onEntriesChanged: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Add new entry…",
    maxEntries: Int = 20
) {
    var currentInput by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "$title section editor" }
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Input row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = currentInput,
                onValueChange = {
                    currentInput = it
                    showError = false
                },
                modifier = Modifier.weight(1f),
                placeholder = { Text(placeholder) },
                singleLine = true,
                isError = showError,
                supportingText = if (showError) {
                    { Text("Entry cannot be empty") }
                } else null
            )

            FilledTonalIconButton(
                onClick = {
                    val trimmed = currentInput.trim()
                    if (trimmed.isNotEmpty() && entries.size < maxEntries) {
                        onEntriesChanged(entries + trimmed)
                        currentInput = ""
                    } else if (trimmed.isEmpty()) {
                        showError = true
                    }
                },
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add $title entry"
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Existing entries
        entries.forEachIndexed { index, entry ->
            AnimatedVisibility(visible = true) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "• $entry",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            onEntriesChanged(entries.toMutableList().also { it.removeAt(index) })
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Remove $entry",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        if (entries.size >= maxEntries) {
            Text(
                text = "Maximum $maxEntries entries reached.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

// ── Previews ──────────────────────────────────────────────────────
@Preview(showBackground = true)
@Composable
private fun SectionEditorPreview() {
    ResumeAITheme {
        SectionEditor(
            title = "Skills",
            entries = listOf("Kotlin", "Android", "Jetpack Compose"),
            onEntriesChanged = {},
            modifier = Modifier.padding(16.dp),
            placeholder = "Add a skill…"
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SectionEditorEmptyPreview() {
    ResumeAITheme {
        SectionEditor(
            title = "Certifications",
            entries = emptyList(),
            onEntriesChanged = {},
            modifier = Modifier.padding(16.dp),
            placeholder = "e.g. AWS Solutions Architect"
        )
    }
}

