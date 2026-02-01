/*
 * WelcomeScreen
 *
 * Initial entry screen for CaseConnect.
 * Introduces the application purpose and requires the user to acknowledge
 * the End-User License Agreement before continuing to authentication.
 *
 * This screen is intentionally UI-only and delegates navigation decisions
 * to the hosting Activity via a callback.
 */

package com.jared.caseconnect.ui.screens

import com.jared.caseconnect.R
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun WelcomeScreen(
    onContinue: () -> Unit
) {
    // Tracks whether the user has acknowledged the EULA before continuing
    var hasAcceptedTerms by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Application branding displayed at the top of the onboarding flow
        Image(
            painter = painterResource(id = R.drawable.gavel),
            contentDescription = "Legal symbol",
            modifier = Modifier
                .size(250.dp)
                .padding(top = 0.dp)
                .align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(0.dp))

        // Introductory text explaining the purpose of the application
        Text(
            text = "Welcome to",
            style = MaterialTheme.typography.headlineLarge
        )
        Text(
            text = "CaseConnect",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "This app allows you to easily and securely submit videos, pictures, and other types of media directly to your Law Enforcement Organization.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Tap below to view the End-User License Agreement:",
            style = MaterialTheme.typography.bodyLarge,
            /*fontWeight = FontWeight.Medium,*/
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Placeholder entry point for viewing the End-User License Agreement
        OutlinedButton(onClick = {}) {
            Text(text = "End-User License Agreement")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Requires explicit user acknowledgement before enabling navigation
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = hasAcceptedTerms,
                onCheckedChange = { hasAcceptedTerms = it }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "I agree to the terms and conditions",
                style = MaterialTheme.typography.bodyMedium
            )
        }


        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            // Cancel action is intentionally non-functional in this iteration
            OutlinedButton(onClick = {}) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            // Proceeds to authentication once terms have been accepted
            Button(
                onClick = onContinue,
                enabled = hasAcceptedTerms
            ) {
                Text(
                    text = "Continue",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Spacer(modifier = Modifier.weight(1f))

        // Persistent footer identifying application ownership
        Text(
            text = "© Copyright 2026 Nomad Dynamics LLC.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
        )
    }
}