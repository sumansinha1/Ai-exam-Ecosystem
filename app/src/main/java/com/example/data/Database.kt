package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY savedAt DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: String)

    @Query("SELECT EXISTS(SELECT * FROM bookmarks WHERE id = :id)")
    suspend fun isBookmarked(id: String): Boolean
}

@Dao
interface MistakeDao {
    @Query("SELECT * FROM mistakes ORDER BY timestamp DESC")
    fun getAllMistakes(): Flow<List<MistakeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistake(mistake: MistakeEntity)

    @Query("DELETE FROM mistakes WHERE id = :id")
    suspend fun deleteMistakeById(id: String)

    @Query("DELETE FROM mistakes")
    suspend fun clearAllMistakes()
}

@Dao
interface MockTestResultDao {
    @Query("SELECT * FROM mock_test_results ORDER BY timestamp DESC")
    fun getAllResults(): Flow<List<MockTestResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: MockTestResultEntity)

    @Query("SELECT * FROM mock_test_results WHERE id = :id")
    suspend fun getResultById(id: Int): MockTestResultEntity?
}

@Dao
interface PDFDao {
    @Query("SELECT * FROM extracted_pdfs ORDER BY timestamp DESC")
    fun getAllPDFs(): Flow<List<PDFEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPDF(pdf: PDFEntity)
}

@Dao
interface StudyPlanDao {
    @Query("SELECT * FROM study_plans ORDER BY timestamp DESC")
    fun getAllPlans(): Flow<List<StudyPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: StudyPlanEntity)

    @Query("UPDATE study_plans SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updatePlanStatus(id: Int, isCompleted: Boolean)

    @Query("DELETE FROM study_plans")
    suspend fun clearPlans()
}

@Database(
    entities = [
        BookmarkEntity::class,
        MistakeEntity::class,
        MockTestResultEntity::class,
        PDFEntity::class,
        StudyPlanEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun mistakeDao(): MistakeDao
    abstract fun mockTestResultDao(): MockTestResultDao
    abstract fun pdfDao(): PDFDao
    abstract fun studyPlanDao(): StudyPlanDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "exam_ecosystem_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
