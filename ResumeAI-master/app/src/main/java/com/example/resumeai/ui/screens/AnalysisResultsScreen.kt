package com.example.resumeai.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.resumeai.ui.components.FeedbackCard
import com.example.resumeai.ui.components.FeedbackType
import com.example.resumeai.ui.components.KeywordChipRow
import com.example.resumeai.ui.components.ScoreGauge
import com.example.resumeai.ui.theme.ResumeAITheme
import com.example.resumeai.viewmodel.ResumeViewModel

/**
 * Screen (D): Analysis Results.
 * Displays ATS score, section scores, formatting issues, and keyword gaps.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisResultsScreen(
    viewModel: ResumeViewModel,
    onBack: () -> Unit,
    onEnhance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val result by viewModel.analysisResult.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Analysis Results") },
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // ── ATS Score Gauge ─────────────────────────────────────
            ScoreGauge(
                score = result.atsScore,
                modifier = Modifier.padding(top = 8.dp)
            )

            HorizontalDivider()

            // ── Section Scores ──────────────────────────────────────
            Text(
                text = "Section Scores",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { heading() }
            )

            result.sectionScores.forEach { (section, score) ->
                SectionScoreBar(section = section, score = score)
            }

            HorizontalDivider()

            // ── Found Keywords ──────────────────────────────────────
            if (result.foundKeywords.isNotEmpty()) {
                Text(
                    text = "✅ Found Keywords (${result.foundKeywords.size})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth()
                )
                KeywordChipRow(
                    keywords = result.foundKeywords,
                    label = "Found Keywords"
                )
            }

            // ── Missing Keywords ────────────────────────────────────
            if (result.missingKeywords.isNotEmpty()) {
                Text(
                    text = "⚠️ Missing Keywords (${result.missingKeywords.size})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth()
                )
                KeywordChipRow(
                    keywords = result.missingKeywords,
                    highlightMissing = true,
                    label = "Missing Keywords"
                )
            }

            HorizontalDivider()

            // ── Formatting Issues ───────────────────────────────────
            if (result.formattingIssues.isNotEmpty()) {
                Text(
                    text = "Feedback & Issues",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { heading() }
                )

                result.formattingIssues.forEach { issue ->
                    val type = when {
                        issue.contains("missing", ignoreCase = true) -> FeedbackType.ERROR
                        issue.contains("too short", ignoreCase = true) -> FeedbackType.WARNING
                        issue.contains("too long", ignoreCase = true) -> FeedbackType.WARNING
                        issue.contains("no ", ignoreCase = true) -> FeedbackType.WARNING
                        else -> FeedbackType.INFO
                    }
                    FeedbackCard(message = issue, type = type)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── Enhance button ──────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = {
                        viewModel.runEnhancement()
                        onEnhance()
                    },
                    modifier = Modifier.semantics { contentDescription = "Enhance resume" }
                ) {
                    Text("Enhance Resume")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionScoreBar(section: String, score: Int) {
    val barColor = when {
        score >= 70 -> Color(0xFF4CAF50)
        score >= 40 -> Color(0xFFFFC107)
        else -> Color(0xFFF44336)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "$section score: $score out of 100" },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = section,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(100.dp)
        )
        LinearProgressIndicator(
            progress = { score / 100f },
            modifier = Modifier
                .weight(1f)
                .height(10.dp),
            color = barColor,
            trackColor = barColor.copy(alpha = 0.15f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$score",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AnalysisResultsScreenPreview() {
    ResumeAITheme {
        AnalysisResultsScreen(
            viewModel = ResumeViewModel().apply {
                setResumeText("Experience\nworked on Android apps using Kotlin and MVVM.\n\nSkills\nKotlin, Java")
                setSkills(listOf("Kotlin", "Java"))
                runAnalysis()
            },
            onBack = {},
            onEnhance = {}
        )
    }
}

