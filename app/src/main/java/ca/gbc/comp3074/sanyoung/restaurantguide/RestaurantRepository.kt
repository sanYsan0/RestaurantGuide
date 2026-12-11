package ca.gbc.comp3074.sanyoung.restaurantguide
class RestaurantRepository(private val dao: RestaurantDao) {
    suspend fun saveWithReview(item: RestaurantEntity) = dao.saveWithReview(item)
    fun getAllRestaurants() = dao.getAllRestaurants()
    suspend fun getRestaurantById(id: Int) = dao.getRestaurantById(id)
    suspend fun insertRestaurant(item: RestaurantEntity) = dao.insertRestaurant(item)
    suspend fun updateRestaurant(item: RestaurantEntity) = dao.updateRestaurant(item)
    suspend fun deleteRestaurantById(id: Int) = dao.deleteRestaurantById(id)
    suspend fun updateRating(id: Int, rating: Int, date: Long) = dao.rateWithReview(id, rating, date)
}
