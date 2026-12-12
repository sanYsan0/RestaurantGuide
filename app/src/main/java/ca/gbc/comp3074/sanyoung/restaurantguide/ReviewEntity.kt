package ca.gbc.comp3074.sanyoung.restaurantguide
import androidx.room.*
@Entity(tableName = "users")
data class UserEntity(@PrimaryKey val userId: Int = 1, val username: String = "Local user", val email: String = "", val dateJoined: Long = System.currentTimeMillis())
@Entity(tableName = "reviews", foreignKeys = [ForeignKey(entity = RestaurantEntity::class, parentColumns = ["id"], childColumns = ["restaurantId"], onDelete = ForeignKey.CASCADE), ForeignKey(entity = UserEntity::class, parentColumns = ["userId"], childColumns = ["userId"])], indices = [Index("restaurantId"), Index("userId")])
data class ReviewEntity(@PrimaryKey val reviewId: Int, val restaurantId: Int, val userId: Int = 1, val comment: String, val reviewDate: Long, val rating: Int)
