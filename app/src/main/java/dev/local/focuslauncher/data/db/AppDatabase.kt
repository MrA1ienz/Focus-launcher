// AppDatabase.kt - Room database: per-app cooldown records for the usage limit (Phase 8).

package dev.local.focuslauncher.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "app_cooldowns")
data class AppCooldown(
    @PrimaryKey val packageName: String,
    val cooldownUntilMillis: Long,
)

@Dao
interface CooldownDao {
    @Query("SELECT * FROM app_cooldowns WHERE packageName = :pkg")
    suspend fun get(pkg: String): AppCooldown?

    @Query("SELECT * FROM app_cooldowns")
    fun all(): Flow<List<AppCooldown>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(cooldown: AppCooldown)

    @Query("DELETE FROM app_cooldowns WHERE packageName = :pkg")
    suspend fun delete(pkg: String)

    @Query("DELETE FROM app_cooldowns")
    suspend fun clearAll()
}

@Database(entities = [AppCooldown::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cooldownDao(): CooldownDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, AppDatabase::class.java, "focuslauncher.db"
            ).fallbackToDestructiveMigration().build().also { instance = it }
        }
    }
}
