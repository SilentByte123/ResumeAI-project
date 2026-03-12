package com.example.resumeai.domain.models

import java.util.UUID

/**
 * A single enhancement suggestion for a specific resume section.
 *
 * @property id       Unique identifier.
 * @property section  Which resume section this applies to (e.g. "Experience").
 * @property before   Original text snippet.
 * @property after    Enhanced text snippet.
 * @property reason   Why the change was suggested.
 * @property accepted Whether the user has accepted this suggestion.
 */
data class Suggestion(
    val id: String = UUID.randomUUID().toString(),
    val section: String,
    val before: String,
    val after: String,
    val reason: String,
    val accepted: Boolean = false
)

