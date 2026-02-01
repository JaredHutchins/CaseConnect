/*
 * MediaSelectionScreen
 *
 * Allows users to select one or more existing media files from their device
 * for submission. This screen is responsible only for presenting selectable
 * media and collecting metadata needed for later review.
 *
 * No submission or persistence logic occurs here. All state is delegated
 * to SubmissionViewModel so selections remain consistent as users navigate
 * forward and backward through the submission flow.
 */
package com.jared.caseconnect.ui.screens

import android.provider.OpenableColumns
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.exifinterface.media.ExifInterface

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import android.content.Intent

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.jared.caseconnect.R
import com.jared.caseconnect.viewmodel.SubmissionViewModel

// Represents a single user-selected media file and its extracted metadata
data class MediaItem(
    val name: String,
    val uri: Uri,
    val timestampMillis: Long,
    val latitude: Double?,
    val longitude: Double?
)

// Resolves display name, timestamp, and optional location metadata for a selected media URI
private fun resolveMediaItem(
    uri: Uri,
    contentResolver: android.content.ContentResolver
): MediaItem {
    var name = "media"
    var timestampMillis = System.currentTimeMillis()
    var latitude: Double? = null
    var longitude: Double? = null

    // Attempts to resolve a human-readable filename from the content provider
    contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (cursor.moveToFirst() && nameIndex != -1) {
            name = cursor.getString(nameIndex)
        }
    }

    // Attempts to extract timestamp and location metadata when available
    try {
        contentResolver.openInputStream(uri)?.use { inputStream ->
            val exif = ExifInterface(inputStream)

            // Timestamp
            exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)?.let { exifDate ->
                val exifFormat = SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US)
                exifFormat.parse(exifDate)?.let {
                    timestampMillis = it.time
                }
            }

            // Location (FloatArray is the only supported API here)
            @Suppress("DEPRECATION")
            run {
                val latLong = FloatArray(2)
                if (exif.getLatLong(latLong)) {
                    latitude = latLong[0].toDouble()
                    longitude = latLong[1].toDouble()
                }
            }
        }
    } catch (_: Exception) {
        // Falls back to defaults if metadata cannot be read
    }

    return MediaItem(
        name = name,
        uri = uri,
        timestampMillis = timestampMillis,
        latitude = latitude,
        longitude = longitude
    )
}

/*
 * MediaSelectionScreen
 *
 * Allows users to select media from their device to submit as evidence.
 * Initially displays "No media selected" with only Back and Choose Media buttons visible.
 * After selecting media, the table populates and Remove/Next buttons appear.
 */
// Presents media selection UI and delegates state management to the ViewModel
@Composable
fun MediaSelectionScreen(
    viewModel: SubmissionViewModel,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val context = LocalContext.current

    // Launches the system document picker to allow multi-selection of media files
    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val resolver = context.contentResolver
            val items = uris.map { uri ->
                resolveMediaItem(uri, resolver)
            }
            viewModel.addSelectedMedia(items)
        }
    }

    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 100.dp)
            ) {
                // Logo at the top
                Spacer(modifier = Modifier.height(32.dp))
                Image(
                    painter = painterResource(id = R.drawable.gavel),
                    contentDescription = "CaseConnect Logo",
                    modifier = Modifier.size(250.dp).align(Alignment.CenterHorizontally)
                )

                // Title and instruction moved closer to logo
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Select Media",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Choose media from your device",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Opens the system picker for images and videos stored on the device
                Button(
                    onClick = {
                        mediaPickerLauncher.launch(arrayOf("image/*", "video/*"))
                    },
                    modifier = Modifier
                        .height(56.dp)
                        .widthIn(min = 200.dp)
                        .align(Alignment.CenterHorizontally),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Choose Media",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    // Displayed when no media has been selected yet
                    if (viewModel.selectedMedia.isEmpty()) {
                        Text(
                            text = "No media selected",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp)
                        )
                    } else {
                        // Displays all selected media along with selection controls and metadata
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            viewModel.selectedMedia.forEach { media ->
                                val formatter = remember {
                                    SimpleDateFormat("MM/dd/yyyy hh:mm a", Locale.US)
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            width = 1.dp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                                        )
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Allows the user to include or exclude media from the final review step
                                    Checkbox(
                                        checked = viewModel.selectedItems.contains(media.name),
                                        onCheckedChange = { checked ->
                                            viewModel.toggleSelection(media.name, checked)
                                        },
                                        modifier = Modifier.padding(start = 8.dp)
                                    )

                                    // Opens the selected media in an external viewer for preview
                                    IconButton(
                                        onClick = {
                                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(media.uri, "*/*")
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(intent)
                                        },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = android.R.drawable.ic_media_play),
                                            contentDescription = "Preview ${media.name}"
                                        )
                                    }

                                    // Displays the media timestamp extracted from metadata when available
                                    Text(
                                        text = formatter.format(Date(media.timestampMillis)),
                                        fontSize = 16.sp,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Footer pinned at bottom
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Back button always visible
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

                    // Remove and Next buttons only if media selected
                    if (viewModel.hasSelections()) {
                        // Clears all currently selected media items
                        OutlinedButton(
                            onClick = { viewModel.clearMedia() },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Remove",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        // Prepares selected media for review and advances to the Submit screen
                        Button(
                            onClick = {
                                viewModel.prepareReviewMedia()
                                onNext()
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Next",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(8.dp))
                        Spacer(modifier = Modifier.width(8.dp))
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
    }
}
