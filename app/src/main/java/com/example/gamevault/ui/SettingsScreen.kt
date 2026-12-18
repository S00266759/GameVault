package com.example.gamevault.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gamevault.viewmodel.GameViewModel
import android.Manifest
import android.os.Build
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import android.widget.Toast

@Composable
fun SettingsScreen(viewModel: GameViewModel) {

    val darkTheme by viewModel.darkTheme
        .collectAsStateWithLifecycle()

    val shakeEnabled by viewModel.shakeEnabled
        .collectAsStateWithLifecycle()

    val adaptiveLighting by viewModel.adaptiveLightingEnabled
        .collectAsStateWithLifecycle()

    val prioritiseUnfinished by viewModel.prioritiseUnfinished
        .collectAsStateWithLifecycle()

    val hapticEnabled by viewModel.hapticEnabled
        .collectAsStateWithLifecycle()

    val lightLevel by viewModel.lightLevel
        .collectAsStateWithLifecycle()

    val context = LocalContext.current

    val sensorManager = remember {
        context.getSystemService(
            Context.SENSOR_SERVICE
        ) as SensorManager
    }

    val hasAccelerometer = remember {
        sensorManager.getDefaultSensor(
            Sensor.TYPE_ACCELEROMETER
        ) != null
    }

    val hasLightSensor = remember {
        sensorManager.getDefaultSensor(
            Sensor.TYPE_LIGHT
        ) != null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Settings",
            style = MaterialTheme.typography.headlineMedium
        )

        SettingsHeading("APPEARANCE")

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Application theme")

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    FilterChip(
                        selected = darkTheme,
                        onClick = {
                            viewModel.setAdaptiveLightingEnabled(false)
                            viewModel.setDarkTheme(true)
                        },
                        label = { Text("Dark") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.DarkMode,
                                contentDescription = null
                            )
                        }
                    )

                    FilterChip(
                        selected = !darkTheme,
                        onClick = {
                            viewModel.setAdaptiveLightingEnabled(false)
                            viewModel.setDarkTheme(false)
                        },
                        label = { Text("Light") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.LightMode,
                                contentDescription = null
                            )
                        }
                    )
                }

                if (adaptiveLighting) {
                    Text(
                        "Adaptive lighting is active.",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        SettingsHeading("DISPLAY")

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Orientation: Automatic")

                Text(
                    "GameVault adapts to portrait and landscape.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        SettingsHeading("SMART FEATURES")

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SettingsToggle(
                    title = "Shake to pick a game",
                    description = if (hasAccelerometer) {
                        "Shake your device on Home or Library."
                    } else {
                        "Accelerometer unavailable on this device."
                    },
                    checked = shakeEnabled && hasAccelerometer,
                    enabled = hasAccelerometer,
                    onCheckedChange = viewModel::setShakeEnabled
                )

                HorizontalDivider()

                SettingsToggle(
                    title = "Adaptive lighting",
                    description = if (hasLightSensor) {
                        "Automatically adjust the application theme."
                    } else {
                        "Light sensor unavailable on this device."
                    },
                    checked = adaptiveLighting && hasLightSensor,
                    enabled = hasLightSensor,
                    onCheckedChange =
                        viewModel::setAdaptiveLightingEnabled
                )

                if (adaptiveLighting && hasLightSensor) {
                    val condition = when {
                        lightLevel < 40f -> "Dim"
                        lightLevel > 100f -> "Bright"
                        else -> "Normal"
                    }

                    Text(
                        "${lightLevel.toInt()} lux · $condition",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                HorizontalDivider()

                SettingsToggle(
                    title = "Haptic feedback",
                    description = "Vibrate when a random game is selected.",
                    checked = hapticEnabled,
                    onCheckedChange = viewModel::setHapticEnabled
                )

                HorizontalDivider()

                SettingsToggle(
                    title = "Prioritise unfinished games",
                    description = "Exclude completed games from random picks.",
                    checked = prioritiseUnfinished,
                    onCheckedChange =
                        viewModel::setPrioritiseUnfinished
                )
            }
        }

        SettingsHeading("REMINDERS")

        ReminderSettings(viewModel)

        SettingsHeading("ABOUT")

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "GameVault",
                    style = MaterialTheme.typography.titleLarge
                )

                Text("Version 1.0.0")

                Text(
                    "Your personal gaming collection manager.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun SettingsHeading(title: String) {
    Text(
        title,
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.labelLarge
    )
}

@Composable
fun SettingsToggle(
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun ReminderSettings(viewModel: GameViewModel) {

    val context = LocalContext.current

    val reminderEnabled by viewModel.reminderEnabled
        .collectAsStateWithLifecycle()

    val reminderFrequency by viewModel.reminderFrequency
        .collectAsStateWithLifecycle()

    var pendingTest by remember {
        mutableStateOf(false)
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                if (pendingTest) {
                    viewModel.sendTestReminder()
                } else {
                    viewModel.setReminderEnabled(true)
                }
            } else {
                Toast.makeText(
                    context,
                    "Notification permission is required.",
                    Toast.LENGTH_SHORT
                ).show()
            }

            pendingTest = false
        }

    fun hasNotificationPermission(): Boolean {
        return Build.VERSION.SDK_INT <
                Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            SettingsToggle(
                title = "Backlog reminders",
                description = "Receive reminders about unplayed games.",
                checked = reminderEnabled,
                onCheckedChange = { enabled ->

                    if (!enabled) {
                        viewModel.setReminderEnabled(false)
                    } else if (hasNotificationPermission()) {
                        viewModel.setReminderEnabled(true)
                    } else {
                        pendingTest = false

                        permissionLauncher.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    }
                }
            )

            HorizontalDivider()

            Text(
                text = "Reminder frequency",
                style = MaterialTheme.typography.titleSmall
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Daily", "Weekly", "Monthly")
                    .forEach { frequency ->

                        FilterChip(
                            selected =
                                reminderFrequency == frequency,
                            onClick = {
                                viewModel.setReminderFrequency(
                                    frequency
                                )
                            },
                            label = {
                                Text(frequency)
                            }
                        )
                    }
            }

            Text(
                text = if (reminderEnabled) {
                    "Schedule: $reminderFrequency reminders"
                } else {
                    "Reminders are currently disabled."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Delivery times may vary depending on Android background scheduling.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (hasNotificationPermission()) {
                        viewModel.sendTestReminder()

                        Toast.makeText(
                            context,
                            "Test reminder queued.",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        pendingTest = true

                        permissionLauncher.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    }
                }
            ) {
                Text("Send test reminder")
            }

            Text(
                text = "Requires at least one game in your backlog.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

