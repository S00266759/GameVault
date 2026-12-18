package com.example.gamevault.ui.screens

// A game must have a non-blank title.
fun isGameTitleValid(title: String): Boolean {
    return title.isNotBlank()
}

// Release year is optional but must be valid if entered.
fun isReleaseYearValid(year: String): Boolean {
    return year.isBlank() ||
            year.toIntOrNull()?.let {
                it in 1950..2100
            } == true
}