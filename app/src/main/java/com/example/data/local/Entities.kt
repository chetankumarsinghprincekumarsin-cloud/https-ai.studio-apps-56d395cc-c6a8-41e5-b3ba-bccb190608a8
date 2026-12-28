package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "profiles",
    indices = [Index(value = ["phoneNumber"], unique = true)],
)
data class ProfileEntity(
    @PrimaryKey val userId: String,
    val phoneNumber: String,
    val realName: String,
    val studyName: String,
    val boardCode: String = "BSEB",
    val classLevel: Int = 10,
    val medium: String = "hi",
    val referralCode: String,
    val verifiedInstalls: Int = 0,
    val bonusChaptersUnlocked: Int = 0,
    val aiPassExpiresAt: Long = 0L,
    val isRegistered: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "syllabus_overrides")
data class SyllabusOverrideEntity(
    @PrimaryKey val key: String, // "${board}_${classLevel}"
    val boardCode: String,
    val classLevel: Int,
    val syllabusEdition: String, // "ncf_new" | "existing_2027"
    val examYear: Int = 2027,
    val medium: String = "hi",
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "test_attempts")
data class TestAttemptEntity(
    @PrimaryKey val attemptId: String,
    val userId: String,
    val testId: String,
    val testNumber: String,
    val subject: String,
    val studyNameSnapshot: String, // Privacy rule: NEVER store realName or phoneNumber here
    val status: String, // "in_progress" | "completed"
    val obtainedMarks: Int,
    val totalMarks: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val answeredCount: Int,
    val medium: String = "hi",
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "test_answers",
    primaryKeys = ["attemptId", "questionId"],
)
data class TestAnswerEntity(
    val attemptId: String,
    val userId: String,
    val testId: String,
    val questionId: String,
    val selectedOptionIndex: Int = -1,
    val writtenAnswer: String = "",
    val isCorrect: Boolean = false,
    val marksAwarded: Int = 0,
    val medium: String = "hi",
    val savedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "doubt_cache")
data class DoubtCacheEntity(
    @PrimaryKey val normalizedKey: String,
    val questionText: String,
    val answerText: String,
    val boardCode: String,
    val classLevel: Int,
    val syllabusEdition: String,
    val providerUsed: String, // "gemini-4-hydrogen" | "gemini-3.5-flash-lite" | "cache"
    val medium: String = "hi",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "ai_jobs")
data class AiJobEntity(
    @PrimaryKey val jobId: String,
    val jobType: String, // "chapter_notes" | "monthly_test" | "annual_test" | "guess_sheet_2027"
    val boardCode: String,
    val classLevel: Int,
    val subject: String,
    val syllabusEdition: String,
    val status: String, // "pending" | "processing" | "published" | "failed"
    val retryCount: Int = 0,
    val verificationNote: String = "",
    val resultPreview: String = "",
    val medium: String = "hi",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "ad_unlocks")
data class AdUnlockEntity(
    @PrimaryKey val itemKey: String,
    val userId: String,
    val itemType: String, // "chapter" | "pdf" | "guess_sheet" | "test"
    val medium: String = "hi",
    val unlockedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long,
)

@Entity(tableName = "referral_unlocks")
data class ReferralUnlockEntity(
    @PrimaryKey val itemKey: String,
    val userId: String,
    val medium: String = "hi",
    val unlockedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "upi_payments",
    indices = [Index(value = ["utrNumber"], unique = true)],
)
data class UpiPaymentEntity(
    @PrimaryKey val paymentId: String,
    val userId: String,
    val realNameReceipt: String, // Visible ONLY on payment receipt
    val classLevel: Int,
    val baseRupees: Int,
    val uniquePaise: Int,
    val exactAmountDisplay: String,
    val utrNumber: String,
    val status: String, // "verified" | "pending"
    val medium: String = "hi",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey val userId: String,
    val classLevel: Int,
    val priceRupees: Int,
    val activatedAt: Long,
    val expiresAt: Long,
    val utrNumber: String,
    val medium: String = "hi",
)

@Entity(
    tableName = "referrals",
    indices = [Index(value = ["referredPhone"], unique = true)],
)
data class ReferralEntity(
    @PrimaryKey val referralId: String,
    val ownerUserId: String,
    val referredPhone: String,
    val deviceHash: String,
    val isVerified: Boolean = true,
    val medium: String = "hi",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "saved_guess_sheets")
data class SavedGuessSheetEntity(
    @PrimaryKey val sheetKey: String, // "${board}_${classLevel}_${subject}_${examYear}"
    val boardCode: String,
    val classLevel: Int,
    val subject: String,
    val syllabusEdition: String,
    val jsonPayload: String,
    val generatedByAi: Boolean = true,
    val medium: String = "hi",
    val examYear: Int = 2027,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "saved_chapter_packs")
data class SavedChapterPackEntity(
    @PrimaryKey val chapterKey: String, // "${board}_${classLevel}_${chapterId}"
    val boardCode: String,
    val classLevel: Int,
    val subject: String,
    val chapterTitle: String,
    val syllabusEdition: String,
    val examYear: Int,
    val jsonPayload: String,
    val medium: String = "hi",
    val updatedAt: Long = System.currentTimeMillis(),
)

