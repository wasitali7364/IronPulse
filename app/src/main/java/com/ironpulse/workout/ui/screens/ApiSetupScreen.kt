package com.ironpulse.workout.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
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
    isTestingKey: Boolean,
    keyTestResult: Pair<Boolean, String>?,
    onSaveKey: (String, String) -> Unit,
    onTestKey: (String, String) -> Unit,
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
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
                    Icon(Icons.Rounded.Key, contentDescription = null, tint = IronColors.VoltLime)
                    Text("Connect Your Gemini Key", style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    text = "Paste your Google AI Studio Gemini API key below. Use Test Key to verify it works before generating plans.",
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onSaveKey(keyInput, modelInput)
                            savedBanner = true
                        },
                        enabled = keyInput.isNotBlank() && !isTestingKey,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IronColors.VoltLime,
                            contentColor = IronColors.Obsidian
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text("SAVE KEY", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = { onTestKey(keyInput, modelInput) },
                        enabled = keyInput.isNotBlank() && !isTestingKey,
                        border = BorderStroke(1.dp, IronColors.VoltLime),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        if (isTestingKey) {
                            CircularProgressIndicator(
                                color = IronColors.VoltLime,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text("TEST KEY", color = IronColors.VoltLime, style = MaterialTheme.typography.labelLarge)
                        }
                    }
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

        if (keyTestResult != null) {
            val (ok, msg) = keyTestResult
            Surface(
                color = if (ok) IronColors.VoltMuted else IronColors.CoralMuted,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (ok) IronColors.VoltLime else IronColors.CoralAlert),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = if (ok) IronColors.VoltLime else IronColors.CoralAlert
                    )
                    Text(text = msg, style = MaterialTheme.typography.bodyMedium, color = IronColors.CrispWhite)
                }
            }
        } else if (savedBanner || currentKey.isNotBlank()) {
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
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = IronColors.VoltLime)
                    Text(
                        text = if (savedBanner) "API key saved! Tap TEST KEY to verify connectivity." else "Gemini API key is saved on this device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IronColors.CrispWhite
                    )
                }
            }
        }
    }
}
