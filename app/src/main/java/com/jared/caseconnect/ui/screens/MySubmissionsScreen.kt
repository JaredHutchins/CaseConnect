/*
 * MySubmissionsScreen
 *
 * Displays a list of submissions created during the current app session.
 * Each row represents a completed submission and provides high-level
 * status information along with access to detailed submission data.
 *
 * This screen is read-only and delegates navigation and state management
 * to the shared SubmissionViewModel.
 */
package com.jared.caseconnect.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jared.caseconnect.R
import com.jared.caseconnect.viewmodel.SubmissionViewModel

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MySubmissionsScreen(
    viewModel: SubmissionViewModel,
    onBack: () -> Unit,
    onOpenSubmission: () -> Unit
) {

    // Provides a consistent layout with a pinned footer for navigation
    Scaffold(
        // Footer pinned at the bottom with Back and Legend buttons aligned left and right
        bottomBar = {
            // Footer containing navigation controls and application ownership text
            Column(
                modifier = Modifier.navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Returns the user to the Home screen
                    // Back button on the left side
                    OutlinedButton(
                        onClick = onBack,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                    ) {
                        Text("Back")
                    }
                }
                // Copyright text centered below buttons
                Text(
                    text = "© Copyright 2026 Nomad Dynamics LLC.",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            // Reuses application branding for visual consistency across screens
            // Gavel image at the top, centered horizontally, sized
            Image(
                painter = painterResource(id = R.drawable.gavel),
                contentDescription = "Gavel Logo",
                modifier = Modifier
                    .size(250.dp)
                    .align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(8.dp))
            // Title above instruction
            Text(
                text = "My Submissions",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(4.dp))
            // Explains how to access submission details from the list
            // Instruction text styled as secondary text, centered
            Text(
                text = "Tap on media thumbnail for more details and submission date:",
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally),
                textAlign = TextAlign.Center
            )

            // Table container: header + list in a Box with fillMaxWidth and weight(1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header row defining the submission list columns
                    // Header row for the table columns
                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Status",
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Preview",
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Date/Time",
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    HorizontalDivider()
                    // Scrollable list of submissions created during this session
                    // Scrollable list of submissions with three columns: status dot, preview icon, and timestamp
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(viewModel.submissions) { submission ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Visual indicator representing the current review status of a submission
                                // Colored status dot column centered
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .background(
                                                color = when (submission.status) {
                                                    "Pending Review" -> Color.Yellow
                                                    "Approved" -> Color.Green
                                                    "Rejected" -> Color.Red
                                                    else -> Color.Gray
                                                },
                                                shape = CircleShape
                                            )
                                    )
                                }

                                // Opens the detailed view for the selected submission
                                // Preview icon button column
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    IconButton(
                                        onClick = {
                                            viewModel.selectSubmission(submission.id)
                                            onOpenSubmission()
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = "Preview"
                                        )
                                    }
                                }

                                // Formats the submission timestamp for display
                                // Submission timestamp column centered
                                val formatter = remember {
                                    SimpleDateFormat("MM/dd/yyyy hh:mm a", Locale.getDefault())
                                }

                                Text(
                                    text = formatter.format(Date(submission.submittedAtMillis)),
                                    fontSize = 16.sp,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center
                                )
                            }
                            // Divider separating individual submission entries
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}
