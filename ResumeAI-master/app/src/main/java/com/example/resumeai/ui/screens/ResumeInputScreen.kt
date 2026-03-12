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
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.resumeai.domain.models.TargetRole
import com.example.resumeai.ui.theme.ResumeAITheme
import com.example.resumeai.viewmodel.ResumeViewModel

/**
 * Screen (B): Resume Input.
 * User selects a target role, pastes resume text, and optionally "uploads" a file (placeholder).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResumeInputScreen(
    viewModel: ResumeViewModel,
    onBack: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val resumeData by viewModel.resumeData.collectAsState()
    var showValidationError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Enter Your Resume") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Target Role Dropdown ────────────────────────────────
            Text(
                text = "Target Role",
                style = MaterialTheme.typography.titleMedium
            )

            RoleDropdown(
                selectedRole = resumeData.targetRole,
                onRoleSelected = { viewModel.setTargetRole(it) }
            )

            // ── Resume Text Area ────────────────────────────────────
            Text(
                text = "Resume Text",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = resumeData.rawText,
                onValueChange = {
                    viewModel.setResumeText(it)
                    showValidationError = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .semantics { contentDescription = "Resume text input" },
                placeholder = { Text("Paste your resume text here…") },
                isError = showValidationError && resumeData.rawText.isBlank(),
                supportingText = if (showValidationError && resumeData.rawText.isBlank()) {
                    { Text("Resume text is required.") }
                } else {
                    {
                        val wordCount = resumeData.rawText.split("\\s+".toRegex())
                            .filter { it.isNotBlank() }.size
                        Text("$wordCount words")
                    }
                }
            )

            // ── Upload placeholder ──────────────────────────────────
            OutlinedButton(
                onClick = {
                    // Future: launch file picker intent (ActivityResultContracts.OpenDocument)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.UploadFile, contentDescription = null)
                Text("  Upload Resume (Coming Soon)", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── Next button ─────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = {
                        if (viewModel.isResumeValid()) {
                            onNext()
                        } else {
                            showValidationError = true
                        }
                    },
                    modifier = Modifier.semantics { contentDescription = "Continue to profile details" }
                ) {
                    Text("Next: Profile Details")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoleDropdown(
    selectedRole: TargetRole,
    onRoleSelected: (TargetRole) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedRole.displayName,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            TargetRole.entries.forEach { role ->
                DropdownMenuItem(
                    text = { Text(role.displayName) },
                    onClick = {
                        onRoleSelected(role)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ResumeInputScreenPreview() {
    ResumeAITheme {
        ResumeInputScreen(
            viewModel = ResumeViewModel(),
            onBack = {},
            onNext = {}
        )
    }
}

