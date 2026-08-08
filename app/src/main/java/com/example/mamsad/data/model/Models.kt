package com.example.mamsad.data.model

data class Kindergarten(
    val id: Long,
    val title: String,
    val category: String, // e.g. "Частный детский сад", "Ясли", "Детский центр"
    val city: String,
    val district: String, // e.g. "ЦАО", "ЗАО", "Приморский", "Вахитовский"
    val address: String,
    val metro: String,
    val phone: String,
    val rating: Double,
    val reviewsCount: Int,
    val priceMonthly: Int,
    val ageGroup: String,
    val workingHours: String,
    val imageUrl: String,
    val description: String,
    val features: List<String>,
    val isFavorite: Boolean = false,
    val isVerified: Boolean = true,
    val websiteUrl: String = "https://mamsad.ru"
)

data class Review(
    val id: Long = 0,
    val kindergartenId: Long,
    val userName: String,
    val userAvatar: String = "",
    val rating: Float,
    val date: String,
    val comment: String,
    val childAge: String = ""
)

data class UserApplication(
    val id: Long = 0,
    val kindergartenId: Long,
    val kindergartenTitle: String,
    val parentName: String,
    val phone: String,
    val childName: String,
    val childAge: String,
    val notes: String = "",
    val status: String = "Принято в обработку",
    val createdDate: String = ""
)

data class UserProfile(
    val id: Long = 1,
    val name: String = "Екатерина Иванова",
    val email: String = "e.ivanova@mamsad.ru",
    val phone: String = "+7 (916) 555-01-92",
    val city: String = "Москва",
    val notificationsEnabled: Boolean = true
)

enum class SortOrder(val displayName: String) {
    RATING_DESC("По рейтингу"),
    PRICE_ASC("Сначала дешевле"),
    PRICE_DESC("Сначала дороже"),
    REVIEWS_DESC("По количеству отзывов")
}
