package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProfileEntity::class,
        SyllabusOverrideEntity::class,
        TestAttemptEntity::class,
        TestAnswerEntity::class,
        DoubtCacheEntity::class,
        AiJobEntity::class,
        AdUnlockEntity::class,
        ReferralUnlockEntity::class,
        UpiPaymentEntity::class,
        SubscriptionEntity::class,
        ReferralEntity::class,
        SavedGuessSheetEntity::class,
        SavedChapterPackEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studyDao(): StudyDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "copynotes_ncert.db",
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
