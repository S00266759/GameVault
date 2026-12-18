package com.example.gamevault

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.gamevault.ui.screens.*
import com.example.gamevault.ui.theme.GameVaultTheme
import com.example.gamevault.viewmodel.GameViewModel
import kotlinx.coroutines.launch
import com.example.gamevault.sensors.DeviceSensors
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            val gameViewModel: GameViewModel = viewModel()

            val darkTheme by gameViewModel.darkTheme
                .collectAsStateWithLifecycle()

            val adaptiveLighting by gameViewModel.adaptiveLightingEnabled
                .collectAsStateWithLifecycle()

            val lightLevel by gameViewModel.lightLevel
                .collectAsStateWithLifecycle()

            var automaticDarkTheme by remember {
                mutableStateOf(darkTheme)
            }

            LaunchedEffect(lightLevel, adaptiveLighting) {
                if (adaptiveLighting) {
                    when {
                        lightLevel < 40f -> automaticDarkTheme = true
                        lightLevel > 100f -> automaticDarkTheme = false
                    }
                }
            }

            val effectiveTheme = if (adaptiveLighting) {
                automaticDarkTheme
            } else {
                darkTheme
            }

            GameVaultTheme(darkTheme = effectiveTheme) {
                GameVaultApp(gameViewModel)
            }
        }
    }
}

data class NavigationItem(
    val label: String,
    val route: String,
    val icon: ImageVector
)

@Composable
fun GameVaultApp(
    viewModel: GameViewModel
) {
    val navController = rememberNavController()

    val games by viewModel.games.collectAsStateWithLifecycle()

    val backStackEntry by navController
        .currentBackStackEntryAsState()

    val currentRoute = backStackEntry
        ?.destination
        ?.route

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    val shakeEnabled by viewModel.shakeEnabled
        .collectAsStateWithLifecycle()

    val adaptiveLighting by viewModel.adaptiveLightingEnabled
        .collectAsStateWithLifecycle()

    val prioritiseUnfinished by viewModel.prioritiseUnfinished
        .collectAsStateWithLifecycle()

    val hapticEnabled by viewModel.hapticEnabled
        .collectAsStateWithLifecycle()

    val hapticFeedback = LocalHapticFeedback.current

    DeviceSensors(
        shakeEnabled = shakeEnabled &&
                (currentRoute == "dashboard" ||
                        currentRoute == "library"),
        adaptiveLightingEnabled = adaptiveLighting,
        onShake = {
            val randomGame = viewModel.pickRandomGame(
                unfinishedOnly = prioritiseUnfinished
            )

            if (randomGame != null) {
                if (hapticEnabled) {
                    hapticFeedback.performHapticFeedback(
                        HapticFeedbackType.LongPress
                    )
                }

                navController.navigate(
                    "details/${randomGame.id}"
                )

                scope.launch {
                    snackbarHostState.showSnackbar(
                        "Random pick: ${randomGame.title}"
                    )
                }
            } else {
                scope.launch {
                    snackbarHostState.showSnackbar(
                        "No eligible games to choose from."
                    )
                }
            }
        },
        onLightChanged = { lux ->
            viewModel.updateLightLevel(lux)
        }
    )

    val navigationItems = listOf(
        NavigationItem(
            "Home",
            "dashboard",
            Icons.Default.Home
        ),
        NavigationItem(
            "Library",
            "library",
            Icons.Default.SportsEsports
        ),
        NavigationItem(
            "Camera",
            "camera",
            Icons.Default.CameraAlt
        ),
        NavigationItem(
            "Settings",
            "settings",
            Icons.Default.Settings
        )
    )

    val showNavigation = navigationItems.any {
        it.route == currentRoute
    }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(
                navController.graph.findStartDestination().id
            ) {
                saveState = true
            }

            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val landscape = maxWidth > maxHeight

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = {
                SnackbarHost(snackbarHostState)
            },
            bottomBar = {
                if (!landscape && showNavigation) {
                    NavigationBar(
                        containerColor =
                            MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        navigationItems.forEach { item ->
                            NavigationBarItem(
                                selected = currentRoute == item.route,
                                onClick = {
                                    navigateTo(item.route)
                                },
                                icon = {
                                    Icon(
                                        item.icon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(item.label)
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (landscape && showNavigation) {
                    NavigationRail(
                        containerColor =
                            MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        navigationItems.forEach { item ->
                            NavigationRailItem(
                                selected = currentRoute == item.route,
                                onClick = {
                                    navigateTo(item.route)
                                },
                                icon = {
                                    Icon(
                                        item.icon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(item.label)
                                }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = "dashboard",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    composable("dashboard") {
                        DashboardScreen(
                            games = games,
                            onGameClick = { id ->
                                navController.navigate("details/$id")
                            },
                            onAddGame = {
                                navController.navigate("add")
                            },
                            onLibrary = {
                                navigateTo("library")
                            }
                        )
                    }

                    composable("library") {
                        LibraryScreen(
                            viewModel = viewModel,
                            onAddGame = {
                                navController.navigate("add")
                            },
                            onGameClick = { id ->
                                navController.navigate("details/$id")
                            }
                        )
                    }

                    composable("add") {
                        GameFormScreen(
                            onBack = {
                                navController.popBackStack()
                            },
                            onSave = { game ->
                                viewModel.addGame(game) {
                                    navController.popBackStack()

                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            "Game added successfully."
                                        )
                                    }
                                }
                            }
                        )
                    }

                    composable(
                        route = "details/{gameId}",
                        arguments = listOf(
                            navArgument("gameId") {
                                type = NavType.IntType
                            }
                        )
                    ) { entry ->

                        val id = entry.arguments
                            ?.getInt("gameId") ?: 0

                        val gameFlow = remember(id) {
                            viewModel.getGame(id)
                        }

                        val game by gameFlow
                            .collectAsStateWithLifecycle(
                                initialValue = null
                            )

                        game?.let { selectedGame ->
                            GameDetailsScreen(
                                game = selectedGame,
                                onBack = {
                                    navController.popBackStack()
                                },
                                onEdit = {
                                    navController.navigate("edit/$id")
                                },
                                onDelete = {
                                    viewModel.deleteGame(selectedGame) {
                                        navController.popBackStack()

                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                "Game deleted."
                                            )
                                        }
                                    }
                                },
                                onCamera = {
                                    navController.navigate(
                                        "camera/$id"
                                    )
                                }
                            )
                        } ?: LoadingScreen()
                    }

                    composable(
                        route = "edit/{gameId}",
                        arguments = listOf(
                            navArgument("gameId") {
                                type = NavType.IntType
                            }
                        )
                    ) { entry ->

                        val id = entry.arguments
                            ?.getInt("gameId") ?: 0

                        val gameFlow = remember(id) {
                            viewModel.getGame(id)
                        }

                        val game by gameFlow
                            .collectAsStateWithLifecycle(
                                initialValue = null
                            )

                        game?.let { selectedGame ->
                            GameFormScreen(
                                existingGame = selectedGame,
                                onBack = {
                                    navController.popBackStack()
                                },
                                onSave = { updatedGame ->
                                    viewModel.updateGame(updatedGame) {
                                        navController.popBackStack()

                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                "Game updated successfully."
                                            )
                                        }
                                    }
                                }
                            )
                        } ?: LoadingScreen()
                    }

                    composable("camera") {
                        CameraScreen(
                            games = games,
                            onSavePhoto = { game, path ->
                                viewModel.updateGame(
                                    game.copy(photoPath = path)
                                ) {
                                    navController.navigate("details/${game.id}") {
                                        popUpTo("camera") {
                                            inclusive = true
                                        }
                                    }

                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            "Photo saved successfully."
                                        )
                                    }
                                }
                            },
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(
                        route = "camera/{gameId}",
                        arguments = listOf(
                            navArgument("gameId") {
                                type = NavType.IntType
                            }
                        )
                    ) { entry ->

                        val id = entry.arguments
                            ?.getInt("gameId") ?: 0

                        CameraScreen(
                            games = games,
                            initialGameId = id,
                            onSavePhoto = { game, path ->
                                viewModel.updateGame(
                                    game.copy(photoPath = path)
                                ) {
                                    navController.popBackStack()

                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            "Photo saved successfully."
                                        )
                                    }
                                }
                            },
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("settings") {
                        SettingsScreen(viewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}


@Composable
private fun BasicSettingsScreen(
    viewModel: GameViewModel
) {
    val darkTheme by viewModel.darkTheme
        .collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Settings",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            "APPEARANCE",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelLarge
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Application theme")

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilterChip(
                        selected = darkTheme,
                        onClick = {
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
            }
        }

        Text(
            "DISPLAY",
            color = MaterialTheme.colorScheme.primary
        )

        Text("Orientation: Automatic")

        HorizontalDivider()

        Text("GameVault • Version 1.0")
    }
}
