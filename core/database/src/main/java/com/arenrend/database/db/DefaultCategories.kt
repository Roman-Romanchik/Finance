package com.arenrend.database.db

import com.arenrend.database.entity.CategoryEntity

object DefaultCategories {
    val list = listOf(
        CategoryEntity(
            name = "Продукты",
            iconName = "groceries",
            colorHex = 0xFF2E7D32,
            isDefault = true
        ),
        CategoryEntity(
            name = "Кафе и рестораны",
            iconName = "cafe",
            colorHex = 0xFFD84315,
            isDefault = true
        ),
        CategoryEntity(
            name = "Транспорт",
            iconName = "transport",
            colorHex = 0xFF1565C0,
            isDefault = true
        ),
        CategoryEntity(
            name = "Дом и связь",
            iconName = "home",
            colorHex = 0xFF6A1B9A,
            isDefault = true
        ),
        CategoryEntity(
            name = "Здоровье",
            iconName = "health",
            colorHex = 0xFFC62828,
            isDefault = true
        ),
        CategoryEntity(
            name = "Маркетплейсы",
            iconName = "shopping",
            colorHex = 0xFFAD1457,
            isDefault = true
        ),
        CategoryEntity(
            name = "Развлечения",
            iconName = "entertainment",
            colorHex = 0xFF00838F,
            isDefault = true
        ),
        CategoryEntity(
            name = "Другое",
            iconName = "other",
            colorHex = 0xFF546E7A,
            isDefault = true
        )
    )
}
