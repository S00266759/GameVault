package com.example.gamevault.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.data.Game
import com.example.gamevault.data.GameDatabase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GameViewModel(application: Application) :
    AndroidViewModel(application) {

    private val dao = GameDatabase
        .getDatabase(application)
        .gameDao()

    private val preferences = application.getSharedPreferences(
        "gamevault_settings",
        Application.MODE_PRIVATE
    )

    val games: StateFlow<List<Game>> = dao.getAllGames()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow("All")
    val selectedFilter = _selectedFilter.asStateFlow()

    private val _selectedSort = MutableStateFlow("Recently added")
    val selectedSort = _selectedSort.asStateFlow()

    private val _darkTheme = MutableStateFlow(
        preferences.getBoolean("dark_theme", true)
    )
    val darkTheme = _darkTheme.asStateFlow()

    val filteredGames: StateFlow<List<Game>> = combine(
        games,
        searchQuery,
        selectedFilter,
        selectedSort
    ) { collection, query, filter, sort ->

        val filtered = collection.filter { game ->

            val matchesSearch =
                game.title.contains(query, ignoreCase = true) ||
                        game.platform.contains(query, ignoreCase = true) ||
                        game.genre.contains(query, ignoreCase = true)

            val matchesFilter =
                filter == "All" || game.status == filter

            matchesSearch && matchesFilter
        }

        when (sort) {
            "Title (A-Z)" ->
                filtered.sortedBy { it.title.lowercase() }

            "Title (Z-A)" ->
                filtered.sortedByDescending {
                    it.title.lowercase()
                }

            "Completion progress" ->
                filtered.sortedByDescending { it.progress }

            else ->
                filtered.sortedByDescending { it.dateAdded }
        }

    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun setSort(sort: String) {
        _selectedSort.value = sort
    }

    fun setDarkTheme(enabled: Boolean) {
        _darkTheme.value = enabled

        preferences.edit()
            .putBoolean("dark_theme", enabled)
            .apply()
    }

    fun getGame(id: Int): Flow<Game?> {
        return dao.getGameById(id)
    }

    fun addGame(
        game: Game,
        onSaved: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = dao.insertGame(game)
            onSaved(id)
        }
    }

    fun updateGame(
        game: Game,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            dao.updateGame(game)
            onSaved()
        }
    }

    fun deleteGame(
        game: Game,
        onDeleted: () -> Unit = {}
    ) {
        viewModelScope.launch {
            dao.deleteGame(game)
            onDeleted()
        }
    }

    fun pickRandomGame(
        unfinishedOnly: Boolean = false
    ): Game? {
        val candidates = if (unfinishedOnly) {
            games.value.filter {
                it.status != "Completed"
            }
        } else {
            games.value
        }

        return candidates.randomOrNull()
    }
}
