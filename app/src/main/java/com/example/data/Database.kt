package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String, // Login username (e.g., student ID or teacher code)
    val name: String,
    val role: String, // "STUDENT", "TEACHER", "ADMIN"
    val password: String,
    val major: String = "", // E.g., کامپیوتر, حسابداری
    val gradeLevel: String = "" // E.g., دهم, یازدهم, دوازدهم
)

@Entity(tableName = "grades")
data class GradeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: String,
    val studentName: String,
    val subjectName: String,
    val score: Double,
    val term: String, // "مستمر نوبت اول", "نوبت اول", "مستمر نوبت دوم", "نوبت دوم"
    val date: String, // E.g., "1405/04/02"
    val addedByTeacherId: String
)

@Entity(tableName = "schedules")
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val major: String, // کامپیوتر, حسابداری
    val gradeLevel: String, // دهم, یازدهم, دوازدهم
    val dayOfWeek: String, // شنبه, یکشنبه...
    val timeSlot: String, // E.g., 08:00 - 09:30
    val subjectName: String,
    val teacherName: String
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderId: String,
    val senderName: String,
    val senderRole: String, // "STUDENT", "TEACHER", "ADMIN"
    val receiverId: String, // "ADMIN", "ALL_STUDENTS", "ALL_TEACHERS", or specific userId
    val receiverName: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "suggestions")
data class SuggestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String, // "ناشناس" or name
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = :role")
    fun getUsersAsFlow(role: String): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE role = 'STUDENT'")
    suspend fun getAllStudents(): List<UserEntity>

    @Query("SELECT * FROM users WHERE role = 'TEACHER'")
    suspend fun getAllTeachers(): List<UserEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Delete
    suspend fun deleteUser(user: UserEntity)

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUserById(userId: String)
}

@Dao
interface GradeDao {
    @Query("SELECT * FROM grades WHERE studentId = :studentId ORDER BY id DESC")
    fun getGradesForStudent(studentId: String): Flow<List<GradeEntity>>

    @Query("SELECT * FROM grades ORDER BY id DESC")
    fun getAllGrades(): Flow<List<GradeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrade(grade: GradeEntity)

    @Delete
    suspend fun deleteGrade(grade: GradeEntity)

    @Query("DELETE FROM grades WHERE id = :gradeId")
    suspend fun deleteGradeById(gradeId: Int)
}

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedules WHERE major = :major AND gradeLevel = :gradeLevel")
    fun getScheduleForClass(major: String, gradeLevel: String): Flow<List<ScheduleEntity>>

    @Query("SELECT * FROM schedules")
    fun getAllSchedules(): Flow<List<ScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: ScheduleEntity)

    @Query("DELETE FROM schedules WHERE id = :id")
    suspend fun deleteScheduleById(id: Int)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE senderId = :userId OR receiverId = :userId OR receiverId = 'ALL' OR (receiverId = 'ALL_STUDENTS' AND :role = 'STUDENT') OR (receiverId = 'ALL_TEACHERS' AND :role = 'TEACHER') ORDER BY timestamp ASC")
    fun getMessagesForUser(userId: String, role: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)
}

@Dao
interface SuggestionDao {
    @Query("SELECT * FROM suggestions ORDER BY timestamp DESC")
    fun getAllSuggestions(): Flow<List<SuggestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSuggestion(suggestion: SuggestionEntity)

    @Query("DELETE FROM suggestions WHERE id = :id")
    suspend fun deleteSuggestionById(id: Int)
}

@Database(
    entities = [
        UserEntity::class,
        GradeEntity::class,
        ScheduleEntity::class,
        MessageEntity::class,
        SuggestionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun gradeDao(): GradeDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun messageDao(): MessageDao
    abstract fun suggestionDao(): SuggestionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: android.content.Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "papeli_school_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
