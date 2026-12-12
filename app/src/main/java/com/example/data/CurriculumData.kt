package com.example.data

import com.example.model.CefrLevel
import com.example.model.LessonDefinition
import com.example.model.ListeningExercise
import com.example.model.MeaningExercise
import com.example.model.PhonicsCategory
import com.example.model.PhonicsSound
import com.example.model.PictureChoiceExercise
import com.example.model.PictureChoiceOption
import com.example.model.PictureVocabKind
import com.example.model.PlacementOption
import com.example.model.PlacementQuestion
import com.example.model.SentenceBuildingExercise
import com.example.model.SpeakingExercise
import com.example.model.SpeakingPromptCard
import com.example.model.SpellingExercise
import com.example.model.UnitDefinition

object CurriculumData {

    val placementQuestions: List<PlacementQuestion> = listOf(
        PlacementQuestion(
            id = "pq1",
            targetLevel = CefrLevel.A0,
            questionKey = "pq_1",
            englishPrompt = "Good morning",
            options = listOf(
                PlacementOption("a", translationKey = "w_good_morning"),
                PlacementOption("b", translationKey = "w_goodbye"),
                PlacementOption("c", translationKey = "w_water")
            ),
            correctOptionId = "a"
        ),
        PlacementQuestion(
            id = "pq2",
            targetLevel = CefrLevel.A1,
            questionKey = "pq_2",
            englishPrompt = "",
            options = listOf(
                PlacementOption("a", englishText = "She are a teacher."),
                PlacementOption("b", englishText = "She is a teacher."),
                PlacementOption("c", englishText = "She am a teacher.")
            ),
            correctOptionId = "b"
        ),
        PlacementQuestion(
            id = "pq3",
            targetLevel = CefrLevel.A2,
            questionKey = "pq_3",
            englishPrompt = "",
            options = listOf(
                PlacementOption("a", englishText = "We went to Duhok yesterday."),
                PlacementOption("b", englishText = "We go to Duhok tomorrow."),
                PlacementOption("c", englishText = "We are going to Duhok now.")
            ),
            correctOptionId = "a"
        ),
        PlacementQuestion(
            id = "pq4",
            targetLevel = CefrLevel.B1,
            questionKey = "pq_4",
            englishPrompt = "If I had more time, I ___ travel more.",
            options = listOf(
                PlacementOption("a", englishText = "will"),
                PlacementOption("b", englishText = "would"),
                PlacementOption("c", englishText = "am")
            ),
            correctOptionId = "b"
        ),
        PlacementQuestion(
            id = "pq5",
            targetLevel = CefrLevel.B2,
            questionKey = "pq_5",
            englishPrompt = "reluctant",
            options = listOf(
                PlacementOption("a", translationKey = "pq_5_opt_a"),
                PlacementOption("b", translationKey = "pq_5_opt_b"),
                PlacementOption("c", translationKey = "pq_5_opt_c")
            ),
            correctOptionId = "b"
        ),
        PlacementQuestion(
            id = "pq6",
            targetLevel = CefrLevel.C1,
            questionKey = "pq_6",
            englishPrompt = "",
            options = listOf(
                PlacementOption("a", englishText = "Despite the initial setback, the research yielded compelling insights."),
                PlacementOption("b", englishText = "Despite of the setback, the research made good things."),
                PlacementOption("c", englishText = "Although the setback, the research did insights.")
            ),
            correctOptionId = "a"
        )
    )

    fun evaluatePlacementLevel(correctCount: Int): CefrLevel = when {
        correctCount <= 1 -> CefrLevel.A0
        correctCount == 2 -> CefrLevel.A1
        correctCount == 3 -> CefrLevel.A2
        correctCount == 4 -> CefrLevel.B1
        correctCount == 5 -> CefrLevel.B2
        else -> CefrLevel.C1
    }

    val phonicsVowels: List<PhonicsSound> = listOf(
        PhonicsSound("v_ah", "ɑ", "hot", "o", PhonicsCategory.VOWEL),
        PhonicsSound("v_ae", "æ", "cat", "a", PhonicsCategory.VOWEL),
        PhonicsSound("v_uh", "ʌ", "but", "u", PhonicsCategory.VOWEL),
        PhonicsSound("v_eh", "ɛ", "bed", "e", PhonicsCategory.VOWEL),
        PhonicsSound("v_ei", "eɪ", "say", "ay", PhonicsCategory.VOWEL),
        PhonicsSound("v_ih", "ɪ", "ship", "i", PhonicsCategory.VOWEL),
        PhonicsSound("v_ee", "iː", "sheep", "ee", PhonicsCategory.VOWEL),
        PhonicsSound("v_ou", "oʊ", "boat", "oa", PhonicsCategory.VOWEL),
        PhonicsSound("v_uu", "ʊ", "foot", "oo", PhonicsCategory.VOWEL),
        PhonicsSound("v_oo", "uː", "food", "oo", PhonicsCategory.VOWEL),
        PhonicsSound("v_au", "aʊ", "cow", "ow", PhonicsCategory.VOWEL),
        PhonicsSound("v_oi", "ɔɪ", "boy", "oy", PhonicsCategory.VOWEL)
    )

    val phonicsConsonants: List<PhonicsSound> = listOf(
        PhonicsSound("c_b", "b", "book", "b", PhonicsCategory.CONSONANT),
        PhonicsSound("c_ch", "tʃ", "chair", "ch", PhonicsCategory.CONSONANT),
        PhonicsSound("c_d", "d", "day", "d", PhonicsCategory.CONSONANT),
        PhonicsSound("c_f", "f", "fish", "f", PhonicsCategory.CONSONANT),
        PhonicsSound("c_g", "ɡ", "go", "g", PhonicsCategory.CONSONANT),
        PhonicsSound("c_h", "h", "hello", "h", PhonicsCategory.CONSONANT),
        PhonicsSound("c_th1", "θ", "thank", "th", PhonicsCategory.CONSONANT),
        PhonicsSound("c_th2", "ð", "that", "th", PhonicsCategory.CONSONANT),
        PhonicsSound("c_sh", "ʃ", "she", "sh", PhonicsCategory.CONSONANT)
    )

    val a1Unit1Lessons: List<LessonDefinition> = listOf(
        LessonDefinition(
            id = "a1_u1_l1",
            unitId = "unit_a1_1",
            level = CefrLevel.A1,
            orderIndex = 1,
            titleKey = "l1_title",
            subtitleKey = "l1_sub",
            xpReward = 25,
            exercises = listOf(
                PictureChoiceExercise(
                    id = "l1_e0",
                    promptKey = "exercise_picture_prompt",
                    englishTarget = "tea",
                    isNewWord = true,
                    options = listOf(
                        PictureChoiceOption("coffee", "w_coffee", PictureVocabKind.COFFEE),
                        PictureChoiceOption("tea", "w_tea", PictureVocabKind.TEA),
                        PictureChoiceOption("sugar", "w_sugar", PictureVocabKind.SUGAR),
                        PictureChoiceOption("milk", "w_milk", PictureVocabKind.MILK)
                    ),
                    correctOptionId = "tea"
                ),
                MeaningExercise(
                    id = "l1_e1",
                    promptKey = "exercise_meaning_prompt",
                    englishTarget = "Good morning",
                    askEnglishToNative = true,
                    optionsKeys = listOf("w_good_morning", "w_goodbye", "w_thank_you"),
                    correctOptionKey = "w_good_morning"
                ),
                MeaningExercise(
                    id = "l1_e1b",
                    promptKey = "exercise_meaning_prompt",
                    englishTarget = "w_coffee",
                    askEnglishToNative = false,
                    optionsKeys = emptyList(),
                    correctOptionKey = "",
                    englishOptions = listOf("coffee", "tea", "welcome"),
                    correctEnglishOption = "coffee"
                ),
                ListeningExercise(
                    id = "l1_e2",
                    promptKey = "exercise_listen_prompt",
                    englishTarget = "Hello, thank you very much.",
                    sentencePrefix = "Hello,",
                    sentenceSuffix = "very much.",
                    wordChoices = listOf("thank you", "morning", "goodbye", "water"),
                    correctWord = "thank you"
                ),
                SpellingExercise(
                    id = "l1_e3",
                    promptKey = "exercise_spell_prompt",
                    englishTarget = "TEA",
                    meaningKey = "w_tea",
                    hint = "T _ A"
                ),
                MeaningExercise(
                    id = "l1_e4",
                    promptKey = "exercise_meaning_prompt",
                    englishTarget = "Please",
                    askEnglishToNative = true,
                    optionsKeys = listOf("w_friend", "w_please", "w_welcome"),
                    correctOptionKey = "w_please"
                )
            )
        ),
        LessonDefinition(
            id = "a1_u1_l2",
            unitId = "unit_a1_1",
            level = CefrLevel.A1,
            orderIndex = 2,
            titleKey = "l2_title",
            subtitleKey = "l2_sub",
            xpReward = 30,
            exercises = listOf(
                PictureChoiceExercise(
                    id = "l2_e0",
                    promptKey = "exercise_picture_prompt",
                    englishTarget = "water",
                    isNewWord = true,
                    options = listOf(
                        PictureChoiceOption("water", "w_water", PictureVocabKind.WATER),
                        PictureChoiceOption("coffee", "w_coffee", PictureVocabKind.COFFEE),
                        PictureChoiceOption("friend", "w_friend", PictureVocabKind.FRIEND),
                        PictureChoiceOption("teacher", "w_teacher", PictureVocabKind.TEACHER)
                    ),
                    correctOptionId = "water"
                ),
                SentenceBuildingExercise(
                    id = "l2_e1",
                    promptKey = "exercise_sentence_prompt",
                    englishTarget = "My name is Azad",
                    meaningKey = "w_my_name_is",
                    distractorWords = listOf("are", "from")
                ),
                ListeningExercise(
                    id = "l2_e2",
                    promptKey = "exercise_listen_prompt",
                    englishTarget = "Nice to meet you!",
                    sentencePrefix = "Nice to",
                    sentenceSuffix = "you!",
                    wordChoices = listOf("meet", "thank", "name", "good"),
                    correctWord = "meet"
                ),
                SentenceBuildingExercise(
                    id = "l2_e3",
                    promptKey = "exercise_sentence_prompt",
                    englishTarget = "I am from Kurdistan",
                    meaningKey = "w_i_am_from_kurdistan",
                    distractorWords = listOf("is", "tomorrow")
                ),
                SpellingExercise(
                    id = "l2_e4",
                    promptKey = "exercise_spell_prompt",
                    englishTarget = "FRIEND",
                    meaningKey = "w_friend",
                    hint = "F R _ E N _"
                )
            )
        ),
        LessonDefinition(
            id = "a1_u1_l3",
            unitId = "unit_a1_1",
            level = CefrLevel.A1,
            orderIndex = 3,
            titleKey = "l3_title",
            subtitleKey = "l3_sub",
            xpReward = 35,
            exercises = listOf(
                ListeningExercise(
                    id = "l3_e1",
                    promptKey = "exercise_listen_prompt",
                    englishTarget = "How are you today?",
                    sentencePrefix = "How",
                    sentenceSuffix = "you today?",
                    wordChoices = listOf("are", "is", "am", "was"),
                    correctWord = "are"
                ),
                SentenceBuildingExercise(
                    id = "l3_e2",
                    promptKey = "exercise_sentence_prompt",
                    englishTarget = "Tea or coffee please",
                    meaningKey = "w_tea_or_coffee",
                    distractorWords = listOf("sugar", "milk")
                ),
                MeaningExercise(
                    id = "l3_e3",
                    promptKey = "exercise_meaning_prompt",
                    englishTarget = "See you tomorrow",
                    askEnglishToNative = true,
                    optionsKeys = listOf("w_see_you_tomorrow", "w_how_are_you", "w_where_from"),
                    correctOptionKey = "w_see_you_tomorrow"
                ),
                SpellingExercise(
                    id = "l3_e4",
                    promptKey = "exercise_spell_prompt",
                    englishTarget = "TEACHER",
                    meaningKey = "w_teacher",
                    hint = "T E _ C H _ R"
                )
            )
        ),
        LessonDefinition(
            id = "a1_u1_l4",
            unitId = "unit_a1_1",
            level = CefrLevel.A1,
            orderIndex = 4,
            titleKey = "l4_title",
            subtitleKey = "l4_sub",
            xpReward = 45,
            exercises = listOf(
                SpeakingExercise(
                    id = "l4_e1",
                    promptKey = "exercise_speak_prompt",
                    englishTarget = "Good morning, nice to meet you.",
                    meaningKey = "w_nice_to_meet_you",
                    phoneticGuide = "/ɡʊd ˈmɔːrnɪŋ, naɪs tuː miːt juː/"
                ),
                SpeakingExercise(
                    id = "l4_e2",
                    promptKey = "exercise_speak_prompt",
                    englishTarget = "How are you today? Thank you.",
                    meaningKey = "w_how_are_you",
                    phoneticGuide = "/haʊ ɑːr juː təˈdeɪ? θæŋk juː/"
                ),
                SpeakingExercise(
                    id = "l4_e3",
                    promptKey = "exercise_speak_prompt",
                    englishTarget = "I am from Kurdistan and I am learning English.",
                    meaningKey = "w_i_am_from_kurdistan",
                    phoneticGuide = "/aɪ æm frʌm ˈkɜːrdɪstæn ænd aɪ æm ˈlɜːrnɪŋ ˈɪŋɡlɪʃ/"
                )
            )
        )
    )

    val phonicsDrillLesson: LessonDefinition = LessonDefinition(
        id = "phonics_drill",
        unitId = "unit_a1_1",
        level = CefrLevel.A1,
        orderIndex = 99,
        titleKey = "sounds_title",
        subtitleKey = "sounds_subtitle",
        xpReward = 10,
        exercises = listOf(
            ListeningExercise(
                id = "ph_e1",
                promptKey = "sound_drill_prompt",
                englishTarget = "sheep",
                sentencePrefix = "/iː/ →",
                sentenceSuffix = "",
                wordChoices = listOf("sheep", "ship", "cat", "hot"),
                correctWord = "sheep"
            ),
            ListeningExercise(
                id = "ph_e2",
                promptKey = "sound_drill_prompt",
                englishTarget = "chair",
                sentencePrefix = "/tʃ/ →",
                sentenceSuffix = "",
                wordChoices = listOf("chair", "she", "book", "day"),
                correctWord = "chair"
            ),
            ListeningExercise(
                id = "ph_e3",
                promptKey = "sound_drill_prompt",
                englishTarget = "thank",
                sentencePrefix = "/θ/ →",
                sentenceSuffix = "",
                wordChoices = listOf("thank", "fish", "boat", "say"),
                correctWord = "thank"
            ),
            ListeningExercise(
                id = "ph_e4",
                promptKey = "sound_drill_prompt",
                englishTarget = "boat",
                sentencePrefix = "/oʊ/ →",
                sentenceSuffix = "",
                wordChoices = listOf("boat", "foot", "bed", "cow"),
                correctWord = "boat"
            )
        )
    )

    val a0Unit1Lessons: List<LessonDefinition> = listOf(
        LessonDefinition(
            id = "a0_u1_l1",
            unitId = "unit_a0_1",
            level = CefrLevel.A0,
            orderIndex = 1,
            titleKey = "l_a0_1_title",
            subtitleKey = "l_a0_1_sub",
            xpReward = 20,
            exercises = listOf(
                PictureChoiceExercise(
                    id = "a0_e1",
                    promptKey = "exercise_picture_prompt",
                    englishTarget = "book",
                    isNewWord = true,
                    options = listOf(
                        PictureChoiceOption("book", "w_book", PictureVocabKind.BOOK),
                        PictureChoiceOption("water", "w_water", PictureVocabKind.WATER),
                        PictureChoiceOption("tea", "w_tea", PictureVocabKind.TEA),
                        PictureChoiceOption("milk", "w_milk", PictureVocabKind.MILK)
                    ),
                    correctOptionId = "book"
                ),
                MeaningExercise(
                    id = "a0_e2",
                    promptKey = "exercise_meaning_prompt",
                    englishTarget = "Hello",
                    askEnglishToNative = true,
                    optionsKeys = listOf("w_hello", "w_goodbye", "w_book"),
                    correctOptionKey = "w_hello"
                ),
                SpellingExercise(
                    id = "a0_e3",
                    promptKey = "exercise_spell_prompt",
                    englishTarget = "BOOK",
                    meaningKey = "w_book",
                    hint = "B _ _ K"
                )
            )
        ),
        LessonDefinition(
            id = "a0_u1_l2",
            unitId = "unit_a0_1",
            level = CefrLevel.A0,
            orderIndex = 2,
            titleKey = "l_a0_2_title",
            subtitleKey = "l_a0_2_sub",
            xpReward = 25,
            exercises = listOf(
                ListeningExercise(
                    id = "a0_e4",
                    promptKey = "exercise_listen_prompt",
                    englishTarget = "Hello, water please.",
                    sentencePrefix = "Hello,",
                    sentenceSuffix = "please.",
                    wordChoices = listOf("water", "book", "milk", "tea"),
                    correctWord = "water"
                ),
                SpeakingExercise(
                    id = "a0_e5",
                    promptKey = "exercise_speak_prompt",
                    englishTarget = "Hello, thank you.",
                    meaningKey = "w_thank_you",
                    phoneticGuide = "/həˈloʊ, θæŋk juː/"
                )
            )
        )
    )

    val a2Unit1Lessons: List<LessonDefinition> = listOf(
        LessonDefinition(
            id = "a2_u1_l1",
            unitId = "unit_a2_1",
            level = CefrLevel.A2,
            orderIndex = 1,
            titleKey = "l_a2_1_title",
            subtitleKey = "l_a2_1_sub",
            xpReward = 35,
            exercises = listOf(
                SentenceBuildingExercise(
                    id = "a2_e1",
                    promptKey = "exercise_sentence_prompt",
                    englishTarget = "I study English every day",
                    meaningKey = "w_every_day",
                    distractorWords = listOf("studies", "yesterday")
                ),
                ListeningExercise(
                    id = "a2_e2",
                    promptKey = "exercise_listen_prompt",
                    englishTarget = "Excuse me, where is the hotel?",
                    sentencePrefix = "Excuse me, where is",
                    sentenceSuffix = "?",
                    wordChoices = listOf("the hotel", "the coffee", "the friend", "morning"),
                    correctWord = "the hotel"
                ),
                SpellingExercise(
                    id = "a2_e3",
                    promptKey = "exercise_spell_prompt",
                    englishTarget = "MORNING",
                    meaningKey = "w_good_morning",
                    hint = "M O _ N I _ G"
                )
            )
        ),
        LessonDefinition(
            id = "a2_u1_l2",
            unitId = "unit_a2_1",
            level = CefrLevel.A2,
            orderIndex = 2,
            titleKey = "l_a2_2_title",
            subtitleKey = "l_a2_2_sub",
            xpReward = 40,
            exercises = listOf(
                SpeakingExercise(
                    id = "a2_e4",
                    promptKey = "exercise_speak_prompt",
                    englishTarget = "Excuse me, where is the hotel?",
                    meaningKey = "w_airport_help",
                    phoneticGuide = "/ɪkˈskjuːz miː, wer ɪz ðə hoʊˈtɛl/"
                ),
                SpeakingExercise(
                    id = "a2_e5",
                    promptKey = "exercise_speak_prompt",
                    englishTarget = "I study English every day.",
                    meaningKey = "w_every_day",
                    phoneticGuide = "/aɪ ˈstʌdi ˈɪŋɡlɪʃ ˈɛvri deɪ/"
                )
            )
        )
    )

    val b1Unit1Lessons: List<LessonDefinition> = listOf(
        LessonDefinition(
            id = "b1_u1_l1",
            unitId = "unit_b1_1",
            level = CefrLevel.B1,
            orderIndex = 1,
            titleKey = "l_b1_1_title",
            subtitleKey = "l_b1_1_sub",
            xpReward = 45,
            exercises = listOf(
                SentenceBuildingExercise(
                    id = "b1_e1",
                    promptKey = "exercise_sentence_prompt",
                    englishTarget = "I plan to travel next week",
                    meaningKey = "w_plan_travel",
                    distractorWords = listOf("travelled", "always")
                ),
                ListeningExercise(
                    id = "b1_e2",
                    promptKey = "exercise_listen_prompt",
                    englishTarget = "In my opinion, this plan is great.",
                    sentencePrefix = "In my opinion, this",
                    sentenceSuffix = "is great.",
                    wordChoices = listOf("plan", "coffee", "hotel", "water"),
                    correctWord = "plan"
                )
            )
        ),
        LessonDefinition(
            id = "b1_u1_l2",
            unitId = "unit_b1_1",
            level = CefrLevel.B1,
            orderIndex = 2,
            titleKey = "l_b1_2_title",
            subtitleKey = "l_b1_2_sub",
            xpReward = 50,
            exercises = listOf(
                SpeakingExercise(
                    id = "b1_e3",
                    promptKey = "exercise_speak_prompt",
                    englishTarget = "In my opinion, this plan is really great.",
                    meaningKey = "w_opinion",
                    phoneticGuide = "/ɪn maɪ əˈpɪnjən, ðɪs plæn ɪz ˈrɪəli ɡreɪt/"
                )
            )
        )
    )

    val b2Unit1Lessons: List<LessonDefinition> = listOf(
        LessonDefinition(
            id = "b2_u1_l1",
            unitId = "unit_b2_1",
            level = CefrLevel.B2,
            orderIndex = 1,
            titleKey = "l_b2_1_title",
            subtitleKey = "l_b2_1_sub",
            xpReward = 55,
            exercises = listOf(
                MeaningExercise(
                    id = "b2_e1",
                    promptKey = "exercise_meaning_prompt",
                    englishTarget = "reluctant",
                    askEnglishToNative = true,
                    optionsKeys = listOf("w_reluctant", "w_welcome", "w_thank_you"),
                    correctOptionKey = "w_reluctant"
                ),
                SentenceBuildingExercise(
                    id = "b2_e2",
                    promptKey = "exercise_sentence_prompt",
                    englishTarget = "The meeting will start at nine",
                    meaningKey = "w_meeting",
                    distractorWords = listOf("started", "tomorrow")
                )
            )
        ),
        LessonDefinition(
            id = "b2_u1_l2",
            unitId = "unit_b2_1",
            level = CefrLevel.B2,
            orderIndex = 2,
            titleKey = "l_b2_2_title",
            subtitleKey = "l_b2_2_sub",
            xpReward = 60,
            exercises = listOf(
                SpeakingExercise(
                    id = "b2_e3",
                    promptKey = "exercise_speak_prompt",
                    englishTarget = "The meeting will start promptly at nine.",
                    meaningKey = "w_meeting",
                    phoneticGuide = "/ðə ˈmiːtɪŋ wɪl stɑːrt ˈprɑːmptli æt naɪn/"
                )
            )
        )
    )

    val c1Unit1Lessons: List<LessonDefinition> = listOf(
        LessonDefinition(
            id = "c1_u1_l1",
            unitId = "unit_c1_1",
            level = CefrLevel.C1,
            orderIndex = 1,
            titleKey = "l_c1_1_title",
            subtitleKey = "l_c1_1_sub",
            xpReward = 70,
            exercises = listOf(
                SentenceBuildingExercise(
                    id = "c1_e1",
                    promptKey = "exercise_sentence_prompt",
                    englishTarget = "Despite the challenges we achieved success",
                    meaningKey = "w_despite",
                    distractorWords = listOf("although", "failing")
                ),
                SpellingExercise(
                    id = "c1_e2",
                    promptKey = "exercise_spell_prompt",
                    englishTarget = "RELUCTANT",
                    meaningKey = "w_reluctant",
                    hint = "R E L _ C T _ N T"
                )
            )
        ),
        LessonDefinition(
            id = "c1_u1_l2",
            unitId = "unit_c1_1",
            level = CefrLevel.C1,
            orderIndex = 2,
            titleKey = "l_c1_2_title",
            subtitleKey = "l_c1_2_sub",
            xpReward = 75,
            exercises = listOf(
                SpeakingExercise(
                    id = "c1_e3",
                    promptKey = "exercise_speak_prompt",
                    englishTarget = "Despite the initial challenges, we achieved remarkable success.",
                    meaningKey = "w_despite",
                    phoneticGuide = "/dɪˈspaɪt ði ɪˈnɪʃəl ˈtʃælɪndʒɪz, wiː əˈtʃiːvd rɪˈmɑːrkəbl səkˈsɛs/"
                )
            )
        )
    )

    val units: List<UnitDefinition> = listOf(
        UnitDefinition(
            id = "unit_a0_1",
            level = CefrLevel.A0,
            titleKey = "u_a0_title",
            descriptionKey = "u_a0_desc",
            lessons = a0Unit1Lessons,
            isPlayableNow = true
        ),
        UnitDefinition(
            id = "unit_a1_1",
            level = CefrLevel.A1,
            titleKey = "u_a1_title",
            descriptionKey = "u_a1_desc",
            lessons = a1Unit1Lessons,
            isPlayableNow = true
        ),
        UnitDefinition(
            id = "unit_a2_1",
            level = CefrLevel.A2,
            titleKey = "u_a2_title",
            descriptionKey = "u_a2_desc",
            lessons = a2Unit1Lessons,
            isPlayableNow = true
        ),
        UnitDefinition(
            id = "unit_b1_1",
            level = CefrLevel.B1,
            titleKey = "u_b1_title",
            descriptionKey = "u_b1_desc",
            lessons = b1Unit1Lessons,
            isPlayableNow = true
        ),
        UnitDefinition(
            id = "unit_b2_1",
            level = CefrLevel.B2,
            titleKey = "u_b2_title",
            descriptionKey = "u_b2_desc",
            lessons = b2Unit1Lessons,
            isPlayableNow = true
        ),
        UnitDefinition(
            id = "unit_c1_1",
            level = CefrLevel.C1,
            titleKey = "u_c1_title",
            descriptionKey = "u_c1_desc",
            lessons = c1Unit1Lessons,
            isPlayableNow = true
        )
    )

    val speakingPracticeCards: List<SpeakingPromptCard> = listOf(
        SpeakingPromptCard(
            id = "sp_1",
            level = CefrLevel.A1,
            englishText = "Thank you very much.",
            meaningKey = "w_thank_you",
            phoneticGuide = "/θæŋk juː ˈveri mʌtʃ/"
        ),
        SpeakingPromptCard(
            id = "sp_2",
            level = CefrLevel.A1,
            englishText = "Good morning, how are you?",
            meaningKey = "w_good_morning",
            phoneticGuide = "/ɡʊd ˈmɔːrnɪŋ, haʊ ɑːr juː/"
        ),
        SpeakingPromptCard(
            id = "sp_3",
            level = CefrLevel.A1,
            englishText = "I am from Kurdistan.",
            meaningKey = "w_i_am_from_kurdistan",
            phoneticGuide = "/aɪ æm frʌm ˈkɜːrdɪstæn/"
        ),
        SpeakingPromptCard(
            id = "sp_4",
            level = CefrLevel.A1,
            englishText = "Nice to meet you, my friend.",
            meaningKey = "w_nice_to_meet_you",
            phoneticGuide = "/naɪs tuː miːt juː, maɪ frend/"
        ),
        SpeakingPromptCard(
            id = "sp_5",
            level = CefrLevel.A2,
            englishText = "Could you please speak a little slower?",
            meaningKey = "w_please",
            phoneticGuide = "/kʊd juː pliːz spiːk ə ˈlɪtl ˈsloʊər/"
        )
    )

    fun findLesson(lessonId: String): LessonDefinition? {
        if (lessonId == phonicsDrillLesson.id) return phonicsDrillLesson
        return units.flatMap { it.lessons }.firstOrNull { it.id == lessonId }
    }
}
