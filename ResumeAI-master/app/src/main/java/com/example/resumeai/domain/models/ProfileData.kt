package com.example.resumeai.domain.models

/**
 * User-supplied profile information used to enrich the resume.
 */
data class ProfileData(
    val educationEntries: List<String> = emptyList(),
    val certifications: List<String> = emptyList(),
    val skills: List<String> = emptyList(),
    val otherKnowledge: List<String> = emptyList()
)

