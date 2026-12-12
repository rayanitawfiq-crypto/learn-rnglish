package com.example

import com.example.data.CurriculumData
import com.example.data.Translations
import com.example.model.CefrLevel
import com.example.model.NativeLanguage
import com.example.model.SubscriptionPlan
import com.example.model.TranslationTarget
import com.example.model.UserProfile
import com.example.model.VipAccessPolicy
import com.example.model.friendPairId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun vipTutorAccess_unlocksForAdminAndNonBannedProPlanUsers() {
        assertTrue(VipAccessPolicy.isAdmin("rayanitawfiq@gmail.com"))
        assertTrue(VipAccessPolicy.isAdmin("  RayanITawfiq@gmail.com "))
        assertFalse(VipAccessPolicy.isAdmin("rayanitawfiq@gmail.c"))
        assertFalse(VipAccessPolicy.isAdmin("other@gmail.com"))

        // Admin is unlocked even with basic profile
        val basicProfile = UserProfile(userId = "u1", plan = SubscriptionPlan.BASIC.code, banned = false)
        assertTrue(VipAccessPolicy.isVipTutorUnlocked(basicProfile, "rayanitawfiq@gmail.com"))
        assertFalse(VipAccessPolicy.isVipTutorUnlocked(basicProfile, "learner@gmail.com"))

        // Non-banned Pro user is unlocked
        val proProfile = UserProfile(userId = "u2", plan = SubscriptionPlan.PRO.code, banned = false)
        assertTrue(VipAccessPolicy.isVipTutorUnlocked(proProfile, "learner@gmail.com"))

        // Banned Pro user is locked
        val bannedProProfile = UserProfile(userId = "u3", plan = SubscriptionPlan.PRO.code, banned = true)
        assertFalse(VipAccessPolicy.isVipTutorUnlocked(bannedProProfile, "learner@gmail.com"))

        assertEquals(300, VipAccessPolicy.DAILY_LIMIT_SECONDS)
    }

    @Test
    fun curriculum_allSixCefrLevelsArePlayable() {
        assertEquals(CefrLevel.entries.size, CurriculumData.units.size)
        for (unit in CurriculumData.units) {
            assertTrue("Unit ${unit.id} should be playable", unit.isPlayableNow)
            assertTrue("Unit ${unit.id} should contain lessons", unit.lessons.isNotEmpty())
        }
    }

    @Test
    fun vipAdminAndPlanTranslations_presentForAllThreeRtlLanguages() {
        val keys = listOf(
            "nav_vip_tutor",
            "nav_admin",
            "vip_locked_title",
            "vip_contact_support_btn",
            "vip_mistake_box_title",
            "vip_teacher_greeting",
            "admin_title",
            "plan_basic",
            "plan_pro",
            "upgrade_to_pro_btn",
            "ban_user_btn",
            "unban_user_btn",
            "account_banned_title",
            "tab_friends",
            "tab_chats",
            "translate_msg_btn",
            "trans_lang_kurdish",
            "trans_lang_turkish",
            "trans_lang_arabic",
            "trans_lang_english"
        )
        for (lang in NativeLanguage.entries) {
            for (k in keys) {
                val value = Translations.uiText(k, lang)
                assertTrue("Missing translation for $k in $lang", value.isNotBlank() && value != k)
            }
        }
    }

    @Test
    fun translationTargets_excludeDetectedSourceLanguageAndLimitToFour() {
        assertEquals(4, TranslationTarget.entries.size)

        val forEnglish = TranslationTarget.availableTargetsFor("Hello, how are you today?")
        assertFalse(forEnglish.contains(TranslationTarget.ENGLISH))
        assertEquals(3, forEnglish.size)

        val forArabic = TranslationTarget.availableTargetsFor("مرحبا كيف حالك اليوم؟")
        assertFalse(forArabic.contains(TranslationTarget.ARABIC))
        assertEquals(3, forArabic.size)

        val forKurdish = TranslationTarget.availableTargetsFor("سڵاڤ تو چاوایی؟")
        assertFalse(forKurdish.contains(TranslationTarget.KURDISH))
        assertEquals(3, forKurdish.size)

        val forTurkish = TranslationTarget.availableTargetsFor("Günaydın, nasılsın?")
        assertFalse(forTurkish.contains(TranslationTarget.TURKISH))
        assertEquals(3, forTurkish.size)
    }

    @Test
    fun friendPairId_isDeterministicRegardlessOfOrder() {
        assertEquals("alice_bob", friendPairId("alice", "bob"))
        assertEquals("alice_bob", friendPairId("bob", "alice"))
    }
}
