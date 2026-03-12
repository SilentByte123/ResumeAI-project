package com.example.resumeai.domain.models

/**
 * Result of the ATS analysis.
 *
 * @property atsScore       Overall ATS compatibility score (0–100).
 * @property missingKeywords Keywords from the target role that are absent.
 * @property foundKeywords   Keywords that were found in the resume.
 * @property formattingIssues Human-readable formatting issues detected.
 * @property sectionScores   Per-section scores (e.g. "Experience" -> 80).
 */
data class AnalysisResult(
    val atsScore: Int = 0,
    val missingKeywords: List<String> = emptyList(),
    val foundKeywords: List<String> = emptyList(),
    val formattingIssues: List<String> = emptyList(),
    val sectionScores: Map<String, Int> = emptyMap()
)

