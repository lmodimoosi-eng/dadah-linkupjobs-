package com.example.ai

import android.util.Log
import com.example.data.Listing
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "AiCvRepository"

sealed interface AiCvUiState {
    data object Idle : AiCvUiState
    data object Loading : AiCvUiState
    data class Streaming(val text: String) : AiCvUiState
    data class Success(val text: String) : AiCvUiState
    data class Error(val message: String) : AiCvUiState
}

class AiCvRepository {

    private val model by lazy {
        Firebase.ai.generativeModel("gemini-3.8-flash")
    }

    fun generateCvAndCoverLetterStream(
        listing: Listing,
        applicantName: String,
        applicantPhone: String,
        applicantLocation: String,
        extraSkills: String
    ): Flow<AiCvUiState> = flow {
        emit(AiCvUiState.Loading)

        val prompt = buildString {
            appendLine("You are an expert career advisor in Botswana.")
            appendLine("Write a concise, professional, ready-to-send CV summary and tailored Cover Letter for this job post on DADAH LinkupJobs:")
            appendLine()
            appendLine("JOB POST DETAILS:")
            appendLine("- Title: ${listing.title}")
            appendLine("- Type: ${listing.statusBadgeEnum.displayLabel}")
            appendLine("- Location: ${listing.town}, Botswana")
            if (listing.priceText.isNotBlank()) {
                appendLine("- Salary / Rate: ${listing.priceText}")
            }
            appendLine("- Description: ${listing.description}")
            appendLine()
            appendLine("APPLICANT DETAILS:")
            appendLine("- Name: ${applicantName.ifBlank { "Job Seeker" }}")
            appendLine("- Phone / WhatsApp: ${applicantPhone.ifBlank { "Available on request" }}")
            appendLine("- Location: ${applicantLocation.ifBlank { "Botswana" }}")
            if (extraSkills.isNotBlank()) {
                appendLine("- Skills / Experience: $extraSkills")
            }
            appendLine()
            appendLine("Format cleanly with two clear sections:")
            appendLine("1. CV SUMMARY (Contact, Profile, Key Skills, Experience/Qualifications)")
            appendLine("2. COVER LETTER (Addressed professionally, referencing the role and location)")
        }

        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                model.generateContentStream(prompt).collect { chunk ->
                    val chunkText = chunk.text.orEmpty()
                    if (chunkText.isNotEmpty()) {
                        accumulated.append(chunkText)
                        emit(AiCvUiState.Streaming(accumulated.toString()))
                    }
                }
            }
            if (accumulated.isNotBlank()) {
                emit(AiCvUiState.Success(accumulated.toString()))
            } else {
                emit(AiCvUiState.Error("Gemini returned an empty response. Please try again."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI CV generation timed out", e)
            emit(AiCvUiState.Error("Request timed out after 60 seconds. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI CV generation failed", e)
            emit(AiCvUiState.Error(e.localizedMessage ?: "Failed to generate CV & Cover Letter."))
        }
    }
}
