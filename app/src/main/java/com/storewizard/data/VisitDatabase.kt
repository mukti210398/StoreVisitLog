package com.storewizard.data

import androidx.room.*
import com.storewizard.domain.*
import kotlinx.coroutines.flow.Flow

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val migration1To2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE visits ADD COLUMN sequenceNumber INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE visits ADD COLUMN retried INTEGER NOT NULL DEFAULT 0")
    }
}

@Entity(tableName = "visits")
data class VisitEntity(
    @PrimaryKey val id: String,
    val shopName: String,
    val outcome: String,
    val note: String,
    val createdAt: Long,
    val syncStatus: String,
    @ColumnInfo(defaultValue = "0") val sequenceNumber: Long = 0,
    @ColumnInfo(defaultValue = "0") val retried: Boolean = false
) {
    fun toDomain() = Visit(id, shopName, VisitOutcome.valueOf(outcome), note,
        createdAt, SyncStatus.valueOf(syncStatus))
}

@Dao
interface VisitDao {
    @Query("SELECT * FROM visits WHERE createdAt >= :start AND createdAt < :end ORDER BY createdAt DESC")
    fun observeBetween(start: Long, end: Long): Flow<List<VisitEntity>>
    @Transaction
    suspend fun insertNext(visit: VisitEntity) {
        insert(visit.copy(sequenceNumber = lastSequence() + 1))
    }

    @Query("SELECT COALESCE(MAX(sequenceNumber), 0) FROM visits")
    suspend fun lastSequence(): Long

    @Query("UPDATE visits SET retried = 1, syncStatus = 'PENDING' WHERE id = :id AND syncStatus = 'FAILED'")
    suspend fun requestRetry(id: String): Int

    @Insert suspend fun insert(visit: VisitEntity)
    @Query("SELECT * FROM visits WHERE id = :id") suspend fun get(id: String): VisitEntity?
    @Query("UPDATE visits SET syncStatus = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)
    @Query("SELECT id FROM visits WHERE syncStatus = 'PENDING'")
    suspend fun pendingIds(): List<String>
}

@Database(entities = [VisitEntity::class], version = 2, exportSchema = false)
abstract class VisitDatabase : RoomDatabase() {
    abstract fun visitDao(): VisitDao
}
