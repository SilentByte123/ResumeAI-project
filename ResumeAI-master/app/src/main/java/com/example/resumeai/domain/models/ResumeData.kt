package com.example.resumeai.domain.models

/**
 * Holds the raw resume text that the user pastes or imports.
 */
data class ResumeData(
    val rawText: String = "",
    val targetRole: TargetRole = TargetRole.ANDROID_DEVELOPER
)

