/*
 * SubmissionViewModel
 *
 * Manages all state related to media selection, review, and submission.
 * This ViewModel is scoped to the navigation host so submission data
 * persists as users move between screens during a single app session.
 *
 * Persistence is intentionally in-memory only for this iteration, as
 * long-term storage and backend integration are outside the current
 * project scope.
 */
package com.jared.caseconnect.viewmodel

import android.net.Uri

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.lifecycle.ViewModel
import com.jared.caseconnect.ui.screens.MediaItem

// Represents a single media item included in a completed submission
data class SubmittedMedia(
    val uri: Uri,
    val name: String,
    val timestampMillis: Long
)

// Represents a completed submission containing one or more media items
data class SubmissionRecord(
    val id: String,
    val submittedAtMillis: Long,
    val status: String,
    val media: List<SubmittedMedia>,
    val notes: String
)

class SubmissionViewModel : ViewModel() {

    // All media items selected during the current submission flow
    val selectedMedia = mutableStateListOf<MediaItem>()

    // Subset of selected media chosen for final review on SubmitScreen
    val reviewMedia = mutableStateListOf<MediaItem>()

    // Tracks which submission is currently selected for detail viewing
    val selectedSubmissionId = mutableStateOf<String?>(null)

    fun selectSubmission(id: String) {
        selectedSubmissionId.value = id
    }

    fun selectedSubmission(): SubmissionRecord? {
        return submissions.find { it.id == selectedSubmissionId.value }
    }

    // Convenience flag used to enable or disable navigation controls
    val hasMediaSelected = mutableStateOf(false)

    // Identifiers of media items explicitly selected by the user
    val selectedItems = mutableStateListOf<String>()

    // Index of the media item currently being reviewed on SubmitScreen
    val currentMediaIndex = mutableIntStateOf(0)

    // Completed submissions stored in memory for the current app session
    val submissions = mutableStateListOf<SubmissionRecord>()

    // Notes entered by the user and applied to the submission as a whole
    val notes = mutableStateOf("")

    @Suppress("unused")
    fun currentMedia(): MediaItem? =
        reviewMedia.getOrNull(currentMediaIndex.value)

    fun isLastMedia(): Boolean =
        currentMediaIndex.value == reviewMedia.lastIndex

    // Prepares and orders media for final review based on user selections
    fun prepareReviewMedia() {
        reviewMedia.clear()
        reviewMedia.addAll(
            selectedMedia
                .filter { selectedItems.contains(it.name) }
                .sortedBy { it.timestampMillis }
        )
        resetMediaIndex()
    }

    fun goToNextMedia() {
        if (!isLastMedia()) {
            currentMediaIndex.value++
        }
    }

    fun resetMediaIndex() {
        currentMediaIndex.value = 0
    }

    fun toggleSelection(name: String, selected: Boolean) {
        if (selected) {
            if (!selectedItems.contains(name)) selectedItems.add(name)
        } else {
            selectedItems.remove(name)
        }
    }

    fun hasSelections(): Boolean = selectedItems.isNotEmpty()

    fun addSelectedMedia(items: List<MediaItem>) {
        selectedMedia.addAll(items)
        hasMediaSelected.value = selectedMedia.isNotEmpty()
        selectedItems.clear()
        resetMediaIndex()
    }

    fun clearMedia() {
        reviewMedia.clear()
        selectedMedia.clear()
        selectedItems.clear()
        hasMediaSelected.value = false
        currentMediaIndex.value = 0
    }

    // Finalizes the submission and records it in the in-memory list
    fun submitCurrentSubmission() {
        if (reviewMedia.isEmpty()) return

        val submittedAt = System.currentTimeMillis()

        val submittedMedia = reviewMedia.map {
            SubmittedMedia(
                uri = it.uri,
                name = it.name,
                timestampMillis = it.timestampMillis
            )
        }

        submissions.add(
            SubmissionRecord(
                id = "SUB-${submissions.size + 1}",
                submittedAtMillis = submittedAt,
                status = "Pending Review",
                media = submittedMedia,
                notes = notes.value
            )
        )

        notes.value = ""
        clearMedia()
    }
}