package com.example.gamevault.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class Game(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String = "",
    val platform: String = "PC",
    val genre: String = "Action",
    val releaseYear: String = "",
    val status: String = "Backlog",
    val progress: Int = 0,
    val rating: Int = 0,
    val notes: String = "",
    val photoPath: String? = null,
    val dateAdded: Long = System.currentTimeMillis()
)
