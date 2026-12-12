package ca.gbc.comp3074.sanyoung.restaurantguide

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RestaurantViewModel(
    private val restaurantDao: RestaurantRepository
) : ViewModel() {
    val restaurants = restaurantDao.getAllRestaurants().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    // Suspend so the caller can wait for the database write before navigating.
    suspend fun addRestaurant(restaurant: NewRestaurant): Int {
        val existing = restaurant.id?.let { restaurantDao.getRestaurantById(it) }
        val entity = RestaurantEntity(
            id = existing?.id ?: 0,
            name = restaurant.name.trim(),
            cuisines = restaurant.cuisines.joinToString(", "),
            rating = restaurant.rating,
            address = restaurant.address.trim(),
            phone = restaurant.phone.trim(),
            notes = restaurant.notes,
            photo = restaurant.photo,
            isFavorite = existing?.isFavorite ?: false,
            dateAdded = existing?.dateAdded ?: System.currentTimeMillis(),
            reviewDate = System.currentTimeMillis(),
            price = restaurant.price
        )
        return restaurantDao.saveWithReview(entity)
    }

    fun deleteRestaurant(id: Int) = viewModelScope.launch {
        restaurantDao.deleteRestaurantById(id)
    }


    fun updateRating(id: Int, rating: Int) = viewModelScope.launch {
        restaurantDao.updateRating(id, rating, System.currentTimeMillis())
    }

}
