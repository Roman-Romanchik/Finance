package com.arenrend.domain.model

data class Category(
    val id: Long = 0L,
    val name: String,
    val iconName: String,
    val colorHex: Long,
    val isDefault: Boolean = false
)
