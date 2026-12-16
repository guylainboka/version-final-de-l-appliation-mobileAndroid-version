package com.example.data.local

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

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val phone: String,
    val email: String,
    val commune: String,
    val defaultAnonymous: Boolean,
    val pinHash: String,
    val createdAt: Long,
    val profileCompleted: Boolean,
    val citizenCardId: String,
    val dateOfBirth: String,
    val placeOfBirth: String,
    val docType: String,
    val docNumber: String,
    val nationality: String,
    val profession: String,
    val address: String,
    val city: String,
    val emergencyContact: String,
    val photoUri: String,
    val biometricEnabled: Boolean,
    val language: String
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey val id: String,
    val reference: String,
    val category: String,
    val description: String,
    val location: String,
    val latitude: Double?,
    val longitude: Double?,
    val timestamp: String,
    val createdAt: Long,
    val status: String,
    val filterKey: String,
    val anonymous: Boolean,
    val reporterId: String?,
    val reporterName: String?,
    val reporterPhone: String?,
    val attachmentsJson: String,
    val etaMinutes: Int?,
    val patrolUnit: String?,
    val assignedStationId: String?,
    val validatedBy: String?,
    val validationNotes: String?,
    val isSos: Boolean,
    val silentAlert: Boolean,
    val notifiedContactsJson: String
)

@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey val id: String,
    val reference: String,
    val type: String,
    val location: String,
    val description: String,
    val date: String,
    val createdAt: Long,
    val status: String,
    val attachmentsJson: String,
    val assignedStation: String,
    val citizenId: String,
    val citizenName: String,
    val citizenPhone: String
)

@Entity(tableName = "official_alerts")
data class OfficialAlertEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val categoryLabel: String,
    val summary: String,
    val fullDetails: String,
    val location: String,
    val createdAt: Long,
    val timeAgo: String,
    val icon: String,
    val priority: String,
    val publishedBy: String
)

@Entity(tableName = "stations")
data class StationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val address: String,
    val commune: String,
    val phone: String,
    val hours: String,
    val isFavorite: Boolean,
    val latitude: Double?,
    val longitude: Double?,
    val operationalStatus: String,
    val activeUnits: Int
)

@Entity(tableName = "verifiable_documents")
data class VerifiableDocumentEntity(
    @PrimaryKey val number: String,
    val type: String,
    val holderName: String,
    val issuedBy: String,
    val issuedDate: String,
    val status: String,
    val createdAt: Long
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val reportId: String?,
    val citizenId: String?,
    val sender: String,
    val senderName: String,
    val text: String,
    val time: String,
    val createdAt: Long
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val body: String,
    val time: String,
    val createdAt: Long,
    val read: Boolean,
    val targetScreen: String?
)

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUser(id: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    suspend fun getByPhone(phone: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getByEmail(email: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)
}

@Dao
interface ReportDao {
    @Query("SELECT * FROM reports WHERE reporterId = :userId ORDER BY createdAt DESC")
    fun observeUserReports(userId: String): Flow<List<ReportEntity>>

    @Query("SELECT * FROM reports WHERE status IN ('Confirmée', 'Intervention en cours', 'Affectée à une équipe', 'Nouvelle') ORDER BY createdAt DESC LIMIT 50")
    fun observePublicMapReports(): Flow<List<ReportEntity>>

    @Query("SELECT COUNT(*) FROM reports WHERE reporterId IS NULL")
    suspend fun countSeedReports(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(report: ReportEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(reports: List<ReportEntity>)
}

@Dao
interface ComplaintDao {
    @Query("SELECT * FROM complaints WHERE citizenId = :userId ORDER BY createdAt DESC")
    fun observeUserComplaints(userId: String): Flow<List<ComplaintEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(complaint: ComplaintEntity)
}

@Dao
interface OfficialAlertDao {
    @Query("SELECT * FROM official_alerts ORDER BY createdAt DESC")
    fun observeAlerts(): Flow<List<OfficialAlertEntity>>

    @Query("SELECT COUNT(*) FROM official_alerts")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(alerts: List<OfficialAlertEntity>)
}

@Dao
interface StationDao {
    @Query("SELECT * FROM stations ORDER BY name ASC")
    fun observeStations(): Flow<List<StationEntity>>

    @Query("SELECT * FROM stations ORDER BY name ASC")
    suspend fun getAll(): List<StationEntity>

    @Query("SELECT COUNT(*) FROM stations")
    suspend fun count(): Int

    @Query("UPDATE stations SET isFavorite = :favorite WHERE id = :stationId")
    suspend fun setFavorite(stationId: String, favorite: Boolean)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(stations: List<StationEntity>)
}

@Dao
interface VerifiableDocumentDao {
    @Query("SELECT * FROM verifiable_documents WHERE UPPER(number) = UPPER(:number) LIMIT 1")
    suspend fun findByNumber(number: String): VerifiableDocumentEntity?

    @Query("SELECT COUNT(*) FROM verifiable_documents")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(doc: VerifiableDocumentEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(docs: List<VerifiableDocumentEntity>)
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages WHERE citizenId = :userId ORDER BY createdAt ASC")
    fun observeMessages(userId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ChatMessageEntity)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeNotifications(userId: String): Flow<List<NotificationEntity>>

    @Query("UPDATE notifications SET read = 1 WHERE id = :id")
    suspend fun markRead(id: String)

    @Query("UPDATE notifications SET read = 1 WHERE userId = :userId")
    suspend fun markAllRead(userId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity)
}

@Database(
    entities = [
        UserEntity::class,
        ReportEntity::class,
        ComplaintEntity::class,
        OfficialAlertEntity::class,
        StationEntity::class,
        VerifiableDocumentEntity::class,
        ChatMessageEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PncDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun reportDao(): ReportDao
    abstract fun complaintDao(): ComplaintDao
    abstract fun officialAlertDao(): OfficialAlertDao
    abstract fun stationDao(): StationDao
    abstract fun verifiableDocumentDao(): VerifiableDocumentDao
    abstract fun chatDao(): ChatDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: PncDatabase? = null

        fun getInstance(context: Context): PncDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PncDatabase::class.java,
                    "pnc_alerte.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
