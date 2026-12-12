export const CEFR_LEVELS = ["A0", "A1", "A2", "B1", "B2", "C1"];

export const DAILY_PACES = [
  { xp: 15, key: "pace_casual", tagKey: "pace_casual_tag" },
  { xp: 30, key: "pace_regular", tagKey: "pace_regular_tag" },
  { xp: 50, key: "pace_serious", tagKey: "pace_serious_tag" },
  { xp: 80, key: "pace_intense", tagKey: "pace_intense_tag" }
];

export const PLACEMENT_QUESTIONS = [
  {
    id: "pq1",
    questionKey: "pq_1",
    englishPrompt: "Good morning",
    options: [
      { id: "a", translationKey: "w_good_morning" },
      { id: "b", translationKey: "w_goodbye" },
      { id: "c", translationKey: "w_water" }
    ],
    correctOptionId: "a"
  },
  {
    id: "pq2",
    questionKey: "pq_2",
    englishPrompt: "",
    options: [
      { id: "a", englishText: "She are a teacher." },
      { id: "b", englishText: "She is a teacher." },
      { id: "c", englishText: "She am a teacher." }
    ],
    correctOptionId: "b"
  },
  {
    id: "pq3",
    questionKey: "pq_3",
    englishPrompt: "",
    options: [
      { id: "a", englishText: "We went to Duhok yesterday." },
      { id: "b", englishText: "We go to Duhok tomorrow." },
      { id: "c", englishText: "We are going to Duhok now." }
    ],
    correctOptionId: "a"
  },
  {
    id: "pq4",
    questionKey: "pq_4",
    englishPrompt: "If I had more time, I ___ travel more.",
    options: [
      { id: "a", englishText: "will" },
      { id: "b", englishText: "would" },
      { id: "c", englishText: "am" }
    ],
    correctOptionId: "b"
  },
  {
    id: "pq5",
    questionKey: "pq_5",
    englishPrompt: "reluctant",
    options: [
      { id: "a", translationKey: "pq_5_opt_a" },
      { id: "b", translationKey: "pq_5_opt_b" },
      { id: "c", translationKey: "pq_5_opt_c" }
    ],
    correctOptionId: "b"
  },
  {
    id: "pq6",
    questionKey: "pq_6",
    englishPrompt: "",
    options: [
      { id: "a", englishText: "Despite the initial setback, the research yielded compelling insights." },
      { id: "b", englishText: "Despite of the setback, the research made good things." },
      { id: "c", englishText: "Although the setback, the research did insights." }
    ],
    correctOptionId: "a"
  }
];

export function evaluatePlacementLevel(correctCount) {
  if (correctCount <= 1) return "A0";
  if (correctCount === 2) return "A1";
  if (correctCount === 3) return "A2";
  if (correctCount === 4) return "B1";
  if (correctCount === 5) return "B2";
  return "C1";
}

export const PHONICS_VOWELS = [
  { id: "v_ah", ipa: "ɑ", word: "hot", highlight: "o" },
  { id: "v_ae", ipa: "æ", word: "cat", highlight: "a" },
  { id: "v_uh", ipa: "ʌ", word: "but", highlight: "u" },
  { id: "v_eh", ipa: "ɛ", word: "bed", highlight: "e" },
  { id: "v_ei", ipa: "eɪ", word: "say", highlight: "ay" },
  { id: "v_ih", ipa: "ɪ", word: "ship", highlight: "i" },
  { id: "v_ee", ipa: "iː", word: "sheep", highlight: "ee" },
  { id: "v_ou", ipa: "oʊ", word: "boat", highlight: "oa" },
  { id: "v_uu", ipa: "ʊ", word: "foot", highlight: "oo" },
  { id: "v_oo", ipa: "uː", word: "food", highlight: "oo" },
  { id: "v_au", ipa: "aʊ", word: "cow", highlight: "ow" },
  { id: "v_oi", ipa: "ɔɪ", word: "boy", highlight: "oy" }
];

export const PHONICS_CONSONANTS = [
  { id: "c_b", ipa: "b", word: "book", highlight: "b" },
  { id: "c_ch", ipa: "tʃ", word: "chair", highlight: "ch" },
  { id: "c_d", ipa: "d", word: "day", highlight: "d" },
  { id: "c_f", ipa: "f", word: "fish", highlight: "f" },
  { id: "c_g", ipa: "ɡ", word: "go", highlight: "g" },
  { id: "c_h", ipa: "h", word: "hello", highlight: "h" },
  { id: "c_th1", ipa: "θ", word: "thank", highlight: "th" },
  { id: "c_th2", ipa: "ð", word: "that", highlight: "th" },
  { id: "c_sh", ipa: "ʃ", word: "she", highlight: "sh" }
];

export const UNITS = [
  {
    id: "unit_a0_1",
    level: "A0",
    titleKey: "u_a0_title",
    descriptionKey: "u_a0_desc",
    lessons: [
      {
        id: "a0_u1_l1",
        unitId: "unit_a0_1",
        level: "A0",
        orderIndex: 1,
        titleKey: "l_a0_1_title",
        subtitleKey: "l_a0_1_sub",
        xpReward: 20,
        exercises: [
          {
            id: "a0_e1",
            type: "PICTURE_CHOICE",
            promptKey: "exercise_picture_prompt",
            englishTarget: "book",
            isNewWord: true,
            options: [
              { id: "book", labelKey: "w_book", visual: "BOOK" },
              { id: "water", labelKey: "w_water", visual: "WATER" },
              { id: "tea", labelKey: "w_tea", visual: "TEA" },
              { id: "milk", labelKey: "w_milk", visual: "MILK" }
            ],
            correctOptionId: "book"
          },
          {
            id: "a0_e2",
            type: "MEANING",
            promptKey: "exercise_meaning_prompt",
            englishTarget: "Hello",
            askEnglishToNative: true,
            optionsKeys: ["w_hello", "w_goodbye", "w_book"],
            correctOptionKey: "w_hello"
          },
          {
            id: "a0_e3",
            type: "SPELLING",
            promptKey: "exercise_spell_prompt",
            englishTarget: "BOOK",
            meaningKey: "w_book",
            hint: "B _ _ K"
          }
        ]
      },
      {
        id: "a0_u1_l2",
        unitId: "unit_a0_1",
        level: "A0",
        orderIndex: 2,
        titleKey: "l_a0_2_title",
        subtitleKey: "l_a0_2_sub",
        xpReward: 25,
        exercises: [
          {
            id: "a0_e4",
            type: "LISTENING",
            promptKey: "exercise_listen_prompt",
            englishTarget: "Hello, water please.",
            sentencePrefix: "Hello,",
            sentenceSuffix: "please.",
            wordChoices: ["water", "book", "milk", "tea"],
            correctWord: "water"
          },
          {
            id: "a0_e5",
            type: "SPEAKING",
            promptKey: "exercise_speak_prompt",
            englishTarget: "Hello, thank you.",
            meaningKey: "w_thank_you",
            phoneticGuide: "/həˈloʊ, θæŋk juː/"
          }
        ]
      }
    ]
  },
  {
    id: "unit_a1_1",
    level: "A1",
    titleKey: "u_a1_title",
    descriptionKey: "u_a1_desc",
    lessons: [
      {
        id: "a1_u1_l1",
        unitId: "unit_a1_1",
        level: "A1",
        orderIndex: 1,
        titleKey: "l1_title",
        subtitleKey: "l1_sub",
        xpReward: 25,
        exercises: [
          {
            id: "l1_e0",
            type: "PICTURE_CHOICE",
            promptKey: "exercise_picture_prompt",
            englishTarget: "tea",
            isNewWord: true,
            options: [
              { id: "coffee", labelKey: "w_coffee", visual: "COFFEE" },
              { id: "tea", labelKey: "w_tea", visual: "TEA" },
              { id: "sugar", labelKey: "w_sugar", visual: "SUGAR" },
              { id: "milk", labelKey: "w_milk", visual: "MILK" }
            ],
            correctOptionId: "tea"
          },
          {
            id: "l1_e1",
            type: "MEANING",
            promptKey: "exercise_meaning_prompt",
            englishTarget: "Good morning",
            askEnglishToNative: true,
            optionsKeys: ["w_good_morning", "w_goodbye", "w_thank_you"],
            correctOptionKey: "w_good_morning"
          },
          {
            id: "l1_e1b",
            type: "MEANING",
            promptKey: "exercise_meaning_prompt",
            englishTarget: "w_coffee",
            askEnglishToNative: false,
            englishOptions: ["coffee", "tea", "welcome"],
            correctEnglishOption: "coffee"
          },
          {
            id: "l1_e2",
            type: "LISTENING",
            promptKey: "exercise_listen_prompt",
            englishTarget: "Hello, thank you very much.",
            sentencePrefix: "Hello,",
            sentenceSuffix: "very much.",
            wordChoices: ["thank you", "morning", "goodbye", "water"],
            correctWord: "thank you"
          },
          {
            id: "l1_e3",
            type: "SPELLING",
            promptKey: "exercise_spell_prompt",
            englishTarget: "TEA",
            meaningKey: "w_tea",
            hint: "T _ A"
          }
        ]
      },
      {
        id: "a1_u1_l2",
        unitId: "unit_a1_1",
        level: "A1",
        orderIndex: 2,
        titleKey: "l2_title",
        subtitleKey: "l2_sub",
        xpReward: 30,
        exercises: [
          {
            id: "l2_e0",
            type: "PICTURE_CHOICE",
            promptKey: "exercise_picture_prompt",
            englishTarget: "water",
            isNewWord: true,
            options: [
              { id: "water", labelKey: "w_water", visual: "WATER" },
              { id: "coffee", labelKey: "w_coffee", visual: "COFFEE" },
              { id: "friend", labelKey: "w_friend", visual: "FRIEND" },
              { id: "teacher", labelKey: "w_teacher", visual: "TEACHER" }
            ],
            correctOptionId: "water"
          },
          {
            id: "l2_e1",
            type: "SENTENCE_BUILDING",
            promptKey: "exercise_sentence_prompt",
            englishTarget: "My name is Azad",
            meaningKey: "w_my_name_is",
            distractorWords: ["are", "from"]
          },
          {
            id: "l2_e2",
            type: "LISTENING",
            promptKey: "exercise_listen_prompt",
            englishTarget: "Nice to meet you!",
            sentencePrefix: "Nice to",
            sentenceSuffix: "you!",
            wordChoices: ["meet", "thank", "name", "good"],
            correctWord: "meet"
          },
          {
            id: "l2_e3",
            type: "SENTENCE_BUILDING",
            promptKey: "exercise_sentence_prompt",
            englishTarget: "I am from Kurdistan",
            meaningKey: "w_i_am_from_kurdistan",
            distractorWords: ["is", "tomorrow"]
          },
          {
            id: "l2_e4",
            type: "SPELLING",
            promptKey: "exercise_spell_prompt",
            englishTarget: "FRIEND",
            meaningKey: "w_friend",
            hint: "F R _ E N _"
          }
        ]
      },
      {
        id: "a1_u1_l3",
        unitId: "unit_a1_1",
        level: "A1",
        orderIndex: 3,
        titleKey: "l3_title",
        subtitleKey: "l3_sub",
        xpReward: 35,
        exercises: [
          {
            id: "l3_e1",
            type: "LISTENING",
            promptKey: "exercise_listen_prompt",
            englishTarget: "How are you today?",
            sentencePrefix: "How",
            sentenceSuffix: "you today?",
            wordChoices: ["are", "is", "am", "was"],
            correctWord: "are"
          },
          {
            id: "l3_e2",
            type: "SENTENCE_BUILDING",
            promptKey: "exercise_sentence_prompt",
            englishTarget: "Tea or coffee please",
            meaningKey: "w_tea_or_coffee",
            distractorWords: ["sugar", "milk"]
          },
          {
            id: "l3_e3",
            type: "MEANING",
            promptKey: "exercise_meaning_prompt",
            englishTarget: "See you tomorrow",
            askEnglishToNative: true,
            optionsKeys: ["w_see_you_tomorrow", "w_how_are_you", "w_welcome"],
            correctOptionKey: "w_see_you_tomorrow"
          },
          {
            id: "l3_e4",
            type: "SPELLING",
            promptKey: "exercise_spell_prompt",
            englishTarget: "TEACHER",
            meaningKey: "w_teacher",
            hint: "T E _ C H _ R"
          }
        ]
      },
      {
        id: "a1_u1_l4",
        unitId: "unit_a1_1",
        level: "A1",
        orderIndex: 4,
        titleKey: "l4_title",
        subtitleKey: "l4_sub",
        xpReward: 45,
        exercises: [
          {
            id: "l4_e1",
            type: "SPEAKING",
            promptKey: "exercise_speak_prompt",
            englishTarget: "Good morning, nice to meet you.",
            meaningKey: "w_nice_to_meet_you",
            phoneticGuide: "/ɡʊd ˈmɔːrnɪŋ, naɪs tuː miːt juː/"
          },
          {
            id: "l4_e2",
            type: "SPEAKING",
            promptKey: "exercise_speak_prompt",
            englishTarget: "How are you today? Thank you.",
            meaningKey: "w_how_are_you",
            phoneticGuide: "/haʊ ɑːr juː təˈdeɪ? θæŋk juː/"
          },
          {
            id: "l4_e3",
            type: "SPEAKING",
            promptKey: "exercise_speak_prompt",
            englishTarget: "I am from Kurdistan and I am learning English.",
            meaningKey: "w_i_am_from_kurdistan",
            phoneticGuide: "/aɪ æm frʌm ˈkɜːrdɪstæn ænd aɪ æm ˈlɜːrnɪŋ ˈɪŋɡlɪʃ/"
          }
        ]
      }
    ]
  },
  {
    id: "unit_a2_1",
    level: "A2",
    titleKey: "u_a2_title",
    descriptionKey: "u_a2_desc",
    lessons: [
      {
        id: "a2_u1_l1",
        unitId: "unit_a2_1",
        level: "A2",
        orderIndex: 1,
        titleKey: "l_a2_1_title",
        subtitleKey: "l_a2_1_sub",
        xpReward: 35,
        exercises: [
          {
            id: "a2_e1",
            type: "SENTENCE_BUILDING",
            promptKey: "exercise_sentence_prompt",
            englishTarget: "I study English every day",
            meaningKey: "w_every_day",
            distractorWords: ["studies", "yesterday"]
          },
          {
            id: "a2_e2",
            type: "LISTENING",
            promptKey: "exercise_listen_prompt",
            englishTarget: "Excuse me, where is the hotel?",
            sentencePrefix: "Excuse me, where is",
            sentenceSuffix: "?",
            wordChoices: ["the hotel", "the coffee", "the friend", "morning"],
            correctWord: "the hotel"
          },
          {
            id: "a2_e3",
            type: "SPELLING",
            promptKey: "exercise_spell_prompt",
            englishTarget: "MORNING",
            meaningKey: "w_good_morning",
            hint: "M O _ N I _ G"
          }
        ]
      },
      {
        id: "a2_u1_l2",
        unitId: "unit_a2_1",
        level: "A2",
        orderIndex: 2,
        titleKey: "l_a2_2_title",
        subtitleKey: "l_a2_2_sub",
        xpReward: 40,
        exercises: [
          {
            id: "a2_e4",
            type: "SPEAKING",
            promptKey: "exercise_speak_prompt",
            englishTarget: "Excuse me, where is the hotel?",
            meaningKey: "w_airport_help",
            phoneticGuide: "/ɪkˈskjuːz miː, wer ɪz ðə hoʊˈtɛl/"
          },
          {
            id: "a2_e5",
            type: "SPEAKING",
            promptKey: "exercise_speak_prompt",
            englishTarget: "I study English every day.",
            meaningKey: "w_every_day",
            phoneticGuide: "/aɪ ˈstʌdi ˈɪŋɡlɪʃ ˈɛvri deɪ/"
          }
        ]
      }
    ]
  },
  {
    id: "unit_b1_1",
    level: "B1",
    titleKey: "u_b1_title",
    descriptionKey: "u_b1_desc",
    lessons: [
      {
        id: "b1_u1_l1",
        unitId: "unit_b1_1",
        level: "B1",
        orderIndex: 1,
        titleKey: "l_b1_1_title",
        subtitleKey: "l_b1_1_sub",
        xpReward: 45,
        exercises: [
          {
            id: "b1_e1",
            type: "SENTENCE_BUILDING",
            promptKey: "exercise_sentence_prompt",
            englishTarget: "I plan to travel next week",
            meaningKey: "w_plan_travel",
            distractorWords: ["travelled", "always"]
          },
          {
            id: "b1_e2",
            type: "LISTENING",
            promptKey: "exercise_listen_prompt",
            englishTarget: "In my opinion, this plan is great.",
            sentencePrefix: "In my opinion, this",
            sentenceSuffix: "is great.",
            wordChoices: ["plan", "coffee", "hotel", "water"],
            correctWord: "plan"
          }
        ]
      },
      {
        id: "b1_u1_l2",
        unitId: "unit_b1_1",
        level: "B1",
        orderIndex: 2,
        titleKey: "l_b1_2_title",
        subtitleKey: "l_b1_2_sub",
        xpReward: 50,
        exercises: [
          {
            id: "b1_e3",
            type: "SPEAKING",
            promptKey: "exercise_speak_prompt",
            englishTarget: "In my opinion, this plan is really great.",
            meaningKey: "w_opinion",
            phoneticGuide: "/ɪn maɪ əˈpɪnjən, ðɪs plæn ɪz ˈrɪəli ɡreɪt/"
          }
        ]
      }
    ]
  },
  {
    id: "unit_b2_1",
    level: "B2",
    titleKey: "u_b2_title",
    descriptionKey: "u_b2_desc",
    lessons: [
      {
        id: "b2_u1_l1",
        unitId: "unit_b2_1",
        level: "B2",
        orderIndex: 1,
        titleKey: "l_b2_1_title",
        subtitleKey: "l_b2_1_sub",
        xpReward: 55,
        exercises: [
          {
            id: "b2_e1",
            type: "MEANING",
            promptKey: "exercise_meaning_prompt",
            englishTarget: "reluctant",
            askEnglishToNative: true,
            optionsKeys: ["w_reluctant", "w_welcome", "w_thank_you"],
            correctOptionKey: "w_reluctant"
          },
          {
            id: "b2_e2",
            type: "SENTENCE_BUILDING",
            promptKey: "exercise_sentence_prompt",
            englishTarget: "The meeting will start at nine",
            meaningKey: "w_meeting",
            distractorWords: ["started", "tomorrow"]
          }
        ]
      },
      {
        id: "b2_u1_l2",
        unitId: "unit_b2_1",
        level: "B2",
        orderIndex: 2,
        titleKey: "l_b2_2_title",
        subtitleKey: "l_b2_2_sub",
        xpReward: 60,
        exercises: [
          {
            id: "b2_e3",
            type: "SPEAKING",
            promptKey: "exercise_speak_prompt",
            englishTarget: "The meeting will start promptly at nine.",
            meaningKey: "w_meeting",
            phoneticGuide: "/ðə ˈmiːtɪŋ wɪl stɑːrt ˈprɑːmptli æt naɪn/"
          }
        ]
      }
    ]
  },
  {
    id: "unit_c1_1",
    level: "C1",
    titleKey: "u_c1_title",
    descriptionKey: "u_c1_desc",
    lessons: [
      {
        id: "c1_u1_l1",
        unitId: "unit_c1_1",
        level: "C1",
        orderIndex: 1,
        titleKey: "l_c1_1_title",
        subtitleKey: "l_c1_1_sub",
        xpReward: 70,
        exercises: [
          {
            id: "c1_e1",
            type: "SENTENCE_BUILDING",
            promptKey: "exercise_sentence_prompt",
            englishTarget: "Despite the challenges we achieved success",
            meaningKey: "w_despite",
            distractorWords: ["although", "failing"]
          },
          {
            id: "c1_e2",
            type: "SPELLING",
            promptKey: "exercise_spell_prompt",
            englishTarget: "RELUCTANT",
            meaningKey: "w_reluctant",
            hint: "R E L _ C T _ N T"
          }
        ]
      },
      {
        id: "c1_u1_l2",
        unitId: "unit_c1_1",
        level: "C1",
        orderIndex: 2,
        titleKey: "l_c1_2_title",
        subtitleKey: "l_c1_2_sub",
        xpReward: 75,
        exercises: [
          {
            id: "c1_e3",
            type: "SPEAKING",
            promptKey: "exercise_speak_prompt",
            englishTarget: "Despite the initial challenges, we achieved remarkable success.",
            meaningKey: "w_despite",
            phoneticGuide: "/dɪˈspaɪt ði ɪˈnɪʃəl ˈtʃælɪndʒɪz, wiː əˈtʃiːvd rɪˈmɑːrkəbl səkˈsɛs/"
          }
        ]
      }
    ]
  }
];

export const PHONICS_DRILL_LESSON = {
  id: "phonics_drill",
  unitId: "unit_a1_1",
  level: "A1",
  orderIndex: 99,
  titleKey: "sounds_title",
  subtitleKey: "sounds_subtitle",
  xpReward: 10,
  exercises: [
    {
      id: "ph_e1",
      type: "LISTENING",
      promptKey: "sound_drill_prompt",
      englishTarget: "sheep",
      sentencePrefix: "/iː/ →",
      sentenceSuffix: "",
      wordChoices: ["sheep", "ship", "cat", "hot"],
      correctWord: "sheep"
    },
    {
      id: "ph_e2",
      type: "LISTENING",
      promptKey: "sound_drill_prompt",
      englishTarget: "chair",
      sentencePrefix: "/tʃ/ →",
      sentenceSuffix: "",
      wordChoices: ["chair", "she", "book", "day"],
      correctWord: "chair"
    },
    {
      id: "ph_e3",
      type: "LISTENING",
      promptKey: "sound_drill_prompt",
      englishTarget: "thank",
      sentencePrefix: "/θ/ →",
      sentenceSuffix: "",
      wordChoices: ["thank", "fish", "boat", "say"],
      correctWord: "thank"
    },
    {
      id: "ph_e4",
      type: "LISTENING",
      promptKey: "sound_drill_prompt",
      englishTarget: "boat",
      sentencePrefix: "/oʊ/ →",
      sentenceSuffix: "",
      wordChoices: ["boat", "foot", "bed", "cow"],
      correctWord: "boat"
    }
  ]
};

export const SPEAKING_CARDS = [
  { id: "sp_1", level: "A1", englishText: "Thank you very much.", meaningKey: "w_thank_you", phoneticGuide: "/θæŋk juː ˈveri mʌtʃ/" },
  { id: "sp_2", level: "A1", englishText: "Good morning, how are you?", meaningKey: "w_good_morning", phoneticGuide: "/ɡʊd ˈmɔːrnɪŋ, haʊ ɑːr juː/" },
  { id: "sp_3", level: "A1", englishText: "I am from Kurdistan.", meaningKey: "w_i_am_from_kurdistan", phoneticGuide: "/aɪ æm frʌm ˈkɜːrdɪstæn/" },
  { id: "sp_4", level: "A1", englishText: "Nice to meet you, my friend.", meaningKey: "w_nice_to_meet_you", phoneticGuide: "/naɪs tuː miːt juː, maɪ frend/" },
  { id: "sp_5", level: "A2", englishText: "Could you please speak a little slower?", meaningKey: "w_please", phoneticGuide: "/kʊd juː pliːz spiːk ə ˈlɪtl ˈsloʊər/" }
];

export const GUIDEBOOK_PHRASES = [
  { eng: "Tea or coffee?", key: "w_tea_or_coffee" },
  { eng: "Good morning", key: "w_good_morning" },
  { eng: "Thank you", key: "w_thank_you" },
  { eng: "Please", key: "w_please" },
  { eng: "My name is Azad.", key: "w_my_name_is" },
  { eng: "Nice to meet you.", key: "w_nice_to_meet_you" },
  { eng: "How are you?", key: "w_how_are_you" },
  { eng: "I am from Kurdistan.", key: "w_i_am_from_kurdistan" }
];

export function findLesson(lessonId) {
  if (lessonId === PHONICS_DRILL_LESSON.id) return PHONICS_DRILL_LESSON;
  for (const unit of UNITS) {
    const found = unit.lessons.find((l) => l.id === lessonId);
    if (found) return found;
  }
  return null;
}

export function owlFaceSvg(size = 86) {
  return `
    <svg width="${size}" height="${size}" viewBox="0 0 100 100" aria-hidden="true">
      <polygon points="16,30 24,10 36,26" fill="#4BA3FF"/>
      <polygon points="84,30 76,10 64,26" fill="#4BA3FF"/>
      <rect x="10" y="22" width="80" height="56" rx="28" fill="#4BA3FF"/>
      <circle cx="31" cy="52" r="21" fill="#8CC8FF" opacity="0.65"/>
      <circle cx="69" cy="52" r="21" fill="#8CC8FF" opacity="0.65"/>
      <circle cx="32" cy="50" r="15" fill="#FFFFFF"/>
      <circle cx="68" cy="50" r="15" fill="#FFFFFF"/>
      <circle cx="34" cy="50" r="8.5" fill="#0F172A"/>
      <circle cx="66" cy="50" r="8.5" fill="#0F172A"/>
      <circle cx="30" cy="46" r="3" fill="#FFFFFF"/>
      <circle cx="62" cy="46" r="3" fill="#FFFFFF"/>
      <polygon points="43,56 57,56 50,70" fill="#F59E0B"/>
    </svg>
  `;
}

export function pictureVocabSvg(kind) {
  switch (kind) {
    case "TEA":
      return `<svg width="72" height="72" viewBox="0 0 100 100"><ellipse cx="50" cy="79" rx="34" ry="7" fill="#F59E0B"/><ellipse cx="50" cy="76" rx="32" ry="5" fill="#FDE68A"/><path d="M68 40 C86 40 86 64 68 64" fill="none" stroke="#F59E0B" stroke-width="7" stroke-linecap="round"/><rect x="22" y="30" width="52" height="44" rx="16" fill="#FFFFFF" stroke="#DBEAFE" stroke-width="3"/><rect x="20" y="27" width="56" height="8" rx="4" fill="#FBBF24"/><line x1="56" y1="33" x2="56" y2="48" stroke="#94A3B8" stroke-width="2.5"/><rect x="50" y="47" width="12" height="14" rx="3" fill="#E2E8F0"/></svg>`;
    case "COFFEE":
      return `<svg width="72" height="72" viewBox="0 0 100 100"><path d="M68 36 C86 36 86 62 68 62" fill="none" stroke="#334155" stroke-width="7" stroke-linecap="round"/><ellipse cx="46" cy="56" rx="28" ry="26" fill="#BAE6FD"/><ellipse cx="46" cy="63" rx="23" ry="15" fill="#78350F"/><rect x="26" y="18" width="40" height="16" rx="6" fill="#334155"/></svg>`;
    case "SUGAR":
      return `<svg width="72" height="72" viewBox="0 0 100 100"><rect x="20" y="18" width="52" height="64" rx="10" fill="#1A73F7"/><rect x="20" y="18" width="52" height="14" rx="6" fill="#60A5FA"/><ellipse cx="46" cy="53" rx="13" ry="9" fill="#FFFFFF"/><rect x="60" y="64" width="18" height="18" rx="4" fill="#FFFFFF" stroke="#CBD5E1"/><rect x="68" y="50" width="16" height="16" rx="4" fill="#E2E8F0"/></svg>`;
    case "MILK":
      return `<svg width="72" height="72" viewBox="0 0 100 100"><rect x="18" y="22" width="44" height="60" rx="6" fill="#FFFFFF" stroke="#CBD5E1"/><rect x="18" y="16" width="44" height="15" rx="5" fill="#0EA5E9"/><rect x="18" y="56" width="44" height="26" rx="6" fill="#1A73F7"/><rect x="58" y="42" width="26" height="40" rx="6" fill="#BAE6FD"/><rect x="61" y="48" width="20" height="31" rx="4" fill="#FFFFFF"/></svg>`;
    case "WATER":
      return `<svg width="72" height="72" viewBox="0 0 100 100"><rect x="28" y="20" width="44" height="62" rx="10" fill="#BAE6FD"/><rect x="32" y="36" width="36" height="42" rx="7" fill="#0EA5E9"/><circle cx="42" cy="48" r="5" fill="#FFFFFF" opacity="0.85"/></svg>`;
    case "FRIEND":
      return `<svg width="72" height="72" viewBox="0 0 100 100"><circle cx="36" cy="50" r="18" fill="#1A73F7"/><circle cx="64" cy="50" r="18" fill="#F59E0B"/><circle cx="32" cy="47" r="5" fill="#FFFFFF"/><circle cx="68" cy="47" r="5" fill="#FFFFFF"/><circle cx="50" cy="26" r="10" fill="#16A34A"/></svg>`;
    case "TEACHER":
      return `<svg width="72" height="72" viewBox="0 0 100 100"><rect x="14" y="22" width="72" height="48" rx="8" fill="#15803D" stroke="#92400E" stroke-width="5"/><line x1="28" y1="40" x2="66" y2="40" stroke="#FFFFFF" stroke-width="5" stroke-linecap="round"/><line x1="28" y1="53" x2="54" y2="53" stroke="#FDE047" stroke-width="5" stroke-linecap="round"/></svg>`;
    case "BOOK":
    default:
      return `<svg width="72" height="72" viewBox="0 0 100 100"><rect x="22" y="18" width="58" height="66" rx="10" fill="#D97706"/><rect x="20" y="14" width="56" height="66" rx="10" fill="#FBBF24"/><rect x="28" y="10" width="11" height="22" rx="3" fill="#EF4444"/></svg>`;
  }
}
