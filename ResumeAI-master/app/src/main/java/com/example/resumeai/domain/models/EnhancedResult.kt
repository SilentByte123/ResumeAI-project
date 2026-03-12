package com.example.resumeai.domain.models

/**
 * Result produced by the resume enhancer.
 *
 * @property enhancedResumeText Full enhanced resume text.
 * @property suggestions        Individual suggestions the user can accept/reject.
 */
data class EnhancedResult(
    val enhancedResumeText: String = "",
    val suggestions: List<Suggestion> = emptyList()
)

