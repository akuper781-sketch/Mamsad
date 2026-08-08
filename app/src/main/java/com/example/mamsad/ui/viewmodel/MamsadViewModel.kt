package com.example.mamsad.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mamsad.data.local.MamsadDatabase
import com.example.mamsad.data.model.Kindergarten
import com.example.mamsad.data.model.Review
import com.example.mamsad.data.model.SortOrder
import com.example.mamsad.data.model.UserApplication
import com.example.mamsad.data.model.UserProfile
import com.example.mamsad.data.repository.MamsadRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MamsadViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MamsadRepository

    init {
        val dao = MamsadDatabase.getDatabase(application).mamsadDao()
        repository = MamsadRepository(dao)
        viewModelScope.launch {
            repository.checkAndPrepopulateInitialData()
        }
    }

    // Filter states
    val searchQuery = MutableStateFlow("")
    val selectedCity = MutableStateFlow("Москва")
    val selectedDistrict = MutableStateFlow<String?>("Все районы")
    val selectedMinRating = MutableStateFlow<Double?>(null)
    val selectedMaxPrice = MutableStateFlow<Int?>(null)
    val selectedAgeGroup = MutableStateFlow<String?>("Все возрасты")
    val selectedFeatures = MutableStateFlow<Set<String>>(emptySet())
    val selectedSortOrder = MutableStateFlow(SortOrder.RATING_DESC)
    val isFilterSheetOpen = MutableStateFlow(false)

    // Available Cities
    val availableCities = listOf("Москва", "Санкт-Петербург", "Казань")

    // Districts per City
    fun getDistrictsForCity(city: String): List<String> {
        return when (city) {
            "Москва" -> listOf("Все районы", "ЦАО", "ЗАО", "ЮАО", "САО", "СЗАО", "ВАО", "ЮЗАО")
            "Санкт-Петербург" -> listOf("Все районы", "Приморский", "Центральный", "Невский", "Выборгский", "Петроградский")
            "Казань" -> listOf("Все районы", "Вахитовский", "Ново-Савиновский", "Советский", "Приволжский")
            else -> listOf("Все районы")
        }
    }

    // Available features to filter by
    val availableFeatures = listOf(
        "Английский с носителем",
        "Бассейн",
        "Видеонаблюдение 24/7",
        "Собственная кухня",
        "Логопед и Психолог",
        "Монтессори",
        "Соляная пещера",
        "Робототехника",
        "Эко-питание"
    )

    // Combine raw kindergartens with filter parameters
    val filteredKindergartens: StateFlow<List<Kindergarten>> = combine(
        repository.allKindergartens,
        searchQuery,
        selectedCity,
        selectedDistrict,
        selectedMinRating,
        selectedMaxPrice,
        selectedFeatures,
        selectedSortOrder
    ) { params ->
        val rawList = params[0] as List<Kindergarten>
        val query = (params[1] as String).lowercase().trim()
        val city = params[2] as String
        val district = params[3] as String?
        val minRating = params[4] as Double?
        val maxPrice = params[5] as Int?
        val features = params[6] as Set<String>
        val sortOrder = params[7] as SortOrder

        rawList.filter { k ->
            // Filter by City
            val matchesCity = k.city.equals(city, ignoreCase = true)

            // Filter by District
            val matchesDistrict = district.isNullOrEmpty() ||
                    district == "Все районы" ||
                    k.district.contains(district, ignoreCase = true)

            // Filter by Search Query
            val matchesQuery = query.isEmpty() ||
                    k.title.lowercase().contains(query) ||
                    k.address.lowercase().contains(query) ||
                    k.metro.lowercase().contains(query) ||
                    k.description.lowercase().contains(query) ||
                    k.features.any { it.lowercase().contains(query) }

            // Filter by Rating
            val matchesRating = minRating == null || k.rating >= minRating

            // Filter by Price
            val matchesPrice = maxPrice == null || k.priceMonthly <= maxPrice

            // Filter by Features
            val matchesFeatures = features.isEmpty() || features.all { requiredFeature ->
                k.features.any { f -> f.contains(requiredFeature, ignoreCase = true) }
            }

            matchesCity && matchesDistrict && matchesQuery && matchesRating && matchesPrice && matchesFeatures
        }.let { list ->
            when (sortOrder) {
                SortOrder.RATING_DESC -> list.sortedByDescending { it.rating }
                SortOrder.PRICE_ASC -> list.sortedBy { it.priceMonthly }
                SortOrder.PRICE_DESC -> list.sortedByDescending { it.priceMonthly }
                SortOrder.REVIEWS_DESC -> list.sortedByDescending { it.reviewsCount }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Favorites state
    val favoriteKindergartens: StateFlow<List<Kindergarten>> = repository.favoriteKindergartens
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // User Applications state
    val userApplications: StateFlow<List<UserApplication>> = repository.userApplications
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // User Profile state
    val userProfile: StateFlow<UserProfile> = repository.userProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    fun getReviewsForKindergarten(id: Long): StateFlow<List<Review>> {
        return repository.getReviewsForKindergarten(id)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    // Actions
    fun onSearchQueryChanged(newQuery: String) {
        searchQuery.value = newQuery
    }

    fun onCitySelected(city: String) {
        selectedCity.value = city
        selectedDistrict.value = "Все районы"
    }

    fun onDistrictSelected(district: String?) {
        selectedDistrict.value = district
    }

    fun onMinRatingSelected(minRating: Double?) {
        selectedMinRating.value = minRating
    }

    fun onMaxPriceSelected(maxPrice: Int?) {
        selectedMaxPrice.value = maxPrice
    }

    fun onFeatureToggle(feature: String) {
        val current = selectedFeatures.value.toMutableSet()
        if (current.contains(feature)) {
            current.remove(feature)
        } else {
            current.add(feature)
        }
        selectedFeatures.value = current
    }

    fun onSortOrderSelected(order: SortOrder) {
        selectedSortOrder.value = order
    }

    fun resetAllFilters() {
        searchQuery.value = ""
        selectedDistrict.value = "Все районы"
        selectedMinRating.value = null
        selectedMaxPrice.value = null
        selectedFeatures.value = emptySet()
        selectedSortOrder.value = SortOrder.RATING_DESC
    }

    fun setFilterSheetOpen(isOpen: Boolean) {
        isFilterSheetOpen.value = isOpen
    }

    fun toggleFavorite(kindergarten: Kindergarten) {
        viewModelScope.launch {
            repository.toggleFavorite(kindergarten.id, kindergarten.isFavorite)
        }
    }

    fun submitReview(review: Review) {
        viewModelScope.launch {
            repository.addReview(review)
        }
    }

    fun submitApplication(app: UserApplication) {
        viewModelScope.launch {
            repository.submitApplication(app)
        }
    }

    fun updateUserProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.updateUserProfile(profile)
        }
    }
}
