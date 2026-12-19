package com.storewizard.data

import androidx.room.*
import com.storewizard.domain.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "visits")
data class VisitEntity(
    @PrimaryKey val id: String,
    val shopName: String,
    val outcome: String,
    val note: String,
    val createdAt: Long,
    val syncStatus: String
) {
    fun toDomain() = Visit(id, shopName, VisitOutcome.valueOf(outcome), note,
        createdAt, SyncStatus.valueOf(syncStatus))
}

@Dao
interface VisitDao {
    @Query("SELECT * FROM visits WHERE createdAt >= :start AND createdAt < :end ORDER BY createdAt DESC")
    fun observeBetween(start: Long, end: Long): Flow<List<VisitEntity>>
    @Insert suspend fun insert(visit: VisitEntity)
    @Query("SELECT * FROM visits WHERE id = :id") suspend fun get(id: String): VisitEntity?
    @Query("UPDATE visits SET syncStatus = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)
    @Query("SELECT id FROM visits WHERE syncStatus = 'PENDING'")
    suspend fun pendingIds(): List<String>
}

@Database(entities = [VisitEntity::class], version = 1, exportSchema = false)
abstract class VisitDatabase : RoomDatabase() {
    abstract fun visitDao(): VisitDao
}
