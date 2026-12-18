package com.example.gamevault.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.gamevault.data.Game

@Composable
fun GameFormScreen(
    existingGame: Game? = null,
    onSave: (Game) -> Unit,
    onBack: () -> Unit
) {
    val isEditing = existingGame != null

    var title by rememberSaveable(existingGame?.id) {
        mutableStateOf(existingGame?.title ?: "")
    }

    var platform by rememberSaveable(existingGame?.id) {
        mutableStateOf(existingGame?.platform ?: "PC")
    }

    var genre by rememberSaveable(existingGame?.id) {
        mutableStateOf(existingGame?.genre ?: "Action")
    }

    var releaseYear by rememberSaveable(existingGame?.id) {
        mutableStateOf(existingGame?.releaseYear ?: "")
    }

    var status by rememberSaveable(existingGame?.id) {
        mutableStateOf(existingGame?.status ?: "Backlog")
    }

    var progress by rememberSaveable(existingGame?.id) {
        mutableStateOf(existingGame?.progress ?: 0)
    }

    var rating by rememberSaveable(existingGame?.id) {
        mutableStateOf(existingGame?.rating ?: 0)
    }

    var notes by rememberSaveable(existingGame?.id) {
        mutableStateOf(existingGame?.notes ?: "")
    }

    var showErrors by rememberSaveable {
        mutableStateOf(false)
    }

    val titleError = showErrors && title.isBlank()

    val yearValid = releaseYear.isBlank() ||
            releaseYear.toIntOrNull()?.let {
                it in 1950..2100
            } == true

    val platforms = listOf(
        "PC",
        "PlayStation 5",
        "PlayStation 4",
        "Xbox Series X/S",
        "Xbox One",
        "Nintendo Switch",
        "Other"
    )

    val genres = listOf(
        "Action",
        "Adventure",
        "RPG",
        "Action RPG",
        "Shooter",
        "Simulation",
        "Strategy",
        "Sports",
        "Racing",
        "Other"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Go back"
                )
            }

            Text(
                if (isEditing) "Edit game" else "Add game",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            if (isEditing) {
                "Update your game information."
            } else {
                "Add a new title to your collection."
            },
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Game title *") },
            placeholder = { Text("Enter game title") },
            isError = titleError,
            supportingText = {
                if (titleError) {
                    Text("Game title is required.")
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        GameDropdown(
            label = "Platform",
            selected = platform,
            options = platforms,
            onSelected = { platform = it }
        )

        GameDropdown(
            label = "Genre",
            selected = genre,
            options = genres,
            onSelected = { genre = it }
        )

        OutlinedTextField(
            value = releaseYear,
            onValueChange = { input ->
                if (
                    input.length <= 4 &&
                    input.all { it.isDigit() }
                ) {
                    releaseYear = input
                }
            },
            label = { Text("Release year") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            isError = showErrors && !yearValid,
            supportingText = {
                if (showErrors && !yearValid) {
                    Text("Enter a valid release year.")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            "Completion status",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "Backlog",
                "Playing",
                "Completed"
            ).forEach { option ->
                FilterChip(
                    selected = status == option,
                    onClick = {
                        status = option

                        if (option == "Completed") {
                            progress = 100
                        }

                        if (option == "Backlog") {
                            progress = 0
                        }
                    },
                    label = { Text(option) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Completion progress",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                "$progress%",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }

        Slider(
            value = progress.toFloat(),
            onValueChange = {
                progress = it.toInt()

                status = when {
                    progress == 100 -> "Completed"
                    progress == 0 -> "Backlog"
                    else -> "Playing"
                }
            },
            valueRange = 0f..100f
        )

        Text(
            "Personal rating",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            (1..5).forEach { star ->
                IconButton(
                    onClick = {
                        rating = if (rating == star) {
                            0
                        } else {
                            star
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (star <= rating) {
                            Icons.Default.Star
                        } else {
                            Icons.Default.StarBorder
                        },
                        contentDescription = "Rate $star out of 5",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Text("$rating/5")
        }

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Personal notes") },
            placeholder = {
                Text("Write something about this game...")
            },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                showErrors = true

                if (title.isNotBlank() && yearValid) {
                    val game = (existingGame ?: Game()).copy(
                        title = title.trim(),
                        platform = platform,
                        genre = genre,
                        releaseYear = releaseYear,
                        status = status,
                        progress = progress,
                        rating = rating,
                        notes = notes.trim()
                    )

                    onSave(game)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(
                Icons.Default.Check,
                contentDescription = null
            )

            Spacer(Modifier.width(8.dp))

            Text(
                if (isEditing) {
                    "Save changes"
                } else {
                    "Save game"
                }
            )
        }

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }

        Spacer(Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelected: (String) -> Unit
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            expanded = !expanded
        }
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            },
            modifier = Modifier
                .menuAnchor(
                    ExposedDropdownMenuAnchorType.PrimaryNotEditable
                )
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
