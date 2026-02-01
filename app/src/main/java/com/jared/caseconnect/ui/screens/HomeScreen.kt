package com.jared.caseconnect.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jared.caseconnect.R

/**
 * HomeScreen
 *
 * Primary landing screen displayed after successful login.
 * Serves as the central hub for accessing evidence submission,
 * submission tracking, and department contact features.
 *
 * This screen is UI-only and delegates navigation actions
 * to the hosting navigation layer via callbacks.
 */
@Composable
fun HomeScreen(
    onSubmitMedia: () -> Unit,
    onMySubmissions: () -> Unit,
    onContactDept: () -> Unit
) {
    // Root layout providing consistent horizontal padding and vertical structure
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(32.dp))

        // Prominent application branding used to anchor the home experience
        Image(
            painter = painterResource(id = R.drawable.gavel),
            contentDescription = "Legal symbol",
            modifier = Modifier.size(250.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Application name displayed as the primary heading
        Text(
            text = "CaseConnect",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Brief instruction guiding the user toward available actions
        Text(
            text = "Choose an option to get started:",
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Entry point for starting a new evidence submission
        HomeActionButton(
            text = "Upload Evidence",
            iconRes = R.drawable.ic_upload,
            onClick = onSubmitMedia
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Provides access to previously submitted items for review
        HomeActionButton(
            text = "My Submissions",
            iconRes = R.drawable.ic_search,
            onClick = onMySubmissions
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Allows users to view department contact information and support options
        HomeActionButton(
            text = "Contact Department",
            iconRes = R.drawable.ic_contact,
            onClick = onContactDept
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Placeholder action reserved for future legal or policy information
        HomeActionButton(
            text = "Legal Info",
            iconRes = R.drawable.ic_gavel,
            onClick = { }
        )

        Spacer(modifier = Modifier.weight(1f))

        // Persistent footer identifying application ownership
        Text(
            text = "© Copyright 2026 Nomad Dynamics LLC.",
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        )
    }
}

/**
 * Reusable home screen action button.
 *
 * Provides a consistent visual style for primary actions on the
 * HomeScreen, including icon placement, sizing, and typography.
 */
@Composable
private fun HomeActionButton(
    text: String,
    iconRes: Int,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier
                    .padding(start = 16.dp)
                    .then(
                        if (iconRes == R.drawable.ic_gavel || iconRes == R.drawable.ic_contact) {
                            Modifier.height(40.dp)
                        } else {
                            Modifier.size(40.dp)
                        }
                    )
            )

            Text(
                text = text,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
