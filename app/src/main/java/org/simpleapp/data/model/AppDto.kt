package org.simpleapp.data.model

data class AppDto(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val iconKey: String,
    val screenshots: List<String> = emptyList()
)
