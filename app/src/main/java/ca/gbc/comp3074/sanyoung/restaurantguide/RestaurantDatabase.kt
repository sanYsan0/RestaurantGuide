package ca.gbc.comp3074.sanyoung.restaurantguide

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [RestaurantEntity::class, UserEntity::class, ReviewEntity::class],
    version = 3,
    exportSchema = false
)
abstract class RestaurantDatabase : RoomDatabase(){
    abstract fun restaurantDao(): RestaurantDao

    companion object {
        @Volatile
        private var INSTANCE: RestaurantDatabase? = null
        fun getDatabase(context: Context): RestaurantDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RestaurantDatabase::class.java,
                    "restaurant_database"
                ).setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                     .addMigrations(object : androidx.room.migration.Migration(1, 2) {
                        override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                            db.execSQL("ALTER TABLE restaurants ADD COLUMN dateAdded INTEGER NOT NULL DEFAULT 0")
                            db.execSQL("ALTER TABLE restaurants ADD COLUMN reviewDate INTEGER NOT NULL DEFAULT 0")
                            db.execSQL("ALTER TABLE restaurants ADD COLUMN price TEXT NOT NULL DEFAULT ''")
                        }
                    }, object : androidx.room.migration.Migration(2, 3) {
                        override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                            db.execSQL("CREATE TABLE IF NOT EXISTS users (userId INTEGER NOT NULL PRIMARY KEY, username TEXT NOT NULL, email TEXT NOT NULL, dateJoined INTEGER NOT NULL)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS reviews (reviewId INTEGER NOT NULL PRIMARY KEY, restaurantId INTEGER NOT NULL, userId INTEGER NOT NULL, comment TEXT NOT NULL, reviewDate INTEGER NOT NULL, rating INTEGER NOT NULL, FOREIGN KEY(restaurantId) REFERENCES restaurants(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(userId) REFERENCES users(userId) ON UPDATE NO ACTION ON DELETE NO ACTION)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS index_reviews_restaurantId ON reviews(restaurantId)")
                            db.execSQL("CREATE INDEX IF NOT EXISTS index_reviews_userId ON reviews(userId)")
                            db.execSQL("INSERT INTO users VALUES (1, 'Local user', '', 0)")
                            db.execSQL("INSERT INTO reviews SELECT id, id, 1, notes, reviewDate, rating FROM restaurants")
                        }
                    }).build()

                INSTANCE = instance

                instance
            }
        }
    }
}