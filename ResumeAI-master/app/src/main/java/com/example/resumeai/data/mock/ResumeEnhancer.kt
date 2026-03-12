package com.example.resumeai.data.mock

import com.example.resumeai.domain.models.AnalysisResult
import com.example.resumeai.domain.models.EnhancedResult
import com.example.resumeai.domain.models.ProfileData
import com.example.resumeai.domain.models.ResumeData
import com.example.resumeai.domain.models.Suggestion

/**
 * Mock resume enhancer that produces deterministic suggestions.
 *
 * ── Future integration point ──
 * Replace the [enhance] body with a network call to an LLM/AI API:
 *   suspend fun enhance(resume: ResumeData, ...): EnhancedResult {
 *       return apiService.enhanceResume(resume.rawText, ...)
 *   }
 */
object ResumeEnhancer {

    // Weak verbs → strong action verbs mapping
    private val verbUpgrades = mapOf(
        "worked on" to "Spearheaded",
        "helped" to "Facilitated",
        "did" to "Executed",
        "made" to "Developed",
        "was responsible for" to "Led",
        "used" to "Leveraged",
        "managed" to "Orchestrated",
        "created" to "Architected",
        "wrote" to "Authored",
        "fixed" to "Resolved",
        "improved" to "Optimized",
        "built" to "Engineered",
        "set up" to "Established",
        "handled" to "Administered",
        "ran" to "Directed"
    )

    fun enhance(
        resume: ResumeData,
        profile: ProfileData,
        analysisResult: AnalysisResult
    ): EnhancedResult {
        val suggestions = mutableListOf<Suggestion>()
        var enhancedText = resume.rawText

        // ── 1. Upgrade weak verbs ──────────────────────────────────
        verbUpgrades.forEach { (weak, strong) ->
            if (enhancedText.contains(weak, ignoreCase = true)) {
                val before = extractSentence(enhancedText, weak)
                val after = before.replace(weak, strong, ignoreCase = true)
                suggestions.add(
                    Suggestion(
                        section = "Experience",
                        before = before,
                        after = after,
                        reason = "Replace weak verb \"$weak\" with stronger action verb \"$strong\"."
                    )
                )
                enhancedText = enhancedText.replace(weak, strong, ignoreCase = true)
            }
        }

        // ── 2. Inject missing keywords ─────────────────────────────
        val topMissing = analysisResult.missingKeywords.take(5)
        if (topMissing.isNotEmpty()) {
            val keywordLine = "\nKey Competencies: ${topMissing.joinToString(", ") { it.replaceFirstChar { c -> c.uppercase() } }}"
            suggestions.add(
                Suggestion(
                    section = "Summary",
                    before = "(no keyword summary present)",
                    after = keywordLine.trim(),
                    reason = "Add missing ATS keywords to improve match rate."
                )
            )
            // Insert after first line (name/title)
            val lines = enhancedText.lines().toMutableList()
            val insertIdx = if (lines.size > 1) 1 else lines.size
            lines.add(insertIdx, keywordLine)
            enhancedText = lines.joinToString("\n")
        }

        // ── 3. Add Skills section if missing ───────────────────────
        if (!enhancedText.contains("skills", ignoreCase = true) && profile.skills.isNotEmpty()) {
            val skillsSection = "\n\nSkills\n${profile.skills.joinToString(" • ")}"
            suggestions.add(
                Suggestion(
                    section = "Skills",
                    before = "(no Skills section found)",
                    after = skillsSection.trim(),
                    reason = "Add a dedicated Skills section using your profile data."
                )
            )
            enhancedText += skillsSection
        }

        // ── 4. Add Education section if missing ────────────────────
        if (!enhancedText.contains("education", ignoreCase = true) && profile.educationEntries.isNotEmpty()) {
            val educationSection = "\n\nEducation\n${profile.educationEntries.joinToString("\n")}"
            suggestions.add(
                Suggestion(
                    section = "Education",
                    before = "(no Education section found)",
                    after = educationSection.trim(),
                    reason = "Add an Education section from your profile."
                )
            )
            enhancedText += educationSection
        }

        // ── 5. Add Certifications if available ─────────────────────
        if (!enhancedText.contains("certification", ignoreCase = true) && profile.certifications.isNotEmpty()) {
            val certSection = "\n\nCertifications\n${profile.certifications.joinToString("\n")}"
            suggestions.add(
                Suggestion(
                    section = "Certifications",
                    before = "(no Certifications section found)",
                    after = certSection.trim(),
                    reason = "Add certifications to strengthen credibility."
                )
            )
            enhancedText += certSection
        }

        // ── 6. Flag long paragraphs ───────────────────────────────
        val paragraphs = resume.rawText.split("\n\n")
        paragraphs.forEachIndexed { index, para ->
            if (para.trim().length > 300) {
                val truncated = para.trim().take(80) + "…"
                suggestions.add(
                    Suggestion(
                        section = "Formatting",
                        before = truncated,
                        after = "• ${para.trim().take(40)}…\n• (break into bullet points)",
                        reason = "Paragraph ${index + 1} is too long. Use bullet points for readability."
                    )
                )
            }
        }

        return EnhancedResult(
            enhancedResumeText = enhancedText,
            suggestions = suggestions
        )
    }

    /**
     * Extracts the sentence containing the given phrase.
     */
    private fun extractSentence(text: String, phrase: String): String {
        val idx = text.indexOf(phrase, ignoreCase = true)
        if (idx == -1) return phrase
        val start = text.lastIndexOf('.', idx).let { if (it == -1) 0 else it + 1 }
        val end = text.indexOf('.', idx + phrase.length).let { if (it == -1) text.length else it + 1 }
        return text.substring(start, end.coerceAtMost(text.length)).trim()
    }
}

