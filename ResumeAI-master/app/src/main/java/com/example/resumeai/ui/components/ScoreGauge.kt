package com.example.resumeai.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.resumeai.ui.theme.ResumeAITheme

/**
 * Circular score gauge that animates from 0 to the given [score].
 *
 * @param score     0–100 ATS score.
 * @param size      Diameter of the gauge.
 * @param label     Optional label shown below the score text.
 */
@Composable
fun ScoreGauge(
    score: Int,
    modifier: Modifier = Modifier,
    size: Dp = 160.dp,
    strokeWidth: Dp = 12.dp,
    label: String = "ATS Score"
) {
    val scoreColor = when {
        score >= 75 -> Color(0xFF4CAF50) // green
        score >= 50 -> Color(0xFFFFC107) // amber
        else -> Color(0xFFF44336)         // red
    }

    var targetProgress by remember { mutableFloatStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 1000),
        label = "scoreAnimation"
    )

    LaunchedEffect(score) {
        targetProgress = score / 100f
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.semantics {
            contentDescription = "$label: $score out of 100"
        }
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
            val trackColor = MaterialTheme.colorScheme.surfaceVariant

            Canvas(modifier = Modifier.size(size)) {
                val stroke = Stroke(
                    width = strokeWidth.toPx(),
                    cap = StrokeCap.Round
                )
                // Background track
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke
                )
                // Foreground arc
                drawArc(
                    color = scoreColor,
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    style = stroke
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${(animatedProgress * 100).toInt()}",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = scoreColor
                )
                Text(
                    text = "/100",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// ── Previews ──────────────────────────────────────────────────────
@Preview(showBackground = true)
@Composable
private fun ScoreGaugeHighPreview() {
    ResumeAITheme { ScoreGauge(score = 85) }
}

@Preview(showBackground = true)
@Composable
private fun ScoreGaugeMediumPreview() {
    ResumeAITheme { ScoreGauge(score = 55) }
}

@Preview(showBackground = true)
@Composable
private fun ScoreGaugeLowPreview() {
    ResumeAITheme { ScoreGauge(score = 25) }
}

