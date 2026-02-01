package com.jared.caseconnect.ui.screens

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import android.content.Intent
import androidx.compose.ui.platform.LocalContext

/*
 * SubmitScreen
 *
 * Final review step in the submission flow.
 * Allows the user to preview selected media, review extracted metadata,
 * and enter optional notes that apply to the submission as a whole.
 *
 * Media items are reviewed sequentially when multiple items are selected.
 * The submission is finalized only after the last item is reviewed.
 */
@Composable
fun SubmitScreen(
    viewModel: SubmissionViewModel,
    onBack: () -> Unit,
    onSubmit: () -> Unit
) {
    // Resets the media index when entering the review flow
    LaunchedEffect(Unit) {
        viewModel.resetMediaIndex()
    }

    val context = LocalContext.current

    // Media selected for final review, ordered for sequential navigation
    val sortedMedia = remember(viewModel.reviewMedia) {
        viewModel.reviewMedia
    }

    // Media item currently being reviewed
    val currentMedia = sortedMedia.getOrNull(viewModel.currentMediaIndex.intValue)

    // Formats the media capture date for display
    val dateFormatter = remember {
        SimpleDateFormat("MM/dd/yyyy", Locale.US)
    }

    // Formats the media capture time using a 12-hour clock
    val timeFormatter = remember {
        SimpleDateFormat("hh:mm a", Locale.US)
    }


    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // Logo
            Image(
                painter = painterResource(id = R.drawable.gavel),
                contentDescription = "CaseConnect Logo",
                modifier = Modifier.size(250.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Instruction text
            Text(
                text = "Tap to preview. Add details below:",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tap-to-preview placeholder that opens the media in an external viewer
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                    .clickable(enabled = currentMedia != null) {
                        currentMedia?.let { media ->
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(media.uri, "*/*")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(intent)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = android.R.drawable.ic_media_play),
                    contentDescription = "Preview media",
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Displays metadata extracted from the currently reviewed media item
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                TableRow(
                    label = "Date:",
                    value = currentMedia?.let {
                        dateFormatter.format(Date(it.timestampMillis))
                    } ?: "—"
                )

                TableRow(
                    label = "Start Time:",
                    value = currentMedia?.let {
                        timeFormatter.format(Date(it.timestampMillis))
                    } ?: "—"
                )

                TableRow(
                    label = "Location:",
                    value = "N/A"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Notes entered here apply to the entire submission, not individual media items
            BasicTextField(
                value = viewModel.notes.value,
                onValueChange = { viewModel.notes.value = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                    .padding(8.dp),
                decorationBox = { inner ->
                    if (viewModel.notes.value.isEmpty()) Text("Notes...", color = Color.Gray)
                    inner()
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            // Footer buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Returns to media selection and clears review-specific state
                OutlinedButton(
                    onClick = {
                        viewModel.reviewMedia.clear()
                        viewModel.selectedItems.clear()
                        viewModel.resetMediaIndex()
                        onBack()
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Back")
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Advances through media or finalizes the submission on the last item
                Button(
                    onClick = {
                        if (sortedMedia.size <= 1 || viewModel.isLastMedia()) {
                            viewModel.submitCurrentSubmission()
                            onSubmit()
                        } else {
                            viewModel.goToNextMedia()
                        }
                    },
                    enabled = viewModel.notes.value.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        if (sortedMedia.size <= 1 || viewModel.isLastMedia()) "Submit" else "Next"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Persistent footer identifying application ownership
            Text(
                text = "© Copyright 2026 Nomad Dynamics LLC.",
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    }
}

// Reusable row for displaying labeled metadata values
@Composable
private fun TableRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.width(100.dp)
        )
        Text(
            text = value,
            fontSize = 16.sp,
            modifier = Modifier.weight(1f)
        )
    }
}
