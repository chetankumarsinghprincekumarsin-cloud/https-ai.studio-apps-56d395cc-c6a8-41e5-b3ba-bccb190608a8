package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {
    // Profile
    @Query("SELECT * FROM profiles LIMIT 1")
    fun observeProfile(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profiles LIMIT 1")
    suspend fun getProfile(): ProfileEntity?

    @Query("SELECT * FROM profiles WHERE phoneNumber = :phone LIMIT 1")
    suspend fun findProfileByPhone(phone: String): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: ProfileEntity)

    // Syllabus Overrides (Admin Panel)
    @Query("SELECT * FROM syllabus_overrides")
    fun observeSyllabusOverrides(): Flow<List<SyllabusOverrideEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSyllabusOverride(override: SyllabusOverrideEntity)

    // Test Attempts & Auto-saved Answers
    @Query("SELECT * FROM test_attempts WHERE userId = :userId ORDER BY updatedAt DESC")
    fun observeTestAttempts(userId: String): Flow<List<TestAttemptEntity>>

    @Query("SELECT * FROM test_attempts WHERE userId = :userId AND testId = :testId LIMIT 1")
    suspend fun getAttemptForTest(userId: String, testId: String): TestAttemptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttempt(attempt: TestAttemptEntity)

    @Query("SELECT * FROM test_answers WHERE attemptId = :attemptId")
    fun observeAnswersForAttempt(attemptId: String): Flow<List<TestAnswerEntity>>

    @Query("SELECT * FROM test_answers WHERE attemptId = :attemptId")
    suspend fun getAnswersForAttempt(attemptId: String): List<TestAnswerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAnswer(answer: TestAnswerEntity)

    // Doubt Cache
    @Query("SELECT * FROM doubt_cache ORDER BY createdAt DESC LIMIT 30")
    fun observeDoubtHistory(): Flow<List<DoubtCacheEntity>>

    @Query("SELECT * FROM doubt_cache WHERE normalizedKey = :key LIMIT 1")
    suspend fun findCachedDoubt(key: String): DoubtCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoubtCache(entry: DoubtCacheEntity)

    // AI Jobs Auto-Pilot
    @Query("SELECT * FROM ai_jobs ORDER BY createdAt DESC")
    fun observeAiJobs(): Flow<List<AiJobEntity>>

    @Query("SELECT * FROM ai_jobs WHERE status = 'pending' AND retryCount < 3 ORDER BY createdAt ASC LIMIT 1")
    suspend fun getNextPendingJob(): AiJobEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAiJob(job: AiJobEntity)

    // Ad Unlocks (24h expiry)
    @Query("SELECT * FROM ad_unlocks WHERE userId = :userId")
    fun observeAdUnlocks(userId: String): Flow<List<AdUnlockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAdUnlock(unlock: AdUnlockEntity)

    // Referral Unlocks & Records
    @Query("SELECT * FROM referral_unlocks WHERE userId = :userId")
    fun observeReferralUnlocks(userId: String): Flow<List<ReferralUnlockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReferralUnlock(unlock: ReferralUnlockEntity)

    @Query("SELECT * FROM referrals WHERE ownerUserId = :userId ORDER BY createdAt DESC")
    fun observeReferrals(userId: String): Flow<List<ReferralEntity>>

    @Query("SELECT * FROM referrals WHERE referredPhone = :phone LIMIT 1")
    suspend fun findReferralByPhone(phone: String): ReferralEntity?

    @Query("SELECT * FROM referrals WHERE deviceHash = :deviceHash LIMIT 1")
    suspend fun findReferralByDevice(deviceHash: String): ReferralEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReferral(record: ReferralEntity)

    // UPI Payments & Subscriptions
    @Query("SELECT * FROM upi_payments WHERE userId = :userId ORDER BY createdAt DESC")
    fun observePayments(userId: String): Flow<List<UpiPaymentEntity>>

    @Query("SELECT * FROM upi_payments WHERE utrNumber = :utr LIMIT 1")
    suspend fun findPaymentByUtr(utr: String): UpiPaymentEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPayment(payment: UpiPaymentEntity)

    @Query("SELECT * FROM subscriptions WHERE userId = :userId LIMIT 1")
    fun observeSubscription(userId: String): Flow<SubscriptionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubscription(subscription: SubscriptionEntity)

    // AI-Generated Guess Sheets
    @Query("SELECT * FROM saved_guess_sheets")
    fun observeSavedGuessSheets(): Flow<List<SavedGuessSheetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedGuessSheet(sheet: SavedGuessSheetEntity)

    // AI-Generated Complete Chapter Packs (Line-by-Line, Formula Notes, All Q&A, 10-Yr PYQ, Model Set)
    @Query("SELECT * FROM saved_chapter_packs")
    fun observeSavedChapterPacks(): Flow<List<SavedChapterPackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedChapterPack(pack: SavedChapterPackEntity)
}
