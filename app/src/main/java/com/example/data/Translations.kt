package com.example.data

import com.example.model.NativeLanguage

/**
 * SINGLE EDITABLE TRANSLATION FILE FOR FLUENTPATH.
 *
 * Languages supported (all RTL):
 * - BADINI: Kurdish Badini in Arabic script (Behdini — never mixed with Sorani)
 * - SORANI: Kurdish Sorani in Arabic script (Central Kurdish — never mixed with Badini)
 * - ARABIC: Modern Standard Arabic
 *
 * English phrases and exercises are kept separate and always rendered LTR.
 */
data class LocalizedText(
    val badini: String,
    val sorani: String,
    val arabic: String
) {
    fun get(language: NativeLanguage): String = when (language) {
        NativeLanguage.BADINI -> badini
        NativeLanguage.SORANI -> sorani
        NativeLanguage.ARABIC -> arabic
    }
}

object Translations {

    // --- APP UI STRINGS ---
    val ui: Map<String, LocalizedText> = mapOf(
        "app_tagline" to LocalizedText(
            badini = "ئینگلیزی فێرببە ب زمانێ خویێ دایک",
            sorani = "ئینگلیزی فێرببە بە زمانی دایکت",
            arabic = "تعلّم الإنجليزية بلغتك الأم"
        ),
        "splash_subtitle" to LocalizedText(
            badini = "فێربوونا ب هێز، سادە و ب کەیف",
            sorani = "فێربوونی زیرەک و چێژبەخش",
            arabic = "تعلّم ذكي وممتع كل يوم"
        ),
        "get_started_btn" to LocalizedText(
            badini = "دەستپێبکە",
            sorani = "دەست پێ بکە",
            arabic = "ابدأ الآن"
        ),
        "already_have_account_btn" to LocalizedText(
            badini = "من هەژمارەک هەیە",
            sorani = "پێشتر هەژمارم هەیە",
            arabic = "لدي حساب بالفعل"
        ),
        "onboarding_lang_bubble" to LocalizedText(
            badini = "تە دڤێت ب کیژ زمانی ئینگلیزی فێرببی؟",
            sorani = "دەتەوێت بە چ زمانێک ئینگلیزی فێربیت؟",
            arabic = "بأي لغة تودّ تعلّم الإنجليزية؟"
        ),
        "onboarding_level_bubble" to LocalizedText(
            badini = "ئاستێ تە یێ ئینگلیزی چەندە؟",
            sorani = "ئاستی ئینگلیزیت چەندە؟",
            arabic = "ما مدى معرفتك باللغة الإنجليزية؟"
        ),
        "eng_lvl_1" to LocalizedText(
            badini = "ئەز ل ئینگلیزیێ یێ نوو مە",
            sorani = "من تازەم لە زمانی ئینگلیزی",
            arabic = "أنا حديث العهد بالإنجليزية"
        ),
        "eng_lvl_2" to LocalizedText(
            badini = "ئەز هندەک پەیڤێن سەرەتایی دزانم",
            sorani = "هەندێک وشەی سەرەتایی دەزانم",
            arabic = "أعرف بعض الكلمات الشائعة"
        ),
        "eng_lvl_3" to LocalizedText(
            badini = "ئەز دشێم ئاخفتنێن سادە بکەم",
            sorani = "دەتوانم گفتوگۆی سادە بکەم",
            arabic = "يمكنني إجراء محادثات بسيطة"
        ),
        "eng_lvl_4" to LocalizedText(
            badini = "ئەز دشێم ل سەر گەلەک بابەتان باخڤم",
            sorani = "دەتوانم لەسەر چەندین بابەت قسە بکەم",
            arabic = "يمكنني الحديث عن موضوعات متعددة"
        ),
        "eng_lvl_5" to LocalizedText(
            badini = "ئەز دشێم ب هویرکاری ل سەر پتریا بابەتان باخڤم",
            sorani = "دەتوانم بە وردی لەسەر زۆربەی بابەتەکان قسە بکەم",
            arabic = "يمكنني الحديث بشكل تفصيلي عن معظم الموضوعات"
        ),
        "onboarding_pace_bubble" to LocalizedText(
            badini = "تە دڤێت ڕۆژانە چەند دەمی بخوینی؟",
            sorani = "ڕۆژانە چەند کاتت دەوێت بۆ فێربوون؟",
            arabic = "ما وتيرة التعلّم اليومية التي تناسبك؟"
        ),
        "pace_casual" to LocalizedText(
            badini = "٥ خولەک / ڕۆژ",
            sorani = "٥ خولەک / ڕۆژ",
            arabic = "٥ دقائق يومياً"
        ),
        "pace_casual_tag" to LocalizedText(
            badini = "ئاسایی",
            sorani = "ئاسایی",
            arabic = "عادي"
        ),
        "pace_regular" to LocalizedText(
            badini = "١٠ خولەک / ڕۆژ",
            sorani = "١٠ خولەک / ڕۆژ",
            arabic = "١٠ دقائق يومياً"
        ),
        "pace_regular_tag" to LocalizedText(
            badini = "ڕێکخستی",
            sorani = "ڕێکوپێک",
            arabic = "منتظم"
        ),
        "pace_serious" to LocalizedText(
            badini = "١٥ خولەک / ڕۆژ",
            sorani = "١٥ خولەک / ڕۆژ",
            arabic = "١٥ دقيقة يومياً"
        ),
        "pace_serious_tag" to LocalizedText(
            badini = "جیددی",
            sorani = "جیددی",
            arabic = "جاد"
        ),
        "pace_intense" to LocalizedText(
            badini = "٢٠ خولەک / ڕۆژ",
            sorani = "٢٠ خولەک / ڕۆژ",
            arabic = "٢٠ دقيقة يومياً"
        ),
        "pace_intense_tag" to LocalizedText(
            badini = "چڕ",
            sorani = "چڕ",
            arabic = "مكثّف"
        ),
        "onboarding_start_bubble" to LocalizedText(
            badini = "تە دڤێت ژ کیرێ دەستپێبکەی؟",
            sorani = "دەتەوێت لە کوێوە دەست پێ بکەیت؟",
            arabic = "أين تريد البدء؟"
        ),
        "start_scratch_title" to LocalizedText(
            badini = "ژ سفرێ دەستپێبکە!",
            sorani = "لە سفرەوە دەست پێ بکە!",
            arabic = "ابدأ من الصفر!"
        ),
        "start_scratch_desc" to LocalizedText(
            badini = "ب وانەیا ئێکێ یا سادە دەستپێبکە.",
            sorani = "بە ئاسانترین وانە لە بەرنامەی ئینگلیزیدا دەست پێ بکە.",
            arabic = "قم بأداء أسهل درس في منهج الإنجليزية."
        ),
        "find_level_title" to LocalizedText(
            badini = "ئاستێ خۆ دیار بکە",
            sorani = "ئاستی خۆت دیاری بکە",
            arabic = "تحديد مستواك"
        ),
        "find_level_desc" to LocalizedText(
            badini = "تاقیکرنەکا بلەز بکە دا ئاستێ تە دیار ببیت.",
            sorani = "با بە تاقیکردنەوەیەکی خێرا ئاستەکەت دیاری بکرێت.",
            arabic = "اختبر نفسك بسرعة لنختار لك نقطة البداية."
        ),
        "recommended_badge" to LocalizedText(
            badini = "پێشنیارکری",
            sorani = "پێشنیارکراو",
            arabic = "المقترح"
        ),
        "onboarding_signin_bubble" to LocalizedText(
            badini = "پێنگاڤا دوماهیێ: هەژمارا خۆ گرێبدە دا پێشکەفتنا تە بهێتە پاراستن!",
            sorani = "هەنگاوی کۆتایی: هەژمارەکەت ببەستەرەوە بۆ پاراستنی هەموو خاڵەکانت!",
            arabic = "الخطوة الأخيرة: سجّل الدخول لحفظ نقاطك وتقدّمك للأبد!"
        ),
        "choose_language" to LocalizedText(
            badini = "زمانێ خۆ یێ سەرەکی هەلبژێرە",
            sorani = "زمانی دایکت هەڵبژێرە",
            arabic = "اختر لغتك الأساسية"
        ),
        "language_badini_desc" to LocalizedText(
            badini = "شڕۆڤە و ڕێنمایی ب تەمامی ب کوردیا بادینی",
            sorani = "ڕێنمایی تەواو بە کوردی بادینی",
            arabic = "شروحات كاملة بالكردية البادينية"
        ),
        "language_sorani_desc" to LocalizedText(
            badini = "شڕۆڤە و ڕێنمایی ب تەمامی ب کوردیا سۆرانی",
            sorani = "ڕێنمایی تەواو بە کوردی سۆرانی",
            arabic = "شروحات كاملة بالكردية السورانية"
        ),
        "language_arabic_desc" to LocalizedText(
            badini = "شڕۆڤە و ڕێنمایی ب تەمامی ب زمانێ عەرەبی",
            sorani = "ڕێنمایی تەواو بە زمانی عەرەبی",
            arabic = "شروحات كاملة باللغة العربية"
        ),
        "sign_in_title" to LocalizedText(
            badini = "بچۆ ژۆر دا پێشکەفتنا تە بهێتە پاراستن",
            sorani = "چوونەژوورەوە بۆ پاراستنی پێشکەوتنت",
            arabic = "سجّل الدخول لحفظ تقدّمك عبر أجهزتك"
        ),
        "sign_in_subtitle" to LocalizedText(
            badini = "خالێن تە، ڕۆژێن لسەرێک و ستێرێن تە ل هەمی ئامیران دێ هێنە پاراستن.",
            sorani = "خاڵەکان و ڕۆژە بەردەوامەکانت لەسەر هەموو ئامێرەکان پاشەکەوت دەبن.",
            arabic = "تُحفظ نقاطك وسلسلة أيامك وتقييمات النجوم تلقائياً في السحابة."
        ),
        "sign_in_google" to LocalizedText(
            badini = "ب گووگڵی بچۆ ژۆر",
            sorani = "چوونەژوورەوە بە گووگڵ",
            arabic = "تسجيل الدخول عبر جوجل"
        ),
        "nav_path" to LocalizedText(
            badini = "ڕێڕەو",
            sorani = "ڕێڕەو",
            arabic = "المسار"
        ),
        "nav_sounds" to LocalizedText(
            badini = "دەنگ",
            sorani = "دەنگەکان",
            arabic = "الأصوات"
        ),
        "nav_speaking" to LocalizedText(
            badini = "ئاخفتن",
            sorani = "قسەکردن",
            arabic = "التحدث"
        ),
        "nav_leaderboard" to LocalizedText(
            badini = "پلەبەندی",
            sorani = "ڕیزبەندی",
            arabic = "المتصدرون"
        ),
        "nav_profile" to LocalizedText(
            badini = "پرۆفایل",
            sorani = "پڕۆفایل",
            arabic = "حسابي"
        ),
        "sounds_title" to LocalizedText(
            badini = "وەرە دەنگێن ئینگلیزی فێربین!",
            sorani = "با دەنگەکانی ئینگلیزی فێربین!",
            arabic = "هيا نتعلّم أصوات الإنجليزية!"
        ),
        "sounds_subtitle" to LocalizedText(
            badini = "گوهێ خۆ ڕاهێنە و فێربە چاوا پیت و دەنگێن ئینگلیزی ب سادەیی بخوینی.",
            sorani = "گوێچکەت ڕابهێنە و فێربە چۆن دەنگەکانی ئینگلیزی بە جوانی دەرببڕیت.",
            arabic = "قم بتدريب أذنيك وتعلّم كيفية نطق أصوات الإنجليزية بوضوح."
        ),
        "start_sounds_drill" to LocalizedText(
            badini = "دەستپێبکە +١٠ خال",
            sorani = "دەست پێ بکە +١٠ خاڵ",
            arabic = "ابدأ التمرين +١٠"
        ),
        "vowels_section" to LocalizedText(
            badini = "پیتێن بزوێن",
            sorani = "پیتە بزوێنەکان",
            arabic = "الحروف المتحركة"
        ),
        "consonants_section" to LocalizedText(
            badini = "پیتێن نەبزوێن",
            sorani = "پیتە نەبزوێنەکان",
            arabic = "الحروف الساكنة"
        ),
        "sound_drill_prompt" to LocalizedText(
            badini = "گوهـ بدە دەنگی و پەیڤا دروست هەلبژێرە:",
            sorani = "گوێ لە دەنگەکە بگرە و وشە ڕاستەکە هەڵبژێرە:",
            arabic = "استمع للصوت واختر الكلمة المطابقة:"
        ),
        "section_unit_badge" to LocalizedText(
            badini = "پشک ١، ئێکەیا ١",
            sorani = "بەشی ١، یەکەی ١",
            arabic = "القسم ١، الوحدة ١"
        ),
        "start_node_tooltip" to LocalizedText(
            badini = "دەستپێبکە",
            sorani = "دەست پێ بکە",
            arabic = "ابدأ"
        ),
        "guidebook_title" to LocalizedText(
            badini = "ڕێبەرێ ئێکەیێ",
            sorani = "ڕێبەری یەکەکە",
            arabic = "دليل الوحدة"
        ),
        "guidebook_desc" to LocalizedText(
            badini = "هەر پەیڤەکێ کلیک بکە دا دەنگێ وێ ب ڕوونی و سادەیی گوهـ لێبی.",
            sorani = "کلیک لە هەر وشەیەک بکە بۆ ئەوەی دەنگەکەی بە ڕوونی ببیستیت.",
            arabic = "اضغط على أي عبارة للاستماع إلى نطقها بوضوح وبساطة."
        ),
        "chest_title" to LocalizedText(
            badini = "سندۆقا خەلاتی!",
            sorani = "سندوقی خەڵات!",
            arabic = "صندوق المكافآت!"
        ),
        "chest_desc" to LocalizedText(
            badini = "ئافەرین! تە پتر ژ وانەیەکا ئێکەیا ئێکێ تەمام کر و خەلاتێ خۆ وەرگرت.",
            sorani = "ئافەرین! چەند وانەیەکت تەواو کرد و خەڵاتەکەت بەدەستهێنا.",
            arabic = "أحسنت! واصل التقدم لفتح جميع صناديق الكنز في المسار."
        ),
        "xp_label" to LocalizedText(
            badini = "خال",
            sorani = "خاڵ",
            arabic = "نقطة"
        ),
        "streak_label" to LocalizedText(
            badini = "ڕۆژ",
            sorani = "ڕۆژ",
            arabic = "يوم"
        ),
        "streak_day_celebration" to LocalizedText(
            badini = "ڕۆژا بەردەوامیێ!",
            sorani = "ڕۆژی بەردەوامی!",
            arabic = "يوم حماسة!"
        ),
        "streak_banner_title" to LocalizedText(
            badini = "زنجیرەیا فێربوونا خۆ بپارێزە!",
            sorani = "خێرایی فێربوونت بپارێزە!",
            arabic = "حافظ على سلسلة تعلّمك!"
        ),
        "streak_banner_desc" to LocalizedText(
            badini = "هەر ڕۆژەکێ ڕاهێنانێ بکە دا بەردەوام پێش بکەڤی.",
            sorani = "هەموو ڕۆژێک ڕاهێنان بکە بۆ ئەوەی ڕۆژە بەردەوامەکانت بمێنن.",
            arabic = "تدرّب كل يوم للحفاظ على سلسلة أيامك المتتالية."
        ),
        "placement_card_title" to LocalizedText(
            badini = "تاقیکرنا دیارکرنا ئاستی",
            sorani = "تاقیکردنەوەی دیاریکردنی ئاست",
            arabic = "اختبار تحديد المستوى"
        ),
        "placement_card_desc" to LocalizedText(
            badini = "٦ پرسیارێن بلەز دا ئاستێ خۆ ژ A0 هەتا C1 بزانی.",
            sorani = "٦ پرسیاری خێرا بۆ دیاریکردنی ئاستەکەت لە A0 تا C1.",
            arabic = "٦ أسئلة سريعة لتحديد مستواك من A0 إلى C1."
        ),
        "start_placement" to LocalizedText(
            badini = "دەستپێکرنا تاقیکرنێ",
            sorani = "دەستپێکردنی تاقیکردنەوە",
            arabic = "ابدأ الاختبار"
        ),
        "retake_placement" to LocalizedText(
            badini = "دوبارەکرنا تاقیکرنا ئاستی",
            sorani = "دووبارەکردنەوەی تاقیکردنەوەی ئاست",
            arabic = "إعادة اختبار تحديد المستوى"
        ),
        "skip_placement" to LocalizedText(
            badini = "ژ A1 دەستپێبکە",
            sorani = "لە A1 دەست پێ بکە",
            arabic = "ابدأ من مستوى A1"
        ),
        "your_level" to LocalizedText(
            badini = "ئاستێ تە یێ نوکە",
            sorani = "ئاستی ئێستات",
            arabic = "مستواك الحالي"
        ),
        "level_a0" to LocalizedText(
            badini = "A0 • دەستپێکەر",
            sorani = "A0 • سەرەتایی تەواو",
            arabic = "A0 • مبتدئ تماماً"
        ),
        "level_a1" to LocalizedText(
            badini = "A1 • بنەڕەتی",
            sorani = "A1 • بنەڕەتی",
            arabic = "A1 • أساسي"
        ),
        "level_a2" to LocalizedText(
            badini = "A2 • بەری ناڤنجی",
            sorani = "A2 • پێش ناوەندی",
            arabic = "A2 • ما قبل المتوسط"
        ),
        "level_b1" to LocalizedText(
            badini = "B1 • ناڤنجی",
            sorani = "B1 • ناوەندی",
            arabic = "B1 • متوسط"
        ),
        "level_b2" to LocalizedText(
            badini = "B2 • سەری ناڤنجی",
            sorani = "B2 • سەروو ناوەندی",
            arabic = "B2 • فوق المتوسط"
        ),
        "level_c1" to LocalizedText(
            badini = "C1 • پێشکەفتی",
            sorani = "C1 • پێشکەوتوو",
            arabic = "C1 • متقدم"
        ),
        "unit_active_badge" to LocalizedText(
            badini = "نوکە بەردەستە",
            sorani = "ئێستا بەردەستە",
            arabic = "متاح الآن"
        ),
        "unit_coming_soon" to LocalizedText(
            badini = "د پێنگاڤێن داهاتی دا",
            sorani = "لە قۆناغەکانی داهاتوودا",
            arabic = "في المراحل القادمة"
        ),
        "start_lesson" to LocalizedText(
            badini = "دەستپێبکە",
            sorani = "دەست پێ بکە",
            arabic = "ابدأ الدرس"
        ),
        "practice_again" to LocalizedText(
            badini = "دوبارە ڕاهێنانێ بکە",
            sorani = "دووبارە ڕاهێنان بکە",
            arabic = "تدرّب مرة أخرى"
        ),
        "check_answer" to LocalizedText(
            badini = "پشکنین بکە",
            sorani = "پشکنین بکە",
            arabic = "تحقق"
        ),
        "continue_btn" to LocalizedText(
            badini = "بەردەوام بە",
            sorani = "بەردەوام بە",
            arabic = "المتابعة"
        ),
        "claim_xp_btn" to LocalizedText(
            badini = "خالان وەربگرە",
            sorani = "خاڵەکان وەربگرە",
            arabic = "استلم النقاط"
        ),
        "finish_btn" to LocalizedText(
            badini = "تەمام بکە",
            sorani = "تەواوی بکە",
            arabic = "إنهاء"
        ),
        "clear_btn" to LocalizedText(
            badini = "پاک بکە",
            sorani = "پاکی بکەرەوە",
            arabic = "مسح"
        ),
        "correct_title" to LocalizedText(
            badini = "زۆر باشە! دەستخۆش",
            sorani = "ئافەرین! نایابە",
            arabic = "رائع! عمل ممتاز"
        ),
        "incorrect_title" to LocalizedText(
            badini = "بەرسڤا ڕاست ئەڤەیە:",
            sorani = "وەڵامی ڕاست ئەمەیە:",
            arabic = "الإجابة الصحيحة هي:"
        ),
        "lesson_complete_title" to LocalizedText(
            badini = "تو کەسەکێ زیرەکی، دەست خۆش!",
            sorani = "تۆ کەسێکی زیرەکیت، دەستخۆش!",
            arabic = "أنت متعلّم رائع، أحسنت!"
        ),
        "lesson_complete_sub" to LocalizedText(
            badini = "تە ئەڤ وانەیە ب سەرکەفتی تەمام کر!",
            sorani = "ئەم وانەیەت بە سەرکەوتوویی تەواو کرد!",
            arabic = "لقد أتممت هذا الدرس بنجاح!"
        ),
        "time_label" to LocalizedText(
            badini = "دەم",
            sorani = "کات",
            arabic = "الوقت"
        ),
        "accuracy_label" to LocalizedText(
            badini = "دروستی",
            sorani = "وردی",
            arabic = "الدقة"
        ),
        "earned_xp_label" to LocalizedText(
            badini = "خالێن تە",
            sorani = "خاڵی بەدەستهاتوو",
            arabic = "النقاط المكتسبة"
        ),
        "new_word_badge" to LocalizedText(
            badini = "پەیڤا نوی",
            sorani = "وشەی نوێ",
            arabic = "كلمة جديدة"
        ),
        "tap_listen" to LocalizedText(
            badini = "گوهـ بدە",
            sorani = "گوێ بگرە",
            arabic = "استمع"
        ),
        "tap_slow" to LocalizedText(
            badini = "هێدی",
            sorani = "هێواش",
            arabic = "ببطء"
        ),
        "type_or_tap_letters" to LocalizedText(
            badini = "پیتان ڕێز بکە دا پەیڤێ بنڤیسی:",
            sorani = "پیتەکان ڕێک بخە بۆ نووسینی وشەکە:",
            arabic = "رتّب الحروف لكتابة الكلمة:"
        ),
        "tap_words_sentence" to LocalizedText(
            badini = "پەیڤان ڕێز بکە دا ڕەستێ دروست بکەی:",
            sorani = "وشەکان ڕێک بخە بۆ دروستکردنی ڕستەکە:",
            arabic = "رتّب الكلمات لتكوين الجملة:"
        ),
        "speaking_title" to LocalizedText(
            badini = "ڕاهێنانا ئاخفتنێ ب زیرەکیا دەستکرد",
            sorani = "ڕاهێنانی قسەکردن بە زیرەکی دەستکرد",
            arabic = "تدرّب على التحدث بالذكاء الاصطناعي"
        ),
        "speaking_subtitle" to LocalizedText(
            badini = "گوهـ بدە پەیڤێ، دەنگێ خۆ تۆمار بکە و هەلسەنگاندنا دروست وەربگرە.",
            sorani = "گوێ لە دەنگەکە بگرە، دەنگت تۆمار بکە و هەڵسەنگاندنی ورد وەربگرە.",
            arabic = "استمع للنطق ثم سجّل صوتك لتحصل على تقييم دقيق ونصائح فورية."
        ),
        "record_btn" to LocalizedText(
            badini = "تۆمار بکە و بێژە",
            sorani = "تۆمار بکە و بڵێ",
            arabic = "اضغط للتسجيل والتحدث"
        ),
        "stop_record_btn" to LocalizedText(
            badini = "تۆمارکرنێ ڕاوەستینە",
            sorani = "تۆمارکردن بوەستێنە",
            arabic = "إيقاف التسجيل"
        ),
        "analyzing_audio" to LocalizedText(
            badini = "جێمەنای گوهـ ددەتە دەنگێ تە...",
            sorani = "جێمەنای گوێ لە دەنگت دەگرێت...",
            arabic = "يتم تحليل نطقك من الصوت مباشرة..."
        ),
        "mic_permission_needed" to LocalizedText(
            badini = "بۆ تۆمارکرنا دەنگی پێدڤی ب دەستویریا مایکرۆفۆنێ یە.",
            sorani = "بۆ تۆمارکردنی دەنگ پێویستمان بە مۆڵەتی مایکرۆفۆنە.",
            arabic = "نحتاج إلى إذن الميكروفون لتسجيل نطقك وتحليله."
        ),
        "grant_mic_btn" to LocalizedText(
            badini = "دەستویریێ بدە مایکرۆفۆنێ",
            sorani = "مۆڵەت بدە بە مایکرۆفۆن",
            arabic = "السماح بالميكروفون"
        ),
        "pronunciation_score" to LocalizedText(
            badini = "نمرەیا گوتنێ",
            sorani = "نمرەی دەربڕین",
            arabic = "درجة النطق"
        ),
        "mispronounced_sounds" to LocalizedText(
            badini = "دەنگێن پێدڤی ب باشترکرنێ:",
            sorani = "ئەو دەنگانەی پێویستیان بە باشترکردنە:",
            arabic = "الأصوات التي تحتاج إلى تحسين:"
        ),
        "no_mispronounced" to LocalizedText(
            badini = "چ دەنگێن شاش نەهاتنە دیتن — زێدە باشە!",
            sorani = "هیچ دەنگێکی هەڵە نەبوو — زۆر نایابە!",
            arabic = "لم يتم رصد أخطاء واضحة — نطق ممتاز!"
        ),
        "coach_advice" to LocalizedText(
            badini = "ئامۆژگاریا ڕاهێنەری",
            sorani = "ئامۆژگاری ڕاهێنەر",
            arabic = "نصيحة المدرب"
        ),
        "custom_phrase_label" to LocalizedText(
            badini = "یان ڕەستەکا ئینگلیزی یا خۆ بنڤیسە:",
            sorani = "یان ڕستەیەکی ئینگلیزی خۆت بنووسە:",
            arabic = "أو اكتب جملة إنجليزية للتدرب عليها:"
        ),
        "recent_speaking_history" to LocalizedText(
            badini = "ڕاهێنانێن تە یێن بەرێ",
            sorani = "ڕاهێنانەکانی پێشووت",
            arabic = "سجل محاولاتك الأخيرة"
        ),
        "leaderboard_title" to LocalizedText(
            badini = "پلەبەندیا فێرخوازان",
            sorani = "ڕیزبەندی فێرخوازان",
            arabic = "لوحة المتصدرين"
        ),
        "leaderboard_subtitle" to LocalizedText(
            badini = "پتر خالان کۆم بکە دا سەرکەڤی سەرێ لیستێ!",
            sorani = "خاڵی زیاتر کۆ بکەرەوە بۆ ئەوەی بچیتە لوتکەی ڕیزبەندییەکە!",
            arabic = "اجمع المزيد من النقاط لتتصدر قائمة المتعلمين!"
        ),
        "leaderboard_empty" to LocalizedText(
            badini = "هێشتا چ فێرخواز ل سەر لیستێ نینن. ببە یێ ئێکێ!",
            sorani = "هێشتا هیچ فێرخوازێک لە لیستەکەدا نییە. ببە بە یەکەم کەس!",
            arabic = "لا يوجد متنافسون بعد. كن أول من يبدأ!"
        ),
        "profile_title" to LocalizedText(
            badini = "ڕێکخستن و پرۆفایل",
            sorani = "ڕێکخستن و پڕۆفایل",
            arabic = "الملف الشخصي والإعدادات"
        ),
        "haptics_label" to LocalizedText(
            badini = "لەرزینا دوگمەیان",
            sorani = "لەرینەوەی دوگمەکان",
            arabic = "اهتزاز الأزرار التفاعلي"
        ),
        "sound_fx_label" to LocalizedText(
            badini = "دەنگێن دوگمەیان",
            sorani = "دەنگی دوگمەکان",
            arabic = "المؤثرات الصوتية"
        ),
        "theme_label" to LocalizedText(
            badini = "ڕەنگێ بەرنامەی",
            sorani = "ڕووکاری بەرنامە",
            arabic = "مظهر التطبيق"
        ),
        "theme_system" to LocalizedText(
            badini = "سیستەم",
            sorani = "سیستەم",
            arabic = "تلقائي"
        ),
        "theme_light" to LocalizedText(
            badini = "ڕووناهی",
            sorani = "ڕووناک",
            arabic = "فاتح"
        ),
        "theme_dark" to LocalizedText(
            badini = "تاری",
            sorani = "تاریک",
            arabic = "داكن"
        ),
        "sign_out" to LocalizedText(
            badini = "دەرکەفتن ژ هەژمارێ",
            sorani = "چوونەدەرەوە لە هەژمار",
            arabic = "تسجيل الخروج"
        ),
        "placement_result_title" to LocalizedText(
            badini = "ئاستێ تە هاتە دیارکرن!",
            sorani = "ئاستەکەت دیاری کرا!",
            arabic = "تم تحديد مستواك!"
        ),
        "placement_result_desc" to LocalizedText(
            badini = "ل دویڤ بەرسڤێن تە ئاستێ تە هاتە دیارکرن، و نوکە دشێی گەشتا فێربوونێ دەستپێبکەی.",
            sorani = "بەپێی وەڵامەکانت ئاستەکەت دیاری کرا و ئێستا دەتوانیت دەست پێ بکەیت.",
            arabic = "بناءً على إجاباتك، تم تحديد مستواك ويمكنك الانطلاق في المسار فوراً."
        ),
        "exercise_picture_prompt" to LocalizedText(
            badini = "وێنەیێ دروست هەلبژێرە:",
            sorani = "وێنە ڕاستەکە هەڵبژێرە:",
            arabic = "اختر الصورة الصحيحة:"
        ),
        "exercise_meaning_prompt" to LocalizedText(
            badini = "مانایا دروست هەلبژێرە:",
            sorani = "واتای ڕاست هەڵبژێرە:",
            arabic = "اختر الترجمة الصحيحة:"
        ),
        "exercise_listen_prompt" to LocalizedText(
            badini = "گوهـ بدە و پەیڤا بەرزە هەلبژێرە:",
            sorani = "گوێ بگرە و وشە ونبووەکە هەڵبژێرە:",
            arabic = "استمع واختر الكلمة الناقصة:"
        ),
        "exercise_spell_prompt" to LocalizedText(
            badini = "ئەڤێ پەیڤێ ب ئینگلیزی بنڤیسە:",
            sorani = "ئەم وشەیە بە ئینگلیزی بنووسە:",
            arabic = "اكتب هذه الكلمة بالإنجليزية:"
        ),
        "exercise_sentence_prompt" to LocalizedText(
            badini = "ئەڤێ ڕەستێ ب ئینگلیزی دروست بکە:",
            sorani = "ئەم ڕستەیە بە ئینگلیزی دروست بکە:",
            arabic = "كوّن هذه الجملة بالإنجليزية:"
        ),
        "exercise_speak_prompt" to LocalizedText(
            badini = "گوهـ بدە و پاشان ب دەنگێ بلند بێژە:",
            sorani = "گوێ بگرە و پاشان بە دەنگی بەرز بیڵێ:",
            arabic = "استمع ثم ردّد بصوت واضح:"
        ),
        "recording_too_short" to LocalizedText(
            badini = "تۆمارکرن گەلەک کورت بوو، هیڤیە دوبارە بێژە.",
            sorani = "تۆمارکردنەکە زۆر کورت بوو، تکایە دووبارە بیڵێ.",
            arabic = "التسجيل قصير جداً، يرجى المحاولة مرة أخرى."
        ),
        "custom_phrase_placeholder" to LocalizedText(
            badini = "نموونە: Where is the nearest café?",
            sorani = "نموونە: Where is the nearest café?",
            arabic = "مثال: Where is the nearest café?"
        ),
        "default_learner_name" to LocalizedText(
            badini = "فێرخواز",
            sorani = "فێرخواز",
            arabic = "متعلّم"
        ),
        // --- VIP AI WOMAN TUTOR ---
        "nav_vip_tutor" to LocalizedText(
            badini = "مامۆستا",
            sorani = "مامۆستا",
            arabic = "المعلّمة"
        ),
        "vip_badge" to LocalizedText(
            badini = "VIP • زیرەکی",
            sorani = "VIP • زیرەک",
            arabic = "VIP • ذكي"
        ),
        "vip_tutor_name" to LocalizedText(
            badini = "ئاریا • مامۆستایا ئینگلیزی",
            sorani = "ئاریا • مامۆستای ئینگلیزی",
            arabic = "آريا • معلّمة الإنجليزية"
        ),
        "vip_tutor_sub" to LocalizedText(
            badini = "هەمی زمانان تێدگەهیت و دەستبجێ ئاخفتنا تە ڕاست دکەتەڤە",
            sorani = "لە هەموو زمانەکان تێدەگات و دەستبەجێ قسەکانت ڕاست دەکاتەوە",
            arabic = "تفهم جميع اللغات وتصحّح نطقك وجملك فوراً"
        ),
        "vip_time_remaining" to LocalizedText(
            badini = "دەمێ مایی ژ ١٠ خولەکان",
            sorani = "کاتی ماوە لە ١٠ خولەک",
            arabic = "الوقت المتبقي من ١٠ دقائق"
        ),
        "vip_daily_teacher_tag" to LocalizedText(
            badini = "وانەیا ڕۆژانە • ١٠ خولەک",
            sorani = "وانەی ڕۆژانە • ١٠ خولەک",
            arabic = "حصة يومية • ١٠ دقائق"
        ),
        "vip_locked_badge" to LocalizedText(
            badini = "بەشێ VIP ب پارەیە",
            sorani = "بەشی VIP بە پارەیە",
            arabic = "قسم VIP مدفوع"
        ),
        "vip_locked_title" to LocalizedText(
            badini = "مامۆستایا AI یا ئینگلیزی قفل کریە",
            sorani = "مامۆستای AIی ئینگلیزی قفڵ کراوە",
            arabic = "معلّمة الإنجليزية بالذكاء الاصطناعي مقفلة"
        ),
        "vip_locked_desc" to LocalizedText(
            badini = "ئەڤ بەشە تایبەتە و ب پارەیە نەک ب بەلاش. دەستپێگەهشتن هێشتا بۆ هەژمارا تە نەهاتیە ڤەکرن.",
            sorani = "ئەم بەشە تایبەتە و بە پارەیە نەک بەخۆڕایی. هێشتا دەستگەیشتن بۆ هەژمارەکەت نەکراوەتەوە.",
            arabic = "هذا القسم مخصّص للمشتركين المدفوعين فقط وليس مجانياً. لم يتم تفعيل الوصول لحسابك بعد."
        ),
        "vip_locked_feat_1" to LocalizedText(
            badini = "مامۆستایەکا ڕاستەقینە یا AI کو هەمی زمانان تێدگەهیت",
            sorani = "مامۆستایەکی زیرەکی ڕاستەقینە کە لە هەموو زمانەکان تێدەگات",
            arabic = "معلّمة ذكية واقعية تفهم جميع اللغات"
        ),
        "vip_locked_feat_2" to LocalizedText(
            badini = "ڕاستکرنا دەستبجێ ل سەر شاشەیێ بۆ هەر شاشیەکا ئاخفتنێ",
            sorani = "ڕاستکردنەوەی دەستبەجێ لەسەر شاشە بۆ هەر هەڵەیەکی قسەکردن",
            arabic = "صندوق تصحيح فوري على الشاشة لكل خطأ في الكلام"
        ),
        "vip_locked_feat_3" to LocalizedText(
            badini = "دەنگەکێ ژنانە یێ سروشتی بۆ ڕاهێنانا ١٠ خولەکی یا ڕۆژانە",
            sorani = "دەنگێکی سروشتیی ژنانە بۆ ڕاهێنانی ١٠ خولەکی ڕۆژانە",
            arabic = "صوت نسائي واقعي للتدريب اليومي لمدة ١٠ دقائق"
        ),
        "vip_mistake_box_title" to LocalizedText(
            badini = "ئەڤ ئاخفتنا تە یا خەلەتە — جارا بهێت ب دروستی بێژە!",
            sorani = "ئەم قسەیەت هەڵەیە — جاری داهاتوو بە دروستی بیڵێ!",
            arabic = "هذا الكلام غير صحيح — انطقها بشكل صحيح في المرة القادمة!"
        ),
        "vip_you_said" to LocalizedText(
            badini = "تە گوت:",
            sorani = "تۆ وتت:",
            arabic = "قلتَ:"
        ),
        "vip_correct_sentence" to LocalizedText(
            badini = "ب ئاوایێ دروست بێژە:",
            sorani = "بە شێوەی دروست بیڵێ:",
            arabic = "قلها هكذا بشكل صحيح:"
        ),
        "vip_listen_correct" to LocalizedText(
            badini = "گوهـ بدە دەنگێ دروست",
            sorani = "گوێ لە دەنگە دروستەکە بگرە",
            arabic = "استمع للنطق الصحيح"
        ),
        "vip_teacher_greeting" to LocalizedText(
            badini = "سڵاڤ! ئەز ئاریامە، مامۆستایا تە یا ئینگلیزی. ب بادینی، سۆرانی، عەرەبی یان ئینگلیزی باخڤە — ئەز هەمیان تێدگەهم و هەر شاشیەک هەبیت دێ ل ڤێرێ ڕاست کەمەڤە.",
            sorani = "سڵاو! من ئاریام، مامۆستای ئینگلیزیت. بە بادینی، سۆرانی، عەرەبی یان ئینگلیزی قسە بکە — لە هەموویان تێدەگەم و هەر هەڵەیەک هەبێت لێرە ڕاستی دەکەمەوە.",
            arabic = "مرحباً! أنا آريا، معلّمتك للغة الإنجليزية. تحدّث بالكردية أو العربية أو الإنجليزية — أفهم الجميع وسأصحّح أخطاءك فوراً بالصوت."
        ),
        "vip_listening_now" to LocalizedText(
            badini = "ئاریا ب هویرکاری گوهـ ددەتە تە... باخڤە",
            sorani = "ئاریا بە وردی گوێت لێ دەگرێت... قسە بکە",
            arabic = "آريا تستمع إليك باهتمام... تحدّث الآن"
        ),
        "vip_thinking_now" to LocalizedText(
            badini = "ئاریا دەنگێ تە پشکنین دکەت...",
            sorani = "ئاریا قسەکەت دەپشکنێت...",
            arabic = "آريا تحلّل كلامك الآن..."
        ),
        "vip_speaking_now" to LocalizedText(
            badini = "ئاریا ب دەنگێ خۆ دئاخڤیت...",
            sorani = "ئاریا بە دەنگی خۆی قسە دەکات...",
            arabic = "آريا تتحدث الآن..."
        ),
        "vip_tap_to_speak" to LocalizedText(
            badini = "کلیک بکە دا ب هەر زمانەکی باخڤی",
            sorani = "کلیک بکە بۆ قسەکردن بە هەر زمانێک",
            arabic = "اضغط للتحدث بأي لغة"
        ),
        "vip_type_hint" to LocalizedText(
            badini = "ب ئینگلیزی یان زمانێ خۆ بنڤیسە...",
            sorani = "بە ئینگلیزی یان زمانی خۆت بنووسە...",
            arabic = "اكتب بالإنجليزية أو بلغتك..."
        ),
        "vip_send_btn" to LocalizedText(
            badini = "فرێکە",
            sorani = "بنێرە",
            arabic = "إرسال"
        ),
        "vip_time_up_title" to LocalizedText(
            badini = "دەمێ تە یێ ١٠ خولەکان بۆ ئەڤرۆ تەمام بوو",
            sorani = "کاتی ١٠ خولەکی ئەمڕۆت تەواو بوو",
            arabic = "انتهت مدة الـ ١٠ دقائق المخصّصة لليوم"
        ),
        "vip_time_up_desc" to LocalizedText(
            badini = "سوباهی دەمێ تە یێ ڕۆژانە یێ ١٠ خولەکی دێ دیسا ڤەبیتەڤە. تو دشێی بەرسڤێن بەرێ گوهـ بدەیەڤە.",
            sorani = "سبەینێ کاتی ڕۆژانەی ١٠ خولەکەت دووبارە دەکرێتەوە. دەتوانیت گوێ لە وەڵامەکانی پێشوو بگریتەوە.",
            arabic = "ستتجدد حصتك اليومية غداً لمدة ١٠ دقائق. يمكنك الاستماع مجدداً للتصحيحات السابقة."
        ),
        "vip_voice_ready" to LocalizedText(
            badini = "ب ئینگلیزی یان هەر زمانەکێ دی باخڤە",
            sorani = "بە ئینگلیزی یان هەر زمانێکی تر قسە بکە",
            arabic = "تكلّم بالإنجليزية أو بأي لغة أخرى"
        ),
        // --- SOCIAL HUB, PROFILE PHOTO, FRIENDS & WHATSAPP CHAT ---
        "tab_leaderboard" to LocalizedText(
            badini = "پلەبەندی",
            sorani = "ڕیزبەندی",
            arabic = "المتصدرون"
        ),
        "tab_friends" to LocalizedText(
            badini = "هەڤال",
            sorani = "هاوڕێیان",
            arabic = "الأصدقاء"
        ),
        "tab_chats" to LocalizedText(
            badini = "چات",
            sorani = "چاتەکان",
            arabic = "الدردشات"
        ),
        "status_online" to LocalizedText(
            badini = "سەرهێڵە",
            sorani = "سەرهێڵە",
            arabic = "متصل الآن"
        ),
        "status_offline" to LocalizedText(
            badini = "نە ل خەتی یە",
            sorani = "ئۆفلاینە",
            arabic = "غير متصل"
        ),
        "change_profile_photo" to LocalizedText(
            badini = "وێنەیێ پرۆفایلی بگۆهڕە",
            sorani = "وێنەی پڕۆفایل بگۆڕە",
            arabic = "تغيير الصورة الشخصية"
        ),
        "photo_updated_success" to LocalizedText(
            badini = "وێنەیێ پرۆفایلێ تە هاتە گۆهڕین!",
            sorani = "وێنەی پڕۆفایلەکەت نوێ کرایەوە!",
            arabic = "تم تحديث صورتك الشخصية بنجاح!"
        ),
        "tap_to_view_profile" to LocalizedText(
            badini = "کلیک بکە بۆ دیتنا پرۆفایلی",
            sorani = "کلیک بکە بۆ بینینی پڕۆفایل",
            arabic = "اضغط لعرض الملف الشخصي"
        ),
        "add_friend_btn" to LocalizedText(
            badini = "هەڤالینیێ زێدە بکە",
            sorani = "زیادکردن وەک هاوڕێ",
            arabic = "إضافة صديق"
        ),
        "request_sent_btn" to LocalizedText(
            badini = "داواکاری هاتە فرێکرن",
            sorani = "داواکاری نێردراوە",
            arabic = "تم إرسال الطلب"
        ),
        "cancel_request_btn" to LocalizedText(
            badini = "هەلوەشاندن",
            sorani = "هەڵوەشاندنەوە",
            arabic = "إلغاء الطلب"
        ),
        "accept_friend_btn" to LocalizedText(
            badini = "وەربگرە",
            sorani = "پەسەندی بکە",
            arabic = "قبول"
        ),
        "reject_friend_btn" to LocalizedText(
            badini = "ڕەت بکە",
            sorani = "ڕەتی بکەرەوە",
            arabic = "رفض"
        ),
        "friends_badge" to LocalizedText(
            badini = "هەڤالن",
            sorani = "هاوڕێن",
            arabic = "أصدقاء"
        ),
        "send_message_btn" to LocalizedText(
            badini = "چات بکە",
            sorani = "نامە بنێرە",
            arabic = "مراسلة"
        ),
        "unfriend_btn" to LocalizedText(
            badini = "لادانا هەڤالینیێ",
            sorani = "سڕینەوەی هاوڕێیەتی",
            arabic = "إزالة الصديق"
        ),
        "friend_requests_section" to LocalizedText(
            badini = "داواکاریێن هەڤالینیێ",
            sorani = "داواکارییەکانی هاوڕێیەتی",
            arabic = "طلبات الصداقة"
        ),
        "accepted_friends_section" to LocalizedText(
            badini = "لیستا هەڤالان",
            sorani = "لیستی هاوڕێیان",
            arabic = "قائمة الأصدقاء"
        ),
        "no_friends_yet" to LocalizedText(
            badini = "هێشتا هەڤال نینن. ژ پلەبەندیێ کلیک ل سەر هەر کەسەکی بکە و داواکاریێ فرێکە!",
            sorani = "هێشتا هیچ هاوڕێیەکت نییە. لە ڕیزبەندییەوە کلیک لە کەسێک بکە و داواکاری بنێرە!",
            arabic = "لا يوجد أصدقاء بعد. اضغط على أي متعلم في لوحة المتصدرين لإرسال طلب صداقة!"
        ),
        "no_chats_yet" to LocalizedText(
            badini = "هێشتا چ چات نینن. پشتی وەرگرتنا هەڤالان دشێی دەست ب چاتی بکەی!",
            sorani = "هێشتا هیچ چاتێک نییە. دوای پەسەندکردنی هاوڕێ دەتوانیت نامە بنێریت!",
            arabic = "لا توجد محادثات بعد. بعد قبول الصداقة يمكنك بدء الدردشة مباشرة!"
        ),
        "chat_locked_not_friend" to LocalizedText(
            badini = "تا کو هەڤالینی نەهێتە وەرگرتن نەشێی نامان فرێکەی.",
            sorani = "تاکو هاوڕێیەتی پەسەند نەکرێت ناتوانیت نامە بنێریت.",
            arabic = "لا يمكنك إرسال رسائل قبل قبول طلب الصداقة."
        ),
        "start_chat_hint" to LocalizedText(
            badini = "سڵاڤەکێ بۆ هەڤالێ خۆ بنڤیسە — هەمی نامە دێ هێنە پاراستن!",
            sorani = "سڵاوێک بۆ هاوڕێکەت بنێرە — هەموو نامەکان پاشەکەوت دەبن!",
            arabic = "ابدأ المحادثة مع صديقك — جميع الرسائل محفوظة!"
        ),
        "chat_type_hint" to LocalizedText(
            badini = "نامەیەکێ بنڤیسە...",
            sorani = "نامەیەک بنووسە...",
            arabic = "اكتب رسالة..."
        ),
        "translate_msg_btn" to LocalizedText(
            badini = "ڤێ نڤێسانێ وەربگێڕە",
            sorani = "ئەم نووسینە وەربگێڕە",
            arabic = "ترجم هذه الرسالة"
        ),
        "translating_msg" to LocalizedText(
            badini = "وەردگێڕیت...",
            sorani = "وەردەگێڕدرێت...",
            arabic = "جارٍ الترجمة..."
        ),
        "translation_result_label" to LocalizedText(
            badini = "وەرگێڕان:",
            sorani = "وەرگێڕان:",
            arabic = "الترجمة:"
        ),
        "hide_translation_btn" to LocalizedText(
            badini = "ڤەشارتن",
            sorani = "شاردنەوە",
            arabic = "إخفاء"
        ),
        "trans_lang_english" to LocalizedText(
            badini = "ئینگلیزی",
            sorani = "ئینگلیزی",
            arabic = "الإنجليزية"
        ),
        "trans_lang_arabic" to LocalizedText(
            badini = "عەرەبی",
            sorani = "عەرەبی",
            arabic = "العربية"
        ),
        "trans_lang_turkish" to LocalizedText(
            badini = "تورکی",
            sorani = "تورکی",
            arabic = "التركية"
        ),
        "trans_lang_kurdish" to LocalizedText(
            badini = "کوردی (بادینی)",
            sorani = "کوردی (سۆرانی)",
            arabic = "الكردية (البادينية)"
        ),
        // --- ADMIN CONTROL PANEL, PRO/BASIC PLANS & BAN ---
        "nav_admin" to LocalizedText(
            badini = "ئەدمین",
            sorani = "ئەدمین",
            arabic = "الإدارة"
        ),
        "admin_title" to LocalizedText(
            badini = "پانێلا ئەدمینی",
            sorani = "پانێڵی ئەدمین",
            arabic = "لوحة تحكم المسؤول"
        ),
        "admin_subtitle" to LocalizedText(
            badini = "بەڕێوەبرنا هەمی بەکارهێنەران، پلانا Basic / Pro و باندکرنێ.",
            sorani = "بەڕێوەبردنی هەموو بەکارهێنەران، پلانی Basic / Pro و بلۆککردن.",
            arabic = "إدارة جميع المستخدمين، ترقية الباقات Basic / Pro، والحظر."
        ),
        "admin_users_tab" to LocalizedText(
            badini = "بەکارهێنەر",
            sorani = "بەکارهێنەران",
            arabic = "المستخدمون"
        ),
        "admin_requests_tab" to LocalizedText(
            badini = "داواکاریێن Pro",
            sorani = "داواکارییەکانی Pro",
            arabic = "طلبات Pro"
        ),
        "admin_search_hint" to LocalizedText(
            badini = "لێگەڕیان ب ناڤ یان ئیمێلی...",
            sorani = "گەڕان بە ناو یان ئیمەیڵ...",
            arabic = "ابحث بالاسم أو البريد الإلكتروني..."
        ),
        "admin_filter_all" to LocalizedText(
            badini = "هەمی",
            sorani = "هەموو",
            arabic = "الكل"
        ),
        "admin_filter_pro" to LocalizedText(
            badini = "Pro",
            sorani = "Pro",
            arabic = "Pro"
        ),
        "admin_filter_basic" to LocalizedText(
            badini = "Basic",
            sorani = "Basic",
            arabic = "Basic"
        ),
        "admin_filter_banned" to LocalizedText(
            badini = "باندکری",
            sorani = "بلۆککراو",
            arabic = "محظور"
        ),
        "plan_basic" to LocalizedText(
            badini = "پلانا Basic (بێ بەرامبەر)",
            sorani = "پلانی Basic (خۆڕایی)",
            arabic = "الباقة المجانية (Basic)"
        ),
        "plan_pro" to LocalizedText(
            badini = "پلانا Pro (VIP)",
            sorani = "پلانی Pro (VIP)",
            arabic = "باقة Pro (VIP)"
        ),
        "upgrade_to_pro_btn" to LocalizedText(
            badini = "بکە Pro",
            sorani = "بیکە بە Pro",
            arabic = "ترقية إلى Pro"
        ),
        "downgrade_to_basic_btn" to LocalizedText(
            badini = "بکە Basic",
            sorani = "بیکە بە Basic",
            arabic = "تحويل إلى Basic"
        ),
        "ban_user_btn" to LocalizedText(
            badini = "باند بکە",
            sorani = "بلۆک بکە",
            arabic = "حظر المستخدم"
        ),
        "unban_user_btn" to LocalizedText(
            badini = "باندێ راکە",
            sorani = "بلۆک لاببە",
            arabic = "إلغاء الحظر"
        ),
        "banned_badge" to LocalizedText(
            badini = "باندکری",
            sorani = "بلۆککراو",
            arabic = "محظور"
        ),
        "admin_approve_pro_btn" to LocalizedText(
            badini = "پەسەند بکە و بکە Pro",
            sorani = "پەسەندی بکە بۆ Pro",
            arabic = "موافقة وترقية إلى Pro"
        ),
        "admin_reject_request_btn" to LocalizedText(
            badini = "ڕەت بکە",
            sorani = "ڕەتکردنەوە",
            arabic = "رفض الطلب"
        ),
        "admin_no_requests" to LocalizedText(
            badini = "هێشتا چ داواکاریێن نوی نینن.",
            sorani = "هێشتا هیچ داواکارییەکی نوێ نییە.",
            arabic = "لا توجد طلبات ترقية جديدة حالياً."
        ),
        "admin_no_users" to LocalizedText(
            badini = "چ بەکارهێنەر نەهاتنە دیتن.",
            sorani = "هیچ بەکارهێنەرێک نەدۆزرایەوە.",
            arabic = "لم يتم العثور على مستخدمين."
        ),
        "vip_contact_support_btn" to LocalizedText(
            badini = "بۆ ڤەکرنا مامۆستایێ پەیوەندیێ ب سەپۆرتێ بکە (Pro)",
            sorani = "بۆ کردنەوەی مامۆستا پەیوەندی بە پشتگیری بکە (Pro)",
            arabic = "تواصل مع الدعم للترقية إلى باقة Pro"
        ),
        "upgrade_note_hint" to LocalizedText(
            badini = "تێبینیەکێ یان ژمارا خۆ بنڤیسە (ئارەزومەندانە)...",
            sorani = "تێبینییەک یان زانیاری پەیوەندی بنووسە (ئارەزوومەندانە)...",
            arabic = "أضف ملاحظة أو وسيلة تواصل (اختياري)..."
        ),
        "upgrade_request_sent" to LocalizedText(
            badini = "داواکاریا تە بۆ ئەدمینی هاتە فرێکرن! پشتی پەسەندکرنێ مامۆستا دێ ڤەبیت.",
            sorani = "داواکارییەکەت بۆ ئەدمین نێردرا! دوای پەسەندکردن مامۆستا دەکرێتەوە.",
            arabic = "تم إرسال طلب الترقية إلى المسؤول! سيتم فتح المعلّمة فور الموافقة."
        ),
        "email_support_btn" to LocalizedText(
            badini = "ئیمێل بۆ سەپۆرتێ فرێکە",
            sorani = "ئیمەیڵ بۆ پشتگیری بنێرە",
            arabic = "مراسلة الدعم عبر البريد"
        ),
        "account_banned_title" to LocalizedText(
            badini = "هەژمارا تە هاتیە باندکرن",
            sorani = "هەژمارەکەت بلۆک کراوە",
            arabic = "تم حظر حسابك"
        ),
        "account_banned_desc" to LocalizedText(
            badini = "ئەڤ هەژمارە ژ لایێ ئەدمینی ڤە هاتیە ڕاگرتن. بۆ زانیاریێن زێدەتر پەیوەندیێ ب سەپۆرتێ بکە.",
            sorani = "ئەم هەژمارە لەلایەن ئەدمینەوە ڕاگیراوە. بۆ زانیاری زیاتر پەیوەندی بە پشتگیری بکە.",
            arabic = "تم إيقاف هذا الحساب من قِبل الإدارة. لمزيد من التفاصيل يرجى التواصل مع الدعم."
        ),
        "select_level_hint" to LocalizedText(
            badini = "ئاستێ خۆ هەلبژێرە و هەر وانەیەکێ دەستپێبکە:",
            sorani = "ئاستەکە هەڵبژێرە و هەر وانەیەک دەست پێ بکە:",
            arabic = "اختر أي مستوى من A0 إلى C1 لفتح دروسه مباشرة:"
        ),
        // --- EMAIL & PASSWORD AUTH + GOOGLE DIAGNOSTICS ---
        "auth_sign_in_title" to LocalizedText(
            badini = "بچۆ ژۆر بۆ هەژمارا خۆ یا Zimanek",
            sorani = "چوونەژوورەوە بۆ هەژمارەکەت لە Zimanek",
            arabic = "سجّل الدخول إلى حسابك في Zimanek"
        ),
        "auth_sign_up_title" to LocalizedText(
            badini = "هەژمارەکێ نوی ل Zimanek دروست بکە",
            sorani = "هەژمارێکی نوێ لە Zimanek دروست بکە",
            arabic = "أنشئ حساباً جديداً في Zimanek"
        ),
        "full_name_label" to LocalizedText(
            badini = "ناڤێ تە یێ تەمام",
            sorani = "ناوی تەواو",
            arabic = "الاسم الكامل"
        ),
        "email_label" to LocalizedText(
            badini = "ئیمێل",
            sorani = "ئیمەیڵ",
            arabic = "البريد الإلكتروني"
        ),
        "password_label" to LocalizedText(
            badini = "پاسۆرد",
            sorani = "وشەی نهێنی",
            arabic = "كلمة المرور"
        ),
        "sign_in_email_btn" to LocalizedText(
            badini = "ب ئیمێل و پاسۆردی بچۆ ژۆر",
            sorani = "چوونەژوورەوە بە ئیمەیڵ و وشەی نهێنی",
            arabic = "تسجيل الدخول بالبريد وكلمة المرور"
        ),
        "create_account_btn" to LocalizedText(
            badini = "هەژمارێ ب ئیمێلی دروست بکە",
            sorani = "هەژمار بە ئیمەیڵ دروست بکە",
            arabic = "إنشاء حساب بالبريد الإلكتروني"
        ),
        "or_divider" to LocalizedText(
            badini = "یان",
            sorani = "یان",
            arabic = "أو"
        ),
        "forgot_password_btn" to LocalizedText(
            badini = "پاسۆرد ژبیر کریە؟",
            sorani = "وشەی نهێنیت لەبیرچووە؟",
            arabic = "هل نسيت كلمة المرور؟"
        ),
        "password_reset_sent" to LocalizedText(
            badini = "لینکێ نویبوونا پاسۆردی بۆ ئیمێلێ تە هاتە فرێکرن!",
            sorani = "بەستەری گۆڕینی وشەی نهێنی بۆ ئیمەیڵەکەت نێردرا!",
            arabic = "تم إرسال رابط إعادة تعيين كلمة المرور إلى بريدك!"
        ),
        "switch_to_sign_in" to LocalizedText(
            badini = "پێشتر هەژمار هەیە؟ بچۆ ژۆر",
            sorani = "پێشتر هەژمارت هەیە؟ بچۆ ژوورەوە",
            arabic = "لديك حساب مسبقاً؟ سجّل الدخول"
        ),
        "switch_to_sign_up" to LocalizedText(
            badini = "هەژمار نینە؟ هەژمارەکێ نوی دروست بکە",
            sorani = "هەژمارت نییە؟ هەژمارێکی نوێ دروست بکە",
            arabic = "ليس لديك حساب؟ أنشئ حساباً جديداً"
        ),
        "auth_missing_name" to LocalizedText(
            badini = "هیڤیە ناڤێ خۆ بنڤیسە.",
            sorani = "تکایە ناوی خۆت بنووسە.",
            arabic = "يرجى إدخال اسمك الكامل."
        ),
        "auth_invalid_email" to LocalizedText(
            badini = "هیڤیە ئیمێلەکێ دروست بنڤیسە.",
            sorani = "تکایە ئیمەیڵێکی دروست بنووسە.",
            arabic = "يرجى إدخال بريد إلكتروني صحيح."
        ),
        "auth_short_password" to LocalizedText(
            badini = "پاسۆرد دڤێت ل کێمی ٦ پیت یان ژماران بیت.",
            sorani = "وشەی نهێنی دەبێت لانیکەم ٦ پیت یان ژمارە بێت.",
            arabic = "يجب أن تتكون كلمة المرور من ٦ خانات على الأقل."
        ),
        "auth_email_not_enabled" to LocalizedText(
            badini = "چوونا ژۆر ب ئیمێلی هێشتا ل Firebase Console نەهاتیە چالاککرن (Authentication -> Sign-in method -> Email/Password).",
            sorani = "چوونەژوورەوە بە ئیمەیڵ هێشتا لە Firebase Console چالاک نەکراوە (Authentication -> Sign-in method -> Email/Password).",
            arabic = "تسجيل الدخول بالبريد الإلكتروني غير مفعّل بعد في Firebase Console (Authentication -> Sign-in method -> Email/Password)."
        ),
        "auth_wrong_credentials" to LocalizedText(
            badini = "ئیمێل یان پاسۆرد خەلەتە، هیڤیە دوبارە پشکنین بکە.",
            sorani = "ئیمەیڵ یان وشەی نهێنی هەڵەیە، تکایە دووبارە بیپشکنە.",
            arabic = "البريد الإلكتروني أو كلمة المرور غير صحيحة."
        ),
        "auth_email_exists" to LocalizedText(
            badini = "ئەڤ ئیمێلە بەرێ هەیە! تو دشێی ب ئیمێل و پاسۆردێ خۆ بچییە ژۆر.",
            sorani = "ئەم ئیمەیڵە پێشتر تۆمار کراوە! دەتوانیت پێی بچیتە ژوورەوە.",
            arabic = "هذا البريد مسجّل مسبقاً! يمكنك تسجيل الدخول مباشرة."
        ),
        "auth_network_error" to LocalizedText(
            badini = "ئینتەرنێتێ خۆ پشکنین بکە و دوبارە هەول بدە.",
            sorani = "تکایە ئینتەرنێت بپشکنە و دووبارە هەوڵ بدە.",
            arabic = "يرجى التحقق من الاتصال بالإنترنت والمحاولة مجدداً."
        ),
        "auth_google_sha1_error" to LocalizedText(
            badini = "چوونا ژۆر ب گووگڵی لسەر ڤی APK نەشیا ئەکاونتی ڤەکەت چونکی SHA-1 د Firebase Console دا نەهاتیە زێدەکرن. تو دشێی نوکە ب ئیمێل و پاسۆرد بچییە ژۆر، یان ڤی SHA-1 ل Firebase زێدە بکەی:",
            sorani = "چوونەژوورەوە بە گووگڵ لەسەر ئەم APK سەرنەکەوت چونکە SHA-1 لە Firebase Console زیاد نەکراوە. ئێستا دەتوانیت بە ئیمەیڵ و وشەی نهێنی بچیتە ژوورەوە، یان ئەم SHA-1 زیاد بکە:",
            arabic = "لم يتمكن تسجيل الدخول بجوجل على هذا الـ APK لأن بصمة SHA-1 غير مضافة في Firebase Console. يمكنك الدخول الآن بالبريد وكلمة المرور أو إضافة هذه البصمة:"
        ),
        "auth_google_cancelled" to LocalizedText(
            badini = "پەنجەرەیا گووگڵی هاتە گرتن یان ڕێگری لێ هاتە کرن. دوبارە هەول بدە یان ب ئیمێل و پاسۆرد بچۆ ژۆر.",
            sorani = "پەنجەرەی گووگڵ داخرا یان وەستێندرا. دووبارە هەوڵ بدە یان بە ئیمەیڵ و وشەی نهێنی بچۆ ژوورەوە.",
            arabic = "تم إغلاق نافذة جوجل أو إيقافها. أعد المحاولة أو سجّل الدخول بالبريد الإلكتروني."
        ),
        "tap_to_copy_sha1" to LocalizedText(
            badini = "کۆپیکرنا SHA-1",
            sorani = "کۆپیکردنی SHA-1",
            arabic = "نسخ SHA-1"
        ),
        "sha1_copied" to LocalizedText(
            badini = "SHA-1 هاتە کۆپیکرن!",
            sorani = "SHA-1 کۆپی کرا!",
            arabic = "تم نسخ SHA-1!"
        ),
        "mic_init_failed" to LocalizedText(
            badini = "مایکرۆفۆن دەستپێنەکر، دڵنیا ببە ئاپەکێ دی مایکێ ب کار نەئینیت.",
            sorani = "مایکرۆفۆن نەکرایەوە، دڵنیابە هیچ بەرنامەیەکی تر بەکاری ناهێنێت.",
            arabic = "تعذر تشغيل الميكروفون، تأكد من عدم استخدامه في تطبيق آخر."
        )
    )

    // --- CURRICULUM & VOCABULARY TRANSLATIONS ---
    val content: Map<String, LocalizedText> = mapOf(
        // Unit titles & descriptions
        "u_a0_title" to LocalizedText(
            badini = "ئێکەیا ٠: پیت و دەنگێن سەرەتایی",
            sorani = "یەکەی ٠: پیت و دەنگە سەرەتاییەکان",
            arabic = "الوحدة ٠: الحروف والأصوات الأساسية"
        ),
        "u_a0_desc" to LocalizedText(
            badini = "ئەلفابێتا ئینگلیزی، ژمارە ١-١٠ و پەیڤێن ئێکێ.",
            sorani = "ئەلفوبێی ئینگلیزی، ژمارە ١-١٠ و وشە یەکەمینەکان.",
            arabic = "الحروف الإنجليزية والأرقام من ١ إلى ١٠ وأولى الكلمات."
        ),
        "u_a1_title" to LocalizedText(
            badini = "ئێکەیا ١: سڵاڤ و پێشکێشکرن",
            sorani = "یەکەی ١: سڵاو و خواردنەوەکان",
            arabic = "الوحدة ١: التحيات والمشروبات اليومية"
        ),
        "u_a1_desc" to LocalizedText(
            badini = "فێربە چاوا سڵاڤ بکەی، خۆ بدەیە ناسین، و ب ئاخفتنێ ڕاهێنانێ بکەی.",
            sorani = "فێربە چۆن سڵاو بکەیت، خۆت بناسێنیت، و بە قسەکردن ڕاهێنان بکەیت.",
            arabic = "تعلّم كيف تلقي التحية وتطلب المشروبات وتتدرب على النطق."
        ),
        "u_a2_title" to LocalizedText(
            badini = "ئێکەیا ٢: ژیانا ڕۆژانە و کار",
            sorani = "یەکەی ٢: ژیانی ڕۆژانە و کارکردن",
            arabic = "الوحدة ٢: الروتين اليومي والعمل"
        ),
        "u_a2_desc" to LocalizedText(
            badini = "بەحسکرنا دەمێ، کڕین و فڕۆتن و بەرنامێ ڕۆژێ.",
            sorani = "باسکردنی کات، بازاڕکردن و بەرنامەی ڕۆژانە.",
            arabic = "التحدث عن الوقت والتسوق والأنشطة اليومية."
        ),
        "u_b1_title" to LocalizedText(
            badini = "ئێکەیا ٣: گەشت و گفتوگۆ",
            sorani = "یەکەی ٣: گەشتکردن و گفتوگۆ",
            arabic = "الوحدة ٣: السفر والمحادثات"
        ),
        "u_b1_desc" to LocalizedText(
            badini = "دەربڕینا بۆچوونان، چیرۆک و گەشتێن فڕۆکەخانێ.",
            sorani = "دەربڕینی بۆچوون، چیرۆکگێڕانەوە و گەشتی فڕۆکەخانە.",
            arabic = "التعبير عن الآراء وسرد القصص ومواقف السفر."
        ),
        "u_b2_title" to LocalizedText(
            badini = "ئێکەیا ٤: کار و میدیا",
            sorani = "یەکەی ٤: پیشە و میدیا",
            arabic = "الوحدة ٤: العمل والإعلام"
        ),
        "u_b2_desc" to LocalizedText(
            badini = "ئینگلیزیا فەرمی، گەنگەشە و پەیڤێن پێشکەفتی.",
            sorani = "ئینگلیزی فەرمی، گفتوگۆ و دەستەواژە پێشکەوتووەکان.",
            arabic = "الإنجليزية الرسمية والمناقشات والمصطلحات المتقدمة."
        ),
        "u_c1_title" to LocalizedText(
            badini = "ئێکەیا ٥: ڕەوانبێژیا ئەکادیمی",
            sorani = "یەکەی ٥: ڕەوانبێژیی ئەکادیمی",
            arabic = "الوحدة ٥: الطلاقة الأكاديمية"
        ),
        "u_c1_desc" to LocalizedText(
            badini = "ئاخفتنا سروشتی، هویرکاری و دەربڕینێن ئاڵۆز.",
            sorani = "ئاخاوتنی سروشتی، وردەکاری زمانەوانی و دەربڕینی ئاڵۆز.",
            arabic = "التعبير الدقيق والأساليب البلاغية والمهنية."
        ),

        // Lesson titles in A1 Unit 1
        "l1_title" to LocalizedText(
            badini = "سڵاڤ و ڤەخارن",
            sorani = "سڵاو و خواردنەوەکان",
            arabic = "التحيات والمشروبات"
        ),
        "l1_sub" to LocalizedText(
            badini = "وێنە، مانا، گوهلێبوون و نڤیسین",
            sorani = "وێنە، واتا، گوێگرتن و ڕێنووس",
            arabic = "الصور والمعاني والاستماع والإملاء"
        ),
        "l2_title" to LocalizedText(
            badini = "ناساندنا خۆ",
            sorani = "ناساندنی خۆت",
            arabic = "التعريف بالنفس"
        ),
        "l2_sub" to LocalizedText(
            badini = "ڕەستە چێکرن و گوتنا ناڤێ خۆ",
            sorani = "دروستکردنی ڕستە و وتنی ناوت",
            arabic = "بناء الجمل وذكر الاسم والبلد"
        ),
        "l3_title" to LocalizedText(
            badini = "پرسیارێن هەڤالینیێ",
            sorani = "پرسیارە هاوڕێیانەکان",
            arabic = "أسئلة التعارف اليومية"
        ),
        "l3_sub" to LocalizedText(
            badini = "چای یان قەهوە، چاوایی و سپاس",
            sorani = "چا یان قاوە، چۆنیت و سوپاس",
            arabic = "شاي أم قهوة، كيف حالك والشكر"
        ),
        "l4_title" to LocalizedText(
            badini = "تاقیکرنا ئاخفتنێ یا زیرەک",
            sorani = "تاقیکردنەوەی قسەکردنی زیرەک",
            arabic = "تحدي النطق الذكي"
        ),
        "l4_sub" to LocalizedText(
            badini = "دەنگێ خۆ ب ڕاهێنەرێ زیرەک پشکنین بکە",
            sorani = "دەنگت بە ڕاهێنەری زیرەک بپشکنە",
            arabic = "اختبر نطقك مباشرة مع المدرب الذكي"
        ),

        // Vocabulary & Sentences
        "w_tea" to LocalizedText(
            badini = "چای",
            sorani = "چا",
            arabic = "شاي"
        ),
        "w_coffee" to LocalizedText(
            badini = "قەهوە",
            sorani = "قاوە",
            arabic = "قهوة"
        ),
        "w_sugar" to LocalizedText(
            badini = "شەکر",
            sorani = "شەکر",
            arabic = "سكر"
        ),
        "w_milk" to LocalizedText(
            badini = "شیر",
            sorani = "شیر",
            arabic = "حليب"
        ),
        "w_tea_or_coffee" to LocalizedText(
            badini = "چای یان قەهوە ب زەحمەت.",
            sorani = "چا یان قاوە تکایە.",
            arabic = "شاي أو قهوة من فضلك."
        ),
        "w_good_morning" to LocalizedText(
            badini = "سپێدە باش",
            sorani = "بەیانی باش",
            arabic = "صباح الخير"
        ),
        "w_hello" to LocalizedText(
            badini = "سڵاڤ",
            sorani = "سڵاو",
            arabic = "مرحباً"
        ),
        "w_thank_you" to LocalizedText(
            badini = "سوپاس",
            sorani = "سوپاس",
            arabic = "شكراً لك"
        ),
        "w_please" to LocalizedText(
            badini = "ب زەحمەت",
            sorani = "تکایە",
            arabic = "من فضلك"
        ),
        "w_goodbye" to LocalizedText(
            badini = "خاتر خاستن",
            sorani = "خوات لەگەڵ",
            arabic = "مع السلامة"
        ),
        "w_friend" to LocalizedText(
            badini = "هەڤال",
            sorani = "هاوڕێ",
            arabic = "صديق"
        ),
        "w_water" to LocalizedText(
            badini = "ئاڤ",
            sorani = "ئاو",
            arabic = "ماء"
        ),
        "w_teacher" to LocalizedText(
            badini = "مامۆستا",
            sorani = "مامۆستا",
            arabic = "معلّم"
        ),
        "w_my_name_is" to LocalizedText(
            badini = "ناڤێ من ئازادە.",
            sorani = "ناوی من ئازادە.",
            arabic = "اسمي آزاد."
        ),
        "w_nice_to_meet_you" to LocalizedText(
            badini = "خۆشحالم ب نیاسینا تە.",
            sorani = "خۆشحاڵم بە ناسینت.",
            arabic = "سعيد بلقائك."
        ),
        "w_i_am_from_kurdistan" to LocalizedText(
            badini = "ئەز ژ کوردستانێ مە.",
            sorani = "من لە کوردستانم.",
            arabic = "أنا من كردستان."
        ),
        "w_how_are_you" to LocalizedText(
            badini = "تو چاوایی؟",
            sorani = "تۆ چۆنیت؟",
            arabic = "كيف حالك؟"
        ),
        "w_i_am_fine" to LocalizedText(
            badini = "ئەز گەلەک باشم، سوپاس.",
            sorani = "من زۆر باشم، سوپاس.",
            arabic = "أنا بخير جداً، شكراً."
        ),
        "w_where_from" to LocalizedText(
            badini = "تو خەلکێ کیرێ یی؟",
            sorani = "تۆ خەڵکی کوێیت؟",
            arabic = "من أين أنت؟"
        ),
        "w_see_you_tomorrow" to LocalizedText(
            badini = "سوباهی دێ تە بینم.",
            sorani = "سبەی دەتبینمەوە.",
            arabic = "أراك غداً."
        ),
        "w_welcome" to LocalizedText(
            badini = "ب خێر هاتی",
            sorani = "بەخێربێیت",
            arabic = "أهلاً وسهلاً"
        ),

        // Placement test prompts
        "pq_1" to LocalizedText(
            badini = "مانایا 'Good morning' چییە؟",
            sorani = "واتای 'Good morning' چییە؟",
            arabic = "ما معنى 'Good morning'؟"
        ),
        "pq_2" to LocalizedText(
            badini = "ڕەستا دروست هەلبژێرە:",
            sorani = "ڕستە ڕاستەکە هەڵبژێرە:",
            arabic = "اختر الجملة الصحيحة:"
        ),
        "pq_3" to LocalizedText(
            badini = "کیژ ڕەستە دەمێ بۆری نیشان ددەت؟",
            sorani = "کام وشە کاتی ڕابردوو نیشان دەدات؟",
            arabic = "أي جملة تدل على الزمن الماضي؟"
        ),
        "pq_4" to LocalizedText(
            badini = "بۆشاییێ تەمام بکە: 'If I had more time, I ___ travel more.'",
            sorani = "بۆشاییەکە پڕ بکەرەوە: 'If I had more time, I ___ travel more.'",
            arabic = "أكمل الفراغ: 'If I had more time, I ___ travel more.'"
        ),
        "pq_5" to LocalizedText(
            badini = "نێزیکترین مانا بۆ 'reluctant' چییە؟",
            sorani = "نزیکترین واتا بۆ 'reluctant' چییە؟",
            arabic = "ما أقرب معنى لكلمة 'reluctant'؟"
        ),
        "pq_5_opt_a" to LocalizedText(
            badini = "دلخۆش و ئامادە",
            sorani = "دڵخۆش و ئامادە",
            arabic = "متحمس ومستعد"
        ),
        "pq_5_opt_b" to LocalizedText(
            badini = "دودل و بێ خواست",
            sorani = "دوو دڵ و بێ ویست",
            arabic = "متردد وغير راغب"
        ),
        "pq_5_opt_c" to LocalizedText(
            badini = "بلەز و ب هێز",
            sorani = "خێرا و بەهێز",
            arabic = "سريع وقوي"
        ),
        "pq_6" to LocalizedText(
            badini = "ڕەستا فەرمی یا دروست هەلبژێرە:",
            sorani = "ڕستە فەرمییە ئەکادیمییەکە هەڵبژێرە:",
            arabic = "اختر الجملة الأكاديمية الأكثر دقة:"
        ),

        // Additional Lessons (A0, A2, B1, B2, C1)
        "l_a0_1_title" to LocalizedText(
            badini = "پەیڤێن سەرەتایی",
            sorani = "وشە سەرەتاییەکان",
            arabic = "الكلمات الأولى"
        ),
        "l_a0_1_sub" to LocalizedText(
            badini = "ئاڤ، پەرتۆک، سڵاڤ",
            sorani = "ئاو، کتێب، سڵاو",
            arabic = "ماء، كتاب، مرحباً"
        ),
        "l_a0_2_title" to LocalizedText(
            badini = "دەنگێ خۆ بێژە A0",
            sorani = "دەنگت بڵێ A0",
            arabic = "نطق المستوى A0"
        ),
        "l_a0_2_sub" to LocalizedText(
            badini = "سادەترین پەیڤێن ئینگلیزی",
            sorani = "سادەترین وشەکانی ئینگلیزی",
            arabic = "أبسط عبارات الإنجليزية"
        ),
        "l_a2_1_title" to LocalizedText(
            badini = "رۆتینێ ڕۆژانە",
            sorani = "ڕۆتینی ڕۆژانە",
            arabic = "الروتين اليومي"
        ),
        "l_a2_1_sub" to LocalizedText(
            badini = "دەم، کار و هەڤالینی",
            sorani = "کات، کار و هاوڕێیەتی",
            arabic = "الوقت والعمل والأصدقاء"
        ),
        "l_a2_2_title" to LocalizedText(
            badini = "ئاخفتنا ڕۆژانە A2",
            sorani = "قسەکردنی ڕۆژانە A2",
            arabic = "تحدّث بثقة A2"
        ),
        "l_a2_2_sub" to LocalizedText(
            badini = "ڕەستێن گەشت و کڕینێ",
            sorani = "ڕستەکانی گەشت و بازاڕکردن",
            arabic = "جمل السفر والتسوق"
        ),
        "l_b1_1_title" to LocalizedText(
            badini = "گەشت و پلاندانان",
            sorani = "گەشتکردن و پلاندانان",
            arabic = "السفر والتخطيط"
        ),
        "l_b1_1_sub" to LocalizedText(
            badini = "دەربڕینا بۆچوونان و چیرۆکان",
            sorani = "دەربڕینی بۆچوون و چیرۆک",
            arabic = "التعبير عن الخطط والآراء"
        ),
        "l_b1_2_title" to LocalizedText(
            badini = "ئاخفتنا ناڤنجی B1",
            sorani = "قسەکردنی ناوەندی B1",
            arabic = "محادثة متوسطة B1"
        ),
        "l_b1_2_sub" to LocalizedText(
            badini = "ڕەوانبێژیا گفتوگۆیان",
            sorani = "پاراوکردنی گفتوگۆ",
            arabic = "طلاقة الحوار اليومي"
        ),
        "l_b2_1_title" to LocalizedText(
            badini = "کار و گەنگەشە",
            sorani = "کار و گفتوگۆ",
            arabic = "العمل والمناقشة"
        ),
        "l_b2_1_sub" to LocalizedText(
            badini = "ئینگلیزیا فەرمی یا کاری",
            sorani = "ئینگلیزی فەرمی کارکردن",
            arabic = "الإنجليزية المهنية الرسمية"
        ),
        "l_b2_2_title" to LocalizedText(
            badini = "ڕاهێنانا B2",
            sorani = "ڕاهێنانی B2",
            arabic = "تحدي الطلاقة B2"
        ),
        "l_b2_2_sub" to LocalizedText(
            badini = "شیکرنا ڕەستێن درێژ",
            sorani = "شیکردنەوەی ڕستە درێژەکان",
            arabic = "نطق الجمل المركّبة"
        ),
        "l_c1_1_title" to LocalizedText(
            badini = "ئاستێ ئەکادیمی C1",
            sorani = "ئاستی ئەکادیمی C1",
            arabic = "المستوى الأكاديمي C1"
        ),
        "l_c1_1_sub" to LocalizedText(
            badini = "دەربڕینێن ئاڵۆز و ورد",
            sorani = "دەربڕینە ورد و ئاڵۆزەکان",
            arabic = "التراكيب الدقيقة والبليغة"
        ),
        "l_c1_2_title" to LocalizedText(
            badini = "دەربڕینا C1",
            sorani = "دەربڕینی C1",
            arabic = "نطق المستوى المتقدم C1"
        ),
        "l_c1_2_sub" to LocalizedText(
            badini = "ئاخفتنا وەکی خەلکێ سەرەکی",
            sorani = "قسەکردن وەک ئاخێوەری ڕەسەن",
            arabic = "التحدث بطلاقة عالية"
        ),
        "w_book" to LocalizedText(
            badini = "پەرتۆک",
            sorani = "کتێب",
            arabic = "كتاب"
        ),
        "w_yes" to LocalizedText(
            badini = "بەلێ",
            sorani = "بەڵێ",
            arabic = "نعم"
        ),
        "w_no" to LocalizedText(
            badini = "نەخێر",
            sorani = "نەخێر",
            arabic = "لا"
        ),
        "w_every_day" to LocalizedText(
            badini = "ئەز هەر ڕۆژ ئینگلیزیێ دخوینم.",
            sorani = "من هەموو ڕۆژێک ئینگلیزی دەخوێنم.",
            arabic = "أدرس الإنجليزية كل يوم."
        ),
        "w_airport_help" to LocalizedText(
            badini = "دەستویریێ ددەی، ئۆتێل ل کیرێ یە؟",
            sorani = "ببوورە، هۆتێلەکە لە کوێیە؟",
            arabic = "عذراً، أين يقع الفندق؟"
        ),
        "w_plan_travel" to LocalizedText(
            badini = "حەفتیا بهێت ئەز دێ گەشتێ کەم.",
            sorani = "هەفتەی داهاتوو گەشت دەکەم.",
            arabic = "أخطط للسفر الأسبوع المقبل."
        ),
        "w_opinion" to LocalizedText(
            badini = "ب بۆچوونا من ئەڤ پلانە گەلەک باشە.",
            sorani = "بە بۆچوونی من ئەم پلانە زۆر باشە.",
            arabic = "في رأيي، هذه الخطة رائعة جداً."
        ),
        "w_meeting" to LocalizedText(
            badini = "کۆمبوون دەمژمێر نەهـ دەستپێدکەت.",
            sorani = "کۆبوونەوەکە کاتژمێر نۆ دەست پێ دەکات.",
            arabic = "سيبدأ الاجتماع الساعة التاسعة."
        ),
        "w_reluctant" to LocalizedText(
            badini = "دودل / بێ خواست",
            sorani = "دوو دڵ / بێ ویست",
            arabic = "متردد"
        ),
        "w_despite" to LocalizedText(
            badini = "سەرەڕای ئاستەنگان، ئەم سەرکەفتین.",
            sorani = "سەرەڕای کێشەکان، سەرکەوتین.",
            arabic = "رغم التحديات، حققنا النجاح."
        )
    )

    fun uiText(key: String, language: NativeLanguage): String =
        ui[key]?.get(language) ?: key

    fun contentText(key: String, language: NativeLanguage): String =
        content[key]?.get(language) ?: key
}
