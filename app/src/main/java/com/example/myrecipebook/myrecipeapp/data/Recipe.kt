package com.example.myrecipebook.myrecipeapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class Recipe(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val imageUri: String?,
    val ingredients: String,   // stored as single string with \n
    val instructions: String ,// stored as single string with \n
    val isFavorite: Boolean = false
)
