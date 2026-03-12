package com.example.resumeai.data.mock

import com.example.resumeai.domain.models.AnalysisResult
import com.example.resumeai.domain.models.ProfileData
import com.example.resumeai.domain.models.ResumeData

/**
 * Mock ATS analyzer that scores a resume using deterministic heuristics.
 *
 * ── Future integration point ──
 * Replace the [analyze] body with a network call to a real ATS-scoring API:
 *   suspend fun analyze(resume: ResumeData, profile: ProfileData): AnalysisResult {
 *       return apiService.analyzeResume(resume.rawText, resume.targetRole.name)
 *   }
 */
object AtsAnalyzer {

    private val requiredSections = listOf("education", "experience", "skills", "summary", "projects")

    fun analyze(resume: ResumeData, profile: ProfileData): AnalysisResult {
        val text = resume.rawText.lowercase()
        val role = resume.targetRole

        // ── Keyword matching ────────────────────────────────────────
        val foundKeywords = role.keywords.filter { keyword ->
            text.contains(keyword.lowercase())
        }
        val missingKeywords = role.keywords - foundKeywords.toSet()

        // ── Section detection ───────────────────────────────────────
        val detectedSections = requiredSections.filter { text.contains(it) }
        val missingSections = requiredSections - detectedSections.toSet()

        // ── Formatting issues ───────────────────────────────────────
        val formattingIssues = mutableListOf<String>()

        // Check for overly long paragraphs (>300 chars without a newline)
        val paragraphs = resume.rawText.split("\n\n")
        val longParagraphs = paragraphs.count { it.trim().length > 300 }
        if (longParagraphs > 0) {
            formattingIssues.add("$longParagraphs paragraph(s) exceed 300 characters – consider using bullet points.")
        }

        // Check for missing sections
        missingSections.forEach { section ->
            formattingIssues.add("Missing \"${section.replaceFirstChar { it.uppercase() }}\" section.")
        }

        // Check resume length
        val wordCount = resume.rawText.split("\\s+".toRegex()).size
        if (wordCount < 100) {
            formattingIssues.add("Resume appears too short ($wordCount words). Aim for 300–700 words.")
        } else if (wordCount > 1000) {
            formattingIssues.add("Resume may be too long ($wordCount words). Aim for 300–700 words.")
        }

        // Check if profile data is leveraged
        if (profile.skills.isEmpty()) {
            formattingIssues.add("No skills supplied in profile – consider adding relevant skills.")
        }
        if (profile.educationEntries.isEmpty()) {
            formattingIssues.add("No education entries supplied in profile.")
        }

        // ── Score computation ───────────────────────────────────────
        val keywordRatio = if (role.keywords.isNotEmpty())
            foundKeywords.size.toFloat() / role.keywords.size else 0f
        val sectionRatio = detectedSections.size.toFloat() / requiredSections.size
        val formatPenalty = (formattingIssues.size * 3).coerceAtMost(20)

        val rawScore = ((keywordRatio * 55) + (sectionRatio * 35) - formatPenalty).toInt()
        val atsScore = rawScore.coerceIn(0, 100)

        // ── Per-section scores ──────────────────────────────────────
        val sectionScores = mutableMapOf<String, Int>()
        requiredSections.forEach { section ->
            val present = text.contains(section)
            // Simple heuristic: if the section exists, award points based on keyword density in it
            val sectionText = extractSection(text, section)
            val sectionKeywordCount = role.keywords.count { sectionText.contains(it.lowercase()) }
            val score = if (present) {
                (40 + (sectionKeywordCount * 10)).coerceAtMost(100)
            } else 0
            sectionScores[section.replaceFirstChar { it.uppercase() }] = score
        }

        return AnalysisResult(
            atsScore = atsScore,
            missingKeywords = missingKeywords,
            foundKeywords = foundKeywords,
            formattingIssues = formattingIssues,
            sectionScores = sectionScores
        )
    }

    /**
     * Naive section extraction: finds text between "section:" and the next known section header.
     */
    private fun extractSection(fullText: String, sectionName: String): String {
        val start = fullText.indexOf(sectionName)
        if (start == -1) return ""
        val afterStart = start + sectionName.length
        // find next section
        val nextSectionStart = requiredSections
            .filter { it != sectionName }
            .mapNotNull { sec ->
                val idx = fullText.indexOf(sec, afterStart)
                if (idx == -1) null else idx
            }
            .minOrNull() ?: fullText.length
        return fullText.substring(afterStart, nextSectionStart)
    }
}

