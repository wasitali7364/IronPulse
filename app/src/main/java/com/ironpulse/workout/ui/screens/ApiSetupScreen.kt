package com.ironpulse.workout.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.ironpulse.workout.data.ApiKeyRepository
import com.ironpulse.workout.ui.theme.IronColors

@Composable
fun ApiSetupScreen(
    currentKey: String,
    currentModel: String,
    onSaveKey: (String, String) -> Unit,
    onClearKey: () -> Unit,
    onBack: () -> Unit
) {
    var keyInput by remember(currentKey) { mutableStateOf(currentKey) }
    var modelInput by remember(currentModel) { mutableStateOf(currentModel) }
    var showKey by remember { mutableStateOf(false) }
    var savedBanner by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IronColors.Obsidian)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = IronColors.CrispWhite
                )
            }
            Text(
                text = "GEMINI API SETUP",
                style = MaterialTheme.typography.labelLarge,
                color = IronColors.VoltLime
            )
        }

        Surface(
            color = IronColors.Graphite,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, IronColors.Hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Key,
                        contentDescription = null,
                        tint = IronColors.VoltLime
                    )
                    Text(
                        text = "Connect Your Gemini Key",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                Text(
                    text = "Paste your Google AI Studio Gemini API key below. It is stored locally on your device and used directly when generating personalized workout plans.",
                    style = MaterialTheme.typography.bodyMedium
                )

                OutlinedTextField(
                    value = keyInput,
                    onValueChange = {
                        keyInput = it
                        savedBanner = false
                    },
                    label = { Text("Gemini API Key") },
                    placeholder = { Text("AIza...", color = IronColors.SteelGray) },
                    singleLine = true,
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(
                                imageVector = if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Toggle key visibility",
                                tint = IronColors.SteelGray
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IronColors.VoltLime,
                        unfocusedBorderColor = IronColors.Hairline,
                        focusedLabelColor = IronColors.VoltLime,
                        unfocusedLabelColor = IronColors.SteelGray,
                        focusedTextColor = IronColors.CrispWhite,
                        unfocusedTextColor = IronColors.CrispWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = modelInput,
                    onValueChange = {
                        modelInput = it
                        savedBanner = false
                    },
                    label = { Text("Model ID") },
                    placeholder = { Text(ApiKeyRepository.DEFAULT_MODEL, color = IronColors.SteelGray) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IronColors.VoltLime,
                        unfocusedBorderColor = IronColors.Hairline,
                        focusedLabelColor = IronColors.VoltLime,
                        unfocusedLabelColor = IronColors.SteelGray,
                        focusedTextColor = IronColors.CrispWhite,
                        unfocusedTextColor = IronColors.CrispWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        onSaveKey(keyInput, modelInput)
                        savedBanner = true
                    },
                    enabled = keyInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IronColors.VoltLime,
                        contentColor = IronColors.Obsidian
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("SAVE API KEY", style = MaterialTheme.typography.labelLarge)
                }

                if (currentKey.isNotBlank()) {
                    TextButton(
                        onClick = {
                            onClearKey()
                            keyInput = ""
                            savedBanner = false
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Remove Saved Key", color = IronColors.CoralAlert)
                    }
                }
            }
        }

        if (savedBanner || currentKey.isNotBlank()) {
            Surface(
                color = IronColors.VoltMuted,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, IronColors.VoltLime.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = IronColors.VoltLime
                    )
                    Text(
                        text = if (savedBanner) "API key saved! Ready to generate with Gemini." else "Gemini API key is configured and ready.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IronColors.CrispWhite
                    )
                }
            }
        }
    }
}
