package com.example.resumeai.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.resumeai.ui.theme.ResumeAITheme

enum class FeedbackType(val icon: ImageVector, val tint: Color) {
    SUCCESS(Icons.Filled.CheckCircle, Color(0xFF4CAF50)),
    WARNING(Icons.Filled.Warning, Color(0xFFFFC107)),
    ERROR(Icons.Filled.Error, Color(0xFFF44336)),
    INFO(Icons.Filled.Info, Color(0xFF2196F3))
}

/**
 * A card displaying a single feedback item with icon + text.
 */
@Composable
fun FeedbackCard(
    message: String,
    type: FeedbackType = FeedbackType.INFO,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "${type.name} feedback: $message" },
        colors = CardDefaults.cardColors(
            containerColor = type.tint.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = type.icon,
                contentDescription = null,
                tint = type.tint,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// ── Previews ──────────────────────────────────────────────────────
@Preview(showBackground = true)
@Composable
private fun FeedbackCardErrorPreview() {
    ResumeAITheme {
        Column(modifier = Modifier.padding(16.dp)) {
            FeedbackCard("Missing \"Education\" section.", FeedbackType.ERROR)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FeedbackCardSuccessPreview() {
    ResumeAITheme {
        Column(modifier = Modifier.padding(16.dp)) {
            FeedbackCard("Great use of action verbs!", FeedbackType.SUCCESS)
        }
    }
}

