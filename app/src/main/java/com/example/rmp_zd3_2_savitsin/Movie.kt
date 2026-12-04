package com.example.rmp_zd3_2_savitsin

data class Movie(
    val imdbID: String,
    val title: String,
    val year: String,
    val poster: String,
    val genre: String = "",
    val plot: String = "",
    val rating: String = ""
)