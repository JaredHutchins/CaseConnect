/*
 * ContactDeptScreen
 *
 * Provides contact information for the selected department, including
 * phone, email, address, and website details. This screen allows users
 * to quickly access support or follow-up resources outside the app.
 *
 * All actions are informational only in this iteration and are intended
 * to open external applications when implemented in a future version.
 */
package com.jared.caseconnect.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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

// Displays department contact options and provides a return path to Home
@Composable
fun ContactDeptScreen(
    onBack: () -> Unit = {}
) {
    // Uses a scaffold to maintain consistent footer navigation across screens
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
                    // Returns the user to the Home screen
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
        // Scrollable container holding department information and contact options
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(32.dp))

            // Reuses application branding for visual consistency
            Image(
                painter = painterResource(id = R.drawable.gavel),
                contentDescription = "CaseConnect Logo",
                modifier = Modifier
                    .size(200.dp)
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Displays the name of the selected department
            Text(
                text = "Starbase Police\nDepartment",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Informs the user how contact options should be used
            Text(
                text = "Choose an option to open in your preferred app:",
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Displays a single contact method in a consistent card layout
            ContactOptionCard(
                title = "Non-Emergency Line",
                subtitle = "(123) 456-7890"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Displays a single contact method in a consistent card layout
            ContactOptionCard(
                title = "Evidence Custodian",
                subtitle = "evidence@starbasepd.gov"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Displays a single contact method in a consistent card layout
            ContactOptionCard(
                title = "Address:",
                subtitle = "100 Launch Complex Drive,\nStarbase, TX 78520"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Displays a single contact method in a consistent card layout
            ContactOptionCard(
                title = "Website:",
                subtitle = "https://www.starbasepd.gov"
            )
        }
    }
}

// Reusable card component for displaying department contact information
@Composable
private fun ContactOptionCard(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                RoundedCornerShape(12.dp)
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
    }
}
