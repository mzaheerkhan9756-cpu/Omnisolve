package com.example.data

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

@Entity(tableName = "solver_history")
data class SolverHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subjectName: String,
    val gradeLevelName: String,
    val topicTitle: String,
    val problemText: String,
    val givenData: String,
    val formulaUsed: String,
    val stepsJson: String,
    val finalAnswer: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface SolverHistoryDao {
    @Query("SELECT * FROM solver_history ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<SolverHistoryEntity>>

    @Query("SELECT COUNT(*) FROM solver_history")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SolverHistoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SolverHistoryEntity>)

    @Query("DELETE FROM solver_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM solver_history")
    suspend fun clearAll()
}

@Database(entities = [SolverHistoryEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun solverHistoryDao(): SolverHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "omnisolve_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
