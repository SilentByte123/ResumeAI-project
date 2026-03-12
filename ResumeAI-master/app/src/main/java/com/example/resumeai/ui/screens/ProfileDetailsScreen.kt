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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.resumeai.ui.components.SectionEditor
import com.example.resumeai.ui.theme.ResumeAITheme
import com.example.resumeai.viewmodel.ResumeViewModel

/**
 * Screen (C): Profile Details.
 * User enters Education, Certifications, Skills, and Other Knowledge.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileDetailsScreen(
    viewModel: ResumeViewModel,
    onBack: () -> Unit,
    onAnalyze: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.profileData.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile Details") },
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "Add your details to improve the ATS analysis and generate better suggestions.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // ── Education ───────────────────────────────────────────
            SectionEditor(
                title = "🎓 Education",
                entries = profile.educationEntries,
                onEntriesChanged = { viewModel.setEducation(it) },
                placeholder = "e.g. B.S. Computer Science, MIT, 2022"
            )

            // ── Certifications ──────────────────────────────────────
            SectionEditor(
                title = "📜 Certifications",
                entries = profile.certifications,
                onEntriesChanged = { viewModel.setCertifications(it) },
                placeholder = "e.g. AWS Solutions Architect"
            )

            // ── Skills ──────────────────────────────────────────────
            SectionEditor(
                title = "💡 Skills",
                entries = profile.skills,
                onEntriesChanged = { viewModel.setSkills(it) },
                placeholder = "e.g. Kotlin, Jetpack Compose"
            )

            // ── Other Knowledge ─────────────────────────────────────
            SectionEditor(
                title = "📚 Other Knowledge",
                entries = profile.otherKnowledge,
                onEntriesChanged = { viewModel.setOtherKnowledge(it) },
                placeholder = "e.g. Agile methodology, CI/CD"
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ── Analyze button ──────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = {
                        viewModel.runAnalysis()
                        onAnalyze()
                    },
                    modifier = Modifier.semantics { contentDescription = "Analyze resume" }
                ) {
                    Text("Analyze Resume")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ProfileDetailsScreenPreview() {
    ResumeAITheme {
        ProfileDetailsScreen(
            viewModel = ResumeViewModel(),
            onBack = {},
            onAnalyze = {}
        )
    }
}

