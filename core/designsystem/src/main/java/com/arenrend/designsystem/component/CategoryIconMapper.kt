package com.arenrend.designsystem.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector

data class CategoryIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector
)

object CategoryIconMapper {

    val availableIcons: List<CategoryIconOption> = listOf(
        CategoryIconOption("groceries", "Продукты", Icons.Rounded.LocalGroceryStore),
        CategoryIconOption("cafe", "Кафе", Icons.Rounded.Restaurant),
        CategoryIconOption("coffee", "Кофе", Icons.Rounded.LocalCafe),
        CategoryIconOption("transport", "Транспорт", Icons.Rounded.DirectionsBus),
        CategoryIconOption("car", "Авто", Icons.Rounded.DirectionsCar),
        CategoryIconOption("fuel", "Топливо", Icons.Rounded.LocalGasStation),
        CategoryIconOption("home", "Дом", Icons.Rounded.Home),
        CategoryIconOption("phone", "Связь", Icons.Rounded.PhoneAndroid),
        CategoryIconOption("health", "Здоровье", Icons.Rounded.Favorite),
        CategoryIconOption("fitness", "Спорт", Icons.Rounded.FitnessCenter),
        CategoryIconOption("shopping", "Покупки", Icons.Rounded.ShoppingBag),
        CategoryIconOption("clothes", "Одежда", Icons.Rounded.Checkroom),
        CategoryIconOption("entertainment", "Игры", Icons.Rounded.SportsEsports),
        CategoryIconOption("movies", "Кино", Icons.Rounded.Movie),
        CategoryIconOption("travel", "Путешествия", Icons.Rounded.Flight),
        CategoryIconOption("education", "Обучение", Icons.Rounded.School),
        CategoryIconOption("pets", "Питомцы", Icons.Rounded.Pets),
        CategoryIconOption("other", "Другое", Icons.Rounded.Category),
    )

    private val iconMap: Map<String, ImageVector> = availableIcons.associate { it.key to it.icon }

    fun getIcon(iconName: String): ImageVector {
        return iconMap[iconName] ?: Icons.Rounded.Category
    }
}
