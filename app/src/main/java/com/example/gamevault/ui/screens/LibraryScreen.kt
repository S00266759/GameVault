package com.example.gamevault.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gamevault.viewmodel.GameViewModel

@Composable
fun LibraryScreen(
    viewModel: GameViewModel,
    onAddGame: () -> Unit,
    onGameClick: (Int) -> Unit
) {
    val games by viewModel.games.collectAsStateWithLifecycle()
    val filteredGames by viewModel.filteredGames.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedFilter.collectAsStateWithLifecycle()
    val selectedSort by viewModel.selectedSort.collectAsStateWithLifecycle()

    var sortExpanded by remember { mutableStateOf(false) }

    val filters = listOf(
        "All",
        "Playing",
        "Backlog",
        "Completed"
    )

    val sortOptions = listOf(
        "Recently added",
        "Title (A-Z)",
        "Title (Z-A)",
        "Completion progress"
    )

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val landscape = maxWidth > maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        "Library",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "${games.size} games in your collection",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(onClick = onAddGame) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(6.dp))

                    Text("Add game")
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::setSearchQuery,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Search your games")
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Search"
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                viewModel.setSearchQuery("")
                            }
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.large
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filters) { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = {
                                viewModel.setFilter(filter)
                            },
                            label = {
                                Text(filter)
                            }
                        )
                    }
                }

                Box {
                    IconButton(
                        onClick = {
                            sortExpanded = true
                        }
                    ) {
                        Icon(
                            Icons.Default.Sort,
                            contentDescription = "Sort games"
                        )
                    }

                    DropdownMenu(
                        expanded = sortExpanded,
                        onDismissRequest = {
                            sortExpanded = false
                        }
                    ) {
                        sortOptions.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(option)
                                },
                                trailingIcon = {
                                    if (selectedSort == option) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = "Selected"
                                        )
                                    }
                                },
                                onClick = {
                                    viewModel.setSort(option)
                                    sortExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            if (filteredGames.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (games.isEmpty()) {
                            Icons.Default.SportsEsports
                        } else {
                            Icons.Default.SearchOff
                        },
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        if (games.isEmpty()) {
                            "Your collection is empty"
                        } else {
                            "No games found"
                        },
                        style = MaterialTheme.typography.titleLarge
                    )

                    if (!landscape) {
                        Spacer(Modifier.height(8.dp))

                        Text(
                            if (games.isEmpty()) {
                                "Add your first game to get started."
                            } else {
                                "Try a different search or filter."
                            }
                        )
                    }

                    Button(
                        onClick = {
                            if (games.isEmpty()) {
                                onAddGame()
                            } else {
                                viewModel.setSearchQuery("")
                                viewModel.setFilter("All")
                            }
                        }
                    ) {
                        Text(
                            if (games.isEmpty()) {
                                "Add your first game"
                            } else {
                                "Clear search and filters"
                            }
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(
                        if (landscape) 2 else 1
                    ),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(
                        bottom = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        filteredGames,
                        key = { it.id }
                    ) { game ->
                        GameCard(game) {
                            onGameClick(game.id)
                        }
                    }
                }
            }
        }
    }
}
