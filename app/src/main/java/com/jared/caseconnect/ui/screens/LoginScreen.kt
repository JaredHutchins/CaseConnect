package com.jared.caseconnect.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.jared.caseconnect.R

/*
 * LoginScreen
 *
 * Authentication entry point for CaseConnect.
 * Presents credential fields and basic session options before allowing
 * access to the core application features.
 *
 * Authentication is intentionally stubbed for this iteration. The screen
 * exists to enforce the designed navigation flow and UI separation rather
 * than perform real credential validation.
 */
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit
) {

    // Holds the user-entered email address for this session
    var email by remember { mutableStateOf("") }
    // Holds the user-entered password for this session
    var password by remember { mutableStateOf("") }
    // Tracks whether the user has opted into a remembered session
    var rememberMe by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(32.dp))

        // Reuses the CaseConnect logo to maintain consistent branding across entry screens
        Image(
            painter = painterResource(id = R.drawable.gavel),
            contentDescription = "CaseConnect Logo",
            modifier = Modifier.size(250.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Log in to",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Normal
        )

        Text(
            text = "CaseConnect",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Email:",
            modifier = Modifier.fillMaxWidth()
        )

        // Email input field with appropriate keyboard configuration
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Password:",
            modifier = Modifier.fillMaxWidth()
        )

        // Password input field with visual transformation applied
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Optional session preference retained only for UI completeness
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = rememberMe,
                onCheckedChange = { rememberMe = it }
            )
            Text(text = "Remember Me")
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            horizontalArrangement = Arrangement.Center
        ) {
            // Account creation is not implemented in this iteration
            OutlinedButton(
                onClick = { /* create account */ },
                modifier = Modifier.padding(end = 16.dp)
            ) {
                Text("Create Account")
            }
            // Proceeds to the Home screen without credential validation
            Button(
                onClick = onLoginSuccess
            ) {
                Text("Login")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Placeholder affordance for future password recovery support
        Text(
            text = "Forgot Password",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.weight(1f))

        // Persistent footer identifying application ownership
        Text(
            text = "© Copyright 2026 Nomad Dynamics LLC.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
