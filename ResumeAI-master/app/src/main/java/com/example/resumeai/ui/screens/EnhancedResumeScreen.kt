package com.example.resumeai.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HighlightOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.resumeai.ui.components.SuggestionDiffRow
import com.example.resumeai.ui.theme.ResumeAITheme
import com.example.resumeai.viewmodel.ResumeViewModel

/**
 * Screen (E): Enhanced Resume Preview.
 * Shows original vs. enhanced text with toggleable suggestions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedResumeScreen(
    viewModel: ResumeViewModel,
    onBack: () -> Unit,
    onExport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val enhancedResult by viewModel.enhancedResult.collectAsState()
    val resumeData by viewModel.resumeData.collectAsState()
    val acceptedCount = enhancedResult.suggestions.count { it.accepted }
    val totalCount = enhancedResult.suggestions.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Enhanced Resume") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Go back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Summary ─────────────────────────────────────────────
            Text(
                text = "Review Suggestions",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() }
            )

            Text(
                text = "$acceptedCount of $totalCount suggestions accepted",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // ── Bulk actions ────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.acceptAllSuggestions() },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Text("  Accept All")
                }
                OutlinedButton(
                    onClick = { viewModel.rejectAllSuggestions() },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.HighlightOff, contentDescription = null)
                    Text("  Reject All")
                }
            }

            HorizontalDivider()

            // ── Suggestion cards ────────────────────────────────────
            if (enhancedResult.suggestions.isEmpty()) {
                Text(
                    text = "No suggestions generated. Your resume looks good!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                enhancedResult.suggestions.forEach { suggestion ->
                    SuggestionDiffRow(
                        suggestion = suggestion,
                        onToggle = { viewModel.toggleSuggestion(it) }
                    )
                }
            }

            HorizontalDivider()

            // ── Preview of final text ───────────────────────────────
            Text(
                text = "Final Preview",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() }
            )

            Text(
                text = if (acceptedCount > 0) enhancedResult.enhancedResumeText
                else resumeData.rawText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ── Export button ────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onExport,
                    modifier = Modifier.semantics { contentDescription = "Export resume" }
                ) {
                    Text("Export Resume")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun EnhancedResumeScreenPreview() {
    ResumeAITheme {
        EnhancedResumeScreen(
            viewModel = ResumeViewModel().apply {
                setResumeText("Experience\nworked on Android apps using Kotlin.\n\nSkills\nKotlin, Java")
                setSkills(listOf("Kotlin", "Java"))
                runAnalysis()
                runEnhancement()
            },
            onBack = {},
            onExport = {}
        )
    }
}

