package com.example.resumeai.viewmodel

import androidx.lifecycle.ViewModel
import com.example.resumeai.data.mock.AtsAnalyzer
import com.example.resumeai.data.mock.ResumeEnhancer
import com.example.resumeai.domain.models.AnalysisResult
import com.example.resumeai.domain.models.EnhancedResult
import com.example.resumeai.domain.models.ProfileData
import com.example.resumeai.domain.models.ResumeData
import com.example.resumeai.domain.models.TargetRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Central ViewModel for the Resume AI flow.
 *
 * Holds all user-input state, analysis results, and enhancement results.
 * Uses [StateFlow] so Compose screens can collect reactively.
 *
 * ── Future integration ──
 * Inject a repository via constructor that delegates to a remote API
 * instead of [AtsAnalyzer] / [ResumeEnhancer].
 */
class ResumeViewModel : ViewModel() {

    // ── Resume input ────────────────────────────────────────────────
    private val _resumeData = MutableStateFlow(ResumeData())
    val resumeData: StateFlow<ResumeData> = _resumeData.asStateFlow()

    // ── Profile details ─────────────────────────────────────────────
    private val _profileData = MutableStateFlow(ProfileData())
    val profileData: StateFlow<ProfileData> = _profileData.asStateFlow()

    // ── Analysis results ────────────────────────────────────────────
    private val _analysisResult = MutableStateFlow(AnalysisResult())
    val analysisResult: StateFlow<AnalysisResult> = _analysisResult.asStateFlow()

    // ── Enhanced results ────────────────────────────────────────────
    private val _enhancedResult = MutableStateFlow(EnhancedResult())
    val enhancedResult: StateFlow<EnhancedResult> = _enhancedResult.asStateFlow()

    // ── Loading / error state ───────────────────────────────────────
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // ── Target role ─────────────────────────────────────────────────
    fun setTargetRole(role: TargetRole) {
        _resumeData.update { it.copy(targetRole = role) }
    }

    fun setResumeText(text: String) {
        _resumeData.update { it.copy(rawText = text) }
    }

    // ── Profile updates ─────────────────────────────────────────────
    fun setEducation(entries: List<String>) {
        _profileData.update { it.copy(educationEntries = entries) }
    }

    fun setCertifications(entries: List<String>) {
        _profileData.update { it.copy(certifications = entries) }
    }

    fun setSkills(entries: List<String>) {
        _profileData.update { it.copy(skills = entries) }
    }

    fun setOtherKnowledge(entries: List<String>) {
        _profileData.update { it.copy(otherKnowledge = entries) }
    }

    // ── Analysis ────────────────────────────────────────────────────
    /**
     * Runs the ATS analysis on the current resume + profile.
     *
     * Future: replace with `viewModelScope.launch { repo.analyze(...) }`
     */
    fun runAnalysis() {
        _isLoading.value = true
        // Mock: synchronous, but structured for future async
        val result = AtsAnalyzer.analyze(_resumeData.value, _profileData.value)
        _analysisResult.value = result
        _isLoading.value = false
    }

    // ── Enhancement ─────────────────────────────────────────────────
    /**
     * Generates enhancement suggestions.
     *
     * Future: replace with `viewModelScope.launch { repo.enhance(...) }`
     */
    fun runEnhancement() {
        _isLoading.value = true
        val result = ResumeEnhancer.enhance(
            _resumeData.value,
            _profileData.value,
            _analysisResult.value
        )
        _enhancedResult.value = result
        _isLoading.value = false
    }

    // ── Suggestion toggles ──────────────────────────────────────────
    fun toggleSuggestion(suggestionId: String) {
        _enhancedResult.update { current ->
            current.copy(
                suggestions = current.suggestions.map { s ->
                    if (s.id == suggestionId) s.copy(accepted = !s.accepted) else s
                }
            )
        }
    }

    fun acceptAllSuggestions() {
        _enhancedResult.update { current ->
            current.copy(suggestions = current.suggestions.map { it.copy(accepted = true) })
        }
    }

    fun rejectAllSuggestions() {
        _enhancedResult.update { current ->
            current.copy(suggestions = current.suggestions.map { it.copy(accepted = false) })
        }
    }

    /**
     * Builds the final resume text based on accepted suggestions.
     */
    fun buildFinalResume(): String {
        val enhanced = _enhancedResult.value
        return if (enhanced.suggestions.any { it.accepted }) {
            enhanced.enhancedResumeText
        } else {
            _resumeData.value.rawText
        }
    }

    // ── Validation helpers ──────────────────────────────────────────
    fun isResumeValid(): Boolean = _resumeData.value.rawText.isNotBlank()

    fun isProfileValid(): Boolean {
        val p = _profileData.value
        return p.skills.isNotEmpty() || p.educationEntries.isNotEmpty()
    }

    // ── Reset ───────────────────────────────────────────────────────
    fun resetAll() {
        _resumeData.value = ResumeData()
        _profileData.value = ProfileData()
        _analysisResult.value = AnalysisResult()
        _enhancedResult.value = EnhancedResult()
        _isLoading.value = false
    }
}

