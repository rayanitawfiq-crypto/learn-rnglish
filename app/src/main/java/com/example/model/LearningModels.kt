package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class NativeLanguage(
    val code: String,
    val nativeLabel: String,
    val shortLabel: String
) {
    BADINI("badini", "کوردی (بادینی)", "بادینی"),
    SORANI("sorani", "کوردی (سۆرانی)", "سۆرانی"),
    ARABIC("arabic", "العربية", "عربي");

    companion object {
        fun fromCode(raw: String?): NativeLanguage =
            entries.firstOrNull { it.code == raw } ?: BADINI
    }
}

enum class CefrLevel(val code: String, val order: Int) {
    A0("A0", 0),
    A1("A1", 1),
    A2("A2", 2),
    B1("B1", 3),
    B2("B2", 4),
    C1("C1", 5);

    companion object {
        fun fromCode(raw: String?): CefrLevel =
            entries.firstOrNull { it.code == raw } ?: A1
    }
}

enum class ThemeMode(val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromCode(raw: String?): ThemeMode =
            entries.firstOrNull { it.code == raw } ?: SYSTEM
    }
}

enum class DailyGoalPace(val xpPerDay: Int, val minutesPerDay: Int, val key: String) {
    CASUAL(15, 5, "pace_casual"),
    REGULAR(30, 10, "pace_regular"),
    SERIOUS(50, 15, "pace_serious"),
    INTENSE(80, 20, "pace_intense");

    companion object {
        fun fromXp(xp: Int): DailyGoalPace =
            entries.firstOrNull { it.xpPerDay == xp } ?: REGULAR
    }
}

enum class PictureVocabKind {
    TEA,
    COFFEE,
    SUGAR,
    MILK,
    WATER,
    FRIEND,
    TEACHER,
    BOOK
}

enum class PhonicsCategory {
    VOWEL,
    CONSONANT
}

data class PhonicsSound(
    val id: String,
    val ipa: String,
    val exampleWord: String,
    val highlightSegment: String,
    val category: PhonicsCategory
)

enum class SubscriptionPlan(val code: String) {
    BASIC("basic"),
    PRO("pro");

    companion object {
        fun fromCode(raw: String?): SubscriptionPlan =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: BASIC
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val nativeLanguage: String = NativeLanguage.BADINI.code,
    val currentLevel: String = CefrLevel.A1.code,
    val placementCompleted: Boolean = false,
    val xp: Long = 0L,
    val streakDays: Long = 0L,
    val lastPracticeDay: String? = null,
    val weeklyDaysMask: Long = 0L,
    val themeMode: String = ThemeMode.SYSTEM.code,
    val photoBase64: String? = null,
    val plan: String = SubscriptionPlan.BASIC.code,
    val banned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun languageEnum(): NativeLanguage = NativeLanguage.fromCode(nativeLanguage)
    fun levelEnum(): CefrLevel = CefrLevel.fromCode(currentLevel)
    fun themeEnum(): ThemeMode = ThemeMode.fromCode(themeMode)
    fun planEnum(): SubscriptionPlan = SubscriptionPlan.fromCode(plan)

    fun toCreateMap(): Map<String, Any> {
        val raw = mutableMapOf<String, Any?>(
            "userId" to userId,
            "email" to email.trim().take(160),
            "displayName" to displayName.take(60).ifBlank { "Learner" },
            "nativeLanguage" to languageEnum().code,
            "currentLevel" to levelEnum().code,
            "placementCompleted" to placementCompleted,
            "xp" to xp.coerceAtLeast(0L),
            "streakDays" to streakDays.coerceAtLeast(0L),
            "lastPracticeDay" to lastPracticeDay?.take(20),
            "weeklyDaysMask" to weeklyDaysMask.coerceIn(0L, 127L),
            "themeMode" to themeEnum().code,
            "photoBase64" to photoBase64?.take(99_000),
            "plan" to SubscriptionPlan.BASIC.code,
            "banned" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class LessonProgress(
    @DocumentId val id: String = "",
    val lessonId: String = "",
    val unitId: String = "",
    val level: String = CefrLevel.A1.code,
    val stars: Long = 0L,
    val bestScore: Long = 0L,
    val xpEarned: Long = 0L,
    val completedCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SpeakingAttempt(
    @DocumentId val id: String = "",
    val promptText: String = "",
    val score: Long = 0L,
    val mispronouncedSounds: List<String> = emptyList(),
    val advice: String = "",
    val language: String = NativeLanguage.BADINI.code,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val nativeLanguage: String = NativeLanguage.BADINI.code,
    val currentLevel: String = CefrLevel.A1.code,
    val xp: Long = 0L,
    val streakDays: Long = 0L,
    val photoBase64: String? = null,
    val online: Boolean = false,
    val plan: String = SubscriptionPlan.BASIC.code,
    val banned: Boolean = false,
    @ServerTimestamp val lastSeenAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun languageEnum(): NativeLanguage = NativeLanguage.fromCode(nativeLanguage)
    fun levelEnum(): CefrLevel = CefrLevel.fromCode(currentLevel)
    fun planEnum(): SubscriptionPlan = SubscriptionPlan.fromCode(plan)
}

@Keep
@IgnoreExtraProperties
data class SupportRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val displayName: String = "",
    val requestedPlan: String = SubscriptionPlan.PRO.code,
    val note: String = "",
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Friendship(
    @DocumentId val id: String = "",
    val pairId: String = "",
    val memberUids: List<String> = emptyList(),
    val requesterId: String = "",
    val recipientId: String = "",
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun isAccepted(): Boolean = status == "accepted"
    fun isPending(): Boolean = status == "pending"
    fun peerUid(currentUid: String): String =
        if (requesterId == currentUid) recipientId else requesterId
}

enum class MessageDeliveryStatus(val code: String) {
    SENT("SENT"),
    DELIVERED("DELIVERED"),
    SEEN("SEEN");

    companion object {
        fun fromCode(raw: String?): MessageDeliveryStatus =
            entries.firstOrNull { it.code == raw } ?: SENT
    }
}

@Keep
@IgnoreExtraProperties
data class ChatRoom(
    @DocumentId val id: String = "",
    val pairId: String = "",
    val memberUids: List<String> = emptyList(),
    val lastMessageText: String = "",
    val lastSenderId: String = "",
    val lastMessageStatus: String = MessageDeliveryStatus.SENT.code,
    val unreadForUid: String? = null,
    val unreadCount: Long = 0L,
    @ServerTimestamp val lastMessageAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun peerUid(currentUid: String): String =
        memberUids.firstOrNull { it != currentUid }.orEmpty()

    fun statusEnum(): MessageDeliveryStatus = MessageDeliveryStatus.fromCode(lastMessageStatus)
}

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val pairId: String = "",
    val memberUids: List<String> = emptyList(),
    val senderId: String = "",
    val recipientId: String = "",
    val text: String = "",
    val status: String = MessageDeliveryStatus.SENT.code,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val deliveredAt: Timestamp? = null,
    @ServerTimestamp val seenAt: Timestamp? = null
) {
    fun statusEnum(): MessageDeliveryStatus = MessageDeliveryStatus.fromCode(status)
}

fun friendPairId(uidA: String, uidB: String): String =
    if (uidA < uidB) "${uidA}_${uidB}" else "${uidB}_${uidA}"

/**
 * Exactly 4 translation languages (English, Arabic, Turkish, and the learner's Kurdish dialect).
 * Excludes the detected source language of the message so the same language isn't listed redundantly.
 */
enum class TranslationTarget(val code: String, val labelKey: String) {
    ENGLISH("english", "trans_lang_english"),
    ARABIC("arabic", "trans_lang_arabic"),
    TURKISH("turkish", "trans_lang_turkish"),
    KURDISH("kurdish", "trans_lang_kurdish");

    companion object {
        private val KURDISH_SPECIFIC_CHARS = setOf(
            '\u06D5', '\u06CC', '\u06A9', '\u06AF', '\u067E', '\u0686',
            '\u0698', '\u06A4', '\u06CE', '\u06C6', '\u0695', '\u06B5', '\u06BE'
        )
        private val TURKISH_SPECIFIC_CHARS = setOf(
            'ğ', 'Ğ', 'ü', 'Ü', 'ş', 'Ş', 'ı', 'İ', 'ö', 'Ö', 'ç', 'Ç'
        )

        fun detectSourceLanguage(text: String): TranslationTarget? {
            if (text.isBlank()) return null
            if (text.any { it in KURDISH_SPECIFIC_CHARS }) return KURDISH
            if (text.any { it in '\u0621'..'\u064A' }) return ARABIC
            if (text.any { it in TURKISH_SPECIFIC_CHARS }) return TURKISH
            if (text.any { it in 'a'..'z' || it in 'A'..'Z' }) return ENGLISH
            return null
        }

        fun availableTargetsFor(messageText: String): List<TranslationTarget> {
            val detected = detectSourceLanguage(messageText)
            return if (detected != null) {
                entries.filter { it != detected }
            } else {
                entries.toList()
            }
        }
    }
}

data class SpeakingFeedback(
    val score: Int,
    val mispronouncedSounds: List<String>,
    val phoneticTip: String,
    val advice: String
)

enum class ExerciseType {
    PICTURE_CHOICE,
    MEANING,
    LISTENING,
    SPELLING,
    SENTENCE_BUILDING,
    SPEAKING
}

sealed interface ExerciseItem {
    val id: String
    val type: ExerciseType
    val promptKey: String
    val englishTarget: String
}

data class PictureChoiceOption(
    val id: String,
    val labelKey: String,
    val visual: PictureVocabKind
)

data class PictureChoiceExercise(
    override val id: String,
    override val promptKey: String,
    override val englishTarget: String,
    val isNewWord: Boolean,
    val options: List<PictureChoiceOption>,
    val correctOptionId: String
) : ExerciseItem {
    override val type: ExerciseType = ExerciseType.PICTURE_CHOICE
}

data class MeaningExercise(
    override val id: String,
    override val promptKey: String,
    override val englishTarget: String,
    val askEnglishToNative: Boolean,
    val optionsKeys: List<String>,
    val correctOptionKey: String,
    val englishOptions: List<String> = emptyList(),
    val correctEnglishOption: String = ""
) : ExerciseItem {
    override val type: ExerciseType = ExerciseType.MEANING
}

data class ListeningExercise(
    override val id: String,
    override val promptKey: String,
    override val englishTarget: String,
    val sentencePrefix: String,
    val sentenceSuffix: String,
    val wordChoices: List<String>,
    val correctWord: String
) : ExerciseItem {
    override val type: ExerciseType = ExerciseType.LISTENING
}

data class SpellingExercise(
    override val id: String,
    override val promptKey: String,
    override val englishTarget: String,
    val meaningKey: String,
    val hint: String
) : ExerciseItem {
    override val type: ExerciseType = ExerciseType.SPELLING
}

data class SentenceBuildingExercise(
    override val id: String,
    override val promptKey: String,
    override val englishTarget: String,
    val meaningKey: String,
    val distractorWords: List<String>
) : ExerciseItem {
    override val type: ExerciseType = ExerciseType.SENTENCE_BUILDING
}

data class SpeakingExercise(
    override val id: String,
    override val promptKey: String,
    override val englishTarget: String,
    val meaningKey: String,
    val phoneticGuide: String
) : ExerciseItem {
    override val type: ExerciseType = ExerciseType.SPEAKING
}

data class LessonDefinition(
    val id: String,
    val unitId: String,
    val level: CefrLevel,
    val orderIndex: Int,
    val titleKey: String,
    val subtitleKey: String,
    val xpReward: Int,
    val exercises: List<ExerciseItem>
)

data class UnitDefinition(
    val id: String,
    val level: CefrLevel,
    val titleKey: String,
    val descriptionKey: String,
    val lessons: List<LessonDefinition>,
    val isPlayableNow: Boolean
)

data class PlacementQuestion(
    val id: String,
    val targetLevel: CefrLevel,
    val questionKey: String,
    val englishPrompt: String,
    val options: List<PlacementOption>,
    val correctOptionId: String
)

data class PlacementOption(
    val id: String,
    val englishText: String? = null,
    val translationKey: String? = null
)

data class SpeakingPromptCard(
    val id: String,
    val level: CefrLevel,
    val englishText: String,
    val meaningKey: String,
    val phoneticGuide: String
)

data class VipTutorReply(
    val heardTranscript: String,
    val detectedLanguage: String,
    val hasMistake: Boolean,
    val mistakeReason: String,
    val correctedEnglish: String,
    val teacherReplyEnglish: String,
    val teacherReplyNative: String
)

data class VipChatMessage(
    val id: String,
    val isUser: Boolean,
    val userText: String = "",
    val reply: VipTutorReply? = null,
    val timestampMs: Long = System.currentTimeMillis()
)

object VipAccessPolicy {
    const val DAILY_LIMIT_SECONDS: Int = 10 * 60 // 10 minutes per day
    const val ADMIN_EMAIL: String = "rayanitawfiq@gmail.com"

    fun isAdmin(email: String?): Boolean =
        email?.trim()?.lowercase() == ADMIN_EMAIL

    fun isVipTutorUnlocked(email: String?): Boolean = isAdmin(email)

    fun isVipTutorUnlocked(profile: UserProfile?, email: String?): Boolean {
        if (isAdmin(email)) return true
        if (profile == null || profile.banned) return false
        return profile.planEnum() == SubscriptionPlan.PRO
    }
}

