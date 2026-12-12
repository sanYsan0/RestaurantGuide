
package ca.gbc.comp3074.sanyoung.restaurantguide

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RestaurantDao {
    @Insert(onConflict = androidx.room.OnConflictStrategy.IGNORE)
    suspend fun ensureUser(user: UserEntity)
    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun saveReview(review: ReviewEntity)
    @androidx.room.Transaction
    suspend fun saveWithReview(item: RestaurantEntity): Int {
        ensureUser(UserEntity())
        val id = if (item.id == 0) insertRestaurant(item).toInt() else { updateRestaurant(item); item.id }
        saveReview(ReviewEntity(id, id, comment = item.notes, reviewDate = item.reviewDate, rating = item.rating))
        return id
    }
    @androidx.room.Transaction
    suspend fun rateWithReview(id: Int, rating: Int, date: Long) {
        val item = getRestaurantById(id) ?: return
        saveWithReview(item.copy(rating = rating, reviewDate = date))
    }


    @Insert
    suspend fun insertRestaurant(restaurant: RestaurantEntity): Long

    @Update
    suspend fun updateRestaurant(restaurant: RestaurantEntity)

    @Delete
    suspend fun deleteRestaurant(restaurant: RestaurantEntity)

    @Query("SELECT * FROM restaurants ORDER BY name ASC")
    fun getAllRestaurants(): Flow<List<RestaurantEntity>>

    @Query("SELECT * FROM restaurants WHERE name = :name LIMIT 1")
    suspend fun getRestaurantByName(name: String): RestaurantEntity?

    @Query("DELETE FROM restaurants WHERE id = :id")
    suspend fun deleteRestaurantById(id: Int)

    @Query("UPDATE restaurants SET rating = :rating, reviewDate = :date WHERE id = :id")
    suspend fun updateRating(id: Int, rating: Int, date: Long)

    @Query("SELECT * FROM restaurants WHERE id = :id")
    suspend fun getRestaurantById(id: Int): RestaurantEntity?
}
