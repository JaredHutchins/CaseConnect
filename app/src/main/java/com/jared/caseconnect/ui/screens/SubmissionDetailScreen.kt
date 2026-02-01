/*
 * SubmissionDetailScreen
 *
 * Displays detailed information for a single completed submission.
 * This includes submission metadata, a list of submitted media items,
 * and any notes entered during the submission review step.
 *
 * The screen is read-only and reflects persisted submission data
 * managed by SubmissionViewModel.
 */
package com.jared.caseconnect.ui.screens

import androidx.compose.runtime.remember
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import com.jared.caseconnect.viewmodel.SubmissionViewModel

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jared.caseconnect.R

// Renders detailed submission information selected from MySubmissionsScreen
@Composable
fun SubmissionDetailScreen(
    viewModel: SubmissionViewModel,
    onBack: () -> Unit = {}
) {
    // Provides a consistent layout with a pinned footer for navigation
    Scaffold(
        bottomBar = {
            // Footer containing back navigation and application ownership text
            Column(
                modifier = Modifier.navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Returns the user to the previous screen in the navigation flow
                    OutlinedButton(
                        onClick = { onBack() },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Back",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "© Copyright 2026 Nomad Dynamics LLC.",
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    ) { paddingValues ->
        // Scrollable container for submission metadata, media list, and notes
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {

            Spacer(modifier = Modifier.height(32.dp))

            // Reuses application branding for visual continuity
            Image(
                painter = painterResource(id = R.drawable.gavel),
                contentDescription = "CaseConnect Logo",
                modifier = Modifier
                    .size(200.dp)
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Informs the user that media items can be previewed externally
            Text(
                text = "Tap to preview. See details below:",
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // (Preview box removed)

            Spacer(modifier = Modifier.height(24.dp))

            // Retrieves the currently selected submission from the shared ViewModel
            val submission = viewModel.selectedSubmission()

            if (submission != null) {
                // Formats submission and media timestamps for display
                val dateFormatter = remember {
                    SimpleDateFormat("MM/dd/yyyy hh:mm a", Locale.getDefault())
                }

                // Displays high-level submission metadata followed by submitted media items
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                        )
                ) {

                    MetadataRow(
                        label = "Submitted:",
                        value = dateFormatter.format(Date(submission.submittedAtMillis))
                    )
                    HorizontalDivider()

                    MetadataRow(
                        label = "Status:",
                        value = submission.status
                    )

                    HorizontalDivider()

                    // Lists all media items included in this submission
                    submission.media.forEachIndexed { index, media ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            // Placeholder affordance for previewing the media in an external viewer
                            IconButton(onClick = { /* preview media */ }) {
                                Icon(
                                    painter = painterResource(id = android.R.drawable.ic_media_play),
                                    contentDescription = "Preview media ${index + 1}"
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = media.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = dateFormatter.format(Date(media.timestampMillis)),
                                    fontSize = 13.sp
                                )
                            }
                        }

                        if (index < submission.media.lastIndex) {
                            HorizontalDivider()
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section header for submission-level notes
            Text(
                text = "Notes:",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Scrollable container displaying notes associated with the submission
            val notesScrollState = rememberScrollState()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 200.dp)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                    )
                    .padding(12.dp)
                    .verticalScroll(notesScrollState)
            ) {
                Text(
                    text = viewModel.selectedSubmission()?.notes
                        ?: "No additional notes were provided for this submission.",
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// Reusable row component for displaying labeled metadata values
@Composable
private fun MetadataRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            fontSize = 14.sp
        )
    }
}
