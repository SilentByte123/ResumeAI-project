package com.example.resumeai.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TaskAlt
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.resumeai.ui.theme.ResumeAITheme
import com.example.resumeai.viewmodel.ResumeViewModel

/**
 * Screen (F): Export.
 * Allows copying the final resume to clipboard or sharing via Intent.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(
    viewModel: ResumeViewModel,
    onBack: () -> Unit,
    onStartOver: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val finalResume = viewModel.buildFinalResume()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Export Resume") },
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
            Spacer(modifier = Modifier.height(16.dp))

            Icon(
                imageVector = Icons.Filled.TaskAlt,
                contentDescription = "Done",
                modifier = Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Your Enhanced Resume is Ready!",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() }
            )

            Text(
                text = "Copy the text below or share it directly.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            HorizontalDivider()

            // ── Resume preview ──────────────────────────────────────
            Text(
                text = finalResume.ifBlank { "(No resume content)" },
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )

            HorizontalDivider()

            // ── Copy to clipboard ───────────────────────────────────
            Button(
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Enhanced Resume", finalResume))
                    Toast.makeText(context, "Resume copied to clipboard!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .semantics { contentDescription = "Copy resume to clipboard" }
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null)
                Text("  Copy to Clipboard")
            }

            // ── Share via intent ────────────────────────────────────
            OutlinedButton(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "My Enhanced Resume")
                        putExtra(Intent.EXTRA_TEXT, finalResume)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share Resume"))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .semantics { contentDescription = "Share resume" }
            ) {
                Icon(Icons.Filled.Share, contentDescription = null)
                Text("  Share")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Start over ──────────────────────────────────────────
            OutlinedButton(
                onClick = {
                    viewModel.resetAll()
                    onStartOver()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .semantics { contentDescription = "Start over with a new resume" }
            ) {
                Icon(Icons.Filled.RestartAlt, contentDescription = null)
                Text("  Start Over")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ExportScreenPreview() {
    ResumeAITheme {
        ExportScreen(
            viewModel = ResumeViewModel().apply {
                setResumeText("John Doe\nAndroid Developer\n\nExperience\nBuilt apps with Kotlin and Jetpack Compose.")
            },
            onBack = {},
            onStartOver = {}
        )
    }
}

