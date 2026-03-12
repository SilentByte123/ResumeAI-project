package com.example.resumeai.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.resumeai.domain.models.Suggestion
import com.example.resumeai.ui.theme.ResumeAITheme

/**
 * Displays a side-by-side (or stacked) diff of an original vs. enhanced snippet,
 * with a toggle to accept/reject the suggestion.
 */
@Composable
fun SuggestionDiffRow(
    suggestion: Suggestion,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (suggestion.accepted)
            Color(0xFF4CAF50).copy(alpha = 0.08f)
        else
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        label = "suggestionBg"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "Suggestion for ${suggestion.section}: ${suggestion.reason}"
            },
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header: section + toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = suggestion.section,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Switch(
                    checked = suggestion.accepted,
                    onCheckedChange = { onToggle(suggestion.id) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF4CAF50),
                        checkedTrackColor = Color(0xFF4CAF50).copy(alpha = 0.4f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Before
            Text(
                text = "Before:",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = suggestion.before,
                style = MaterialTheme.typography.bodySmall.copy(
                    textDecoration = if (suggestion.accepted) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (suggestion.accepted) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFF44336).copy(alpha = 0.06f))
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // After
            Text(
                text = "After:",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = suggestion.after,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = if (suggestion.accepted) FontWeight.Medium else FontWeight.Normal
                ),
                color = if (suggestion.accepted) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF4CAF50).copy(alpha = 0.06f))
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Reason
            Text(
                text = suggestion.reason,
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ── Previews ──────────────────────────────────────────────────────
@Preview(showBackground = true)
@Composable
private fun SuggestionDiffRowPreview() {
    ResumeAITheme {
        SuggestionDiffRow(
            suggestion = Suggestion(
                section = "Experience",
                before = "worked on Android projects",
                after = "Spearheaded Android projects",
                reason = "Replace weak verb with stronger action verb.",
                accepted = false
            ),
            onToggle = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SuggestionDiffRowAcceptedPreview() {
    ResumeAITheme {
        SuggestionDiffRow(
            suggestion = Suggestion(
                section = "Experience",
                before = "worked on Android projects",
                after = "Spearheaded Android projects",
                reason = "Replace weak verb with stronger action verb.",
                accepted = true
            ),
            onToggle = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

