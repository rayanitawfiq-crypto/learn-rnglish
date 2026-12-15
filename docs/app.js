import {
  ADMIN_EMAIL,
  DEFAULT_FIREBASE_CONFIG,
  FIRESTORE_DATABASE_ID,
  clearSavedFirebaseWebConfig,
  isFirebaseWebConfigured,
  loadFirebaseWebConfig,
  saveFirebaseWebConfig
} from "./firebase-config.js";
import { uiText, contentText } from "./translations.js";
import {
  CEFR_LEVELS,
  DAILY_PACES,
  GUIDEBOOK_PHRASES,
  PHONICS_CONSONANTS,
  PHONICS_DRILL_LESSON,
  PHONICS_VOWELS,
  PLACEMENT_QUESTIONS,
  SPEAKING_CARDS,
  UNITS,
  evaluatePlacementLevel,
  findLesson,
  owlFaceSvg,
  pictureVocabSvg
} from "./curriculum.js";

// --- Firebase v11 ESM CDN ---
const FB_VER = "11.10.0";
import { initializeApp, getApps, deleteApp } from "https://www.gstatic.com/firebasejs/11.10.0/firebase-app.js";
import {
  getAuth,
  initializeAuth,
  indexedDBLocalPersistence,
  browserLocalPersistence,
  browserPopupRedirectResolver,
  GoogleAuthProvider,
  signInWithPopup,
  signInWithRedirect,
  getRedirectResult,
  onAuthStateChanged,
  signOut
} from "https://www.gstatic.com/firebasejs/11.10.0/firebase-auth.js";
import {
  getFirestore,
  doc,
  collection,
  query,
  where,
  orderBy,
  limit,
  onSnapshot,
  setDoc,
  updateDoc,
  deleteDoc,
  addDoc,
  runTransaction,
  serverTimestamp,
  getDoc,
  writeBatch
} from "https://www.gstatic.com/firebasejs/11.10.0/firebase-firestore.js";

let fbApp = null;
let fbAppCheck = null;
let fbAuth = null;
let fbDb = null;
let fbAiModule = null;

// --- Helpers ---
function esc(str) {
  return String(str ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function pairId(a, b) {
  return a < b ? `${a}_${b}` : `${b}_${a}`;
}

function isAdminEmail(email) {
  return String(email || "").trim().toLowerCase() === ADMIN_EMAIL;
}

function isVipUnlocked(profile, email) {
  if (isAdminEmail(email)) return true;
  if (!profile || profile.banned) return false;
  return String(profile.plan || "basic").toLowerCase() === "pro";
}

function todayKey() {
  const d = new Date();
  return `${d.getUTCFullYear()}-${String(d.getUTCMonth() + 1).padStart(2, "0")}-${String(d.getUTCDate()).padStart(2, "0")}`;
}

function yesterdayKey() {
  const d = new Date(Date.now() - 86400000);
  return `${d.getUTCFullYear()}-${String(d.getUTCMonth() + 1).padStart(2, "0")}-${String(d.getUTCDate()).padStart(2, "0")}`;
}

// --- Haptics & Sound FX ---
function vibratePattern(pattern) {
  if (!state.hapticsEnabled) return;
  try {
    if (navigator.vibrate) {
      navigator.vibrate(pattern);
    }
  } catch {
    // ignore unsupported browsers
  }
}

function hapticTap(heavy = false) {
  vibratePattern(heavy ? 22 : 12);
}

function hapticSuccess() {
  vibratePattern([25, 35, 50]);
}

function hapticError() {
  vibratePattern([75, 45, 95, 45, 75]);
}

function hapticCelebrate() {
  vibratePattern([35, 40, 45, 40, 85]);
}

let audioCtx = null;
function ensureAudioCtx() {
  try {
    const Ctx = window.AudioContext || window.webkitAudioContext;
    if (!Ctx) return null;
    if (!audioCtx) audioCtx = new Ctx();
    if (audioCtx.state === "suspended") {
      audioCtx.resume().catch(() => {});
    }
    return audioCtx;
  } catch {
    return null;
  }
}

function playTone(freq = 540, durationMs = 70, type = "sine", delaySec = 0, peakGain = 0.08) {
  if (!state.soundFxEnabled) return;
  try {
    const ctx = ensureAudioCtx();
    if (!ctx) return;
    const startAt = ctx.currentTime + Math.max(0, delaySec);
    const durSec = Math.max(0.03, durationMs / 1000);
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(freq, startAt);
    gain.gain.setValueAtTime(0.0001, startAt);
    gain.gain.linearRampToValueAtTime(peakGain, startAt + 0.01);
    gain.gain.exponentialRampToValueAtTime(0.0005, startAt + durSec);
    osc.connect(gain);
    gain.connect(ctx.destination);
    osc.start(startAt);
    osc.stop(startAt + durSec + 0.01);
  } catch {
    // ignore WebAudio autoplay restrictions
  }
}

function playSuccessChime() {
  if (!state.soundFxEnabled) return;
  // Joyful surprise rising major arpeggio + sparkle overtone
  playTone(523.25, 95, "triangle", 0.00, 0.11);
  playTone(659.25, 95, "triangle", 0.06, 0.12);
  playTone(783.99, 110, "triangle", 0.12, 0.12);
  playTone(1046.50, 210, "sine", 0.18, 0.14);
  playTone(1318.51, 180, "sine", 0.22, 0.07);
}

function playLessonCompleteFanfare() {
  if (!state.soundFxEnabled) return;
  playTone(523.25, 110, "triangle", 0.00, 0.12);
  playTone(659.25, 110, "triangle", 0.08, 0.12);
  playTone(783.99, 120, "triangle", 0.16, 0.13);
  playTone(1046.50, 140, "triangle", 0.24, 0.14);
  playTone(1318.51, 280, "sine", 0.34, 0.15);
}

function playErrorBuzz() {
  if (!state.soundFxEnabled) return;
  // Unpleasant descending wrong-answer buzzer (dissonant low sawtooth/square)
  playTone(215, 130, "sawtooth", 0.00, 0.09);
  playTone(202, 130, "square", 0.00, 0.04);
  playTone(148, 220, "sawtooth", 0.11, 0.10);
  playTone(136, 220, "square", 0.11, 0.04);
}

function speakEnglish(text, slow = false, womanVoice = false) {
  const clean = String(text || "").trim();
  if (!clean || !("speechSynthesis" in window)) return;
  try {
    window.speechSynthesis.cancel();
    const utter = new SpeechSynthesisUtterance(clean);
    utter.lang = "en-US";
    utter.rate = slow ? 0.65 : womanVoice ? 0.96 : 0.92;
    utter.pitch = womanVoice ? 1.12 : 1.0;
    const voices = window.speechSynthesis.getVoices() || [];
    const preferred = voices.find((v) =>
      v.lang.startsWith("en") &&
      (womanVoice ? /Samantha|Karen|Victoria|Aria|Jenny|Zira|Female/i.test(v.name) : true)
    ) || voices.find((v) => v.lang.startsWith("en"));
    if (preferred) utter.voice = preferred;
    window.speechSynthesis.speak(utter);
  } catch {
    // ignore TTS errors
  }
}

function getExerciseAutoSpeech(ex) {
  if (!ex) return "";
  if (ex.type === "PICTURE_CHOICE" || ex.type === "LISTENING" || ex.type === "SPEAKING") {
    return ex.englishTarget || "";
  }
  if (ex.type === "MEANING" && ex.askEnglishToNative) {
    return ex.englishTarget || "";
  }
  return "";
}

function autoSpeakExercise(ex) {
  const txt = getExerciseAutoSpeech(ex);
  if (txt) speakEnglish(txt, false, false);
}

function autoSpeakPlacement(q) {
  if (!q) return;
  if (q.englishPrompt && !String(q.englishPrompt).includes("___")) {
    speakEnglish(q.englishPrompt, false, false);
  }
}

// --- Cross-Browser Mic Recorder (iOS Safari + Android Chrome) ---
class WebAudioRecorder {
  constructor() {
    this.mediaRecorder = null;
    this.stream = null;
    this.chunks = [];
    this.mimeType = "";
  }

  async start() {
    this.chunks = [];
    this.stream = await navigator.mediaDevices.getUserMedia({ audio: true });
    const candidates = [
      "audio/mp4",
      "audio/webm;codecs=opus",
      "audio/webm",
      ""
    ];
    let chosen = "";
    if (typeof MediaRecorder !== "undefined" && typeof MediaRecorder.isTypeSupported === "function") {
      chosen = candidates.find((c) => c === "" || MediaRecorder.isTypeSupported(c)) || "";
    }
    this.mimeType = chosen;
    this.mediaRecorder = chosen
      ? new MediaRecorder(this.stream, { mimeType: chosen })
      : new MediaRecorder(this.stream);
    this.mediaRecorder.ondataavailable = (e) => {
      if (e.data && e.data.size > 0) this.chunks.push(e.data);
    };
    this.mediaRecorder.start(250);
  }

  stopAndGetBase64() {
    return new Promise((resolve) => {
      if (!this.mediaRecorder) {
        resolve(null);
        return;
      }
      const recorder = this.mediaRecorder;
      const mime = recorder.mimeType || this.mimeType || "audio/mp4";
      recorder.onstop = async () => {
        try {
          this.stream?.getTracks().forEach((t) => t.stop());
          const blob = new Blob(this.chunks, { type: mime });
          if (blob.size < 600) {
            resolve(null);
            return;
          }
          const buf = await blob.arrayBuffer();
          const bytes = new Uint8Array(buf);
          let binary = "";
          const chunk = 0x8000;
          for (let i = 0; i < bytes.length; i += chunk) {
            binary += String.fromCharCode(...bytes.subarray(i, i + chunk));
          }
          resolve({ base64: btoa(binary), mimeType: (mime.split(";")[0] || "audio/mp4").trim() });
        } catch {
          resolve(null);
        } finally {
          this.mediaRecorder = null;
          this.stream = null;
        }
      };
      try {
        recorder.stop();
      } catch {
        this.stream?.getTracks().forEach((t) => t.stop());
        this.mediaRecorder = null;
        this.stream = null;
        resolve(null);
      }
    });
  }
}

const micRecorder = new WebAudioRecorder();

// --- Gemini API + Firebase AI Logic (Web) ---
async function callGeminiRest(apiKey, parts, jsonMode = true, { fast = false, temperature = 0.3 } = {}) {
  const models = fast
    ? ["gemini-3.5-flash-lite", "gemini-3.8-flash", "gemini-4-hydrogen"]
    : ["gemini-3.8-flash", "gemini-3.5-flash-lite", "gemini-4-hydrogen"];
  let lastErr = null;
  for (const modelId of models) {
    const url = `https://generativelanguage.googleapis.com/v1beta/models/${modelId}:generateContent`;
    const body = {
      contents: [{ role: "user", parts }],
      generationConfig: jsonMode
        ? { responseMimeType: "application/json", temperature }
        : { temperature }
    };
    const resp = await fetch(url, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "x-goog-api-key": apiKey
      },
      body: JSON.stringify(body)
    });
    const data = await resp.json().catch(() => ({}));
    if (resp.ok) {
      const text = (data?.candidates?.[0]?.content?.parts || [])
        .map((p) => p.text || "")
        .join("")
        .trim();
      if (!text) throw new Error("Gemini returned an empty response.");
      return text;
    }
    const msg = data?.error?.message || `Gemini API error (${resp.status})`;
    const err = new Error(msg);
    err.status = resp.status;
    lastErr = err;
    const isRetriableModelErr = [400, 404, 410, 429, 503].includes(resp.status) ||
      /no longer available|deprecated|not found|not supported/i.test(msg);
    if (!isRetriableModelErr) {
      throw err;
    }
  }
  throw lastErr || new Error("Gemini API unavailable.");
}

async function callGeminiFirebaseAi(parts, { fast = false, temperature = 0.3 } = {}) {
  if (!fbApp) throw new Error("Firebase is not initialized.");
  if (!fbAiModule) {
    fbAiModule = await import(`https://www.gstatic.com/firebasejs/${FB_VER}/firebase-ai.js`);
  }
  const ai = fbAiModule.getAI(fbApp, { backend: new fbAiModule.GoogleAIBackend() });
  const models = fast
    ? ["gemini-3.5-flash-lite", "gemini-4-hydrogen", "gemini-3.8-flash"]
    : ["gemini-4-hydrogen", "gemini-3.5-flash-lite", "gemini-3.8-flash"];
  let lastErr = null;
  for (const modelName of models) {
    try {
      const model = fbAiModule.getGenerativeModel(ai, {
        model: modelName,
        generationConfig: { temperature }
      });
      const res = await model.generateContent(parts);
      return res.response.text();
    } catch (err) {
      lastErr = err;
      const msg = String(err?.message || "");
      if (/app check|401|403|api key|permission|blocked/i.test(msg)) {
        throw err;
      }
    }
  }
  throw lastErr || new Error("Firebase AI unavailable.");
}

function localizedAiConfigError(lang, rawErr) {
  const msg = String(rawErr?.message || "");
  if (/app check|401|403|api key|permission|blocked/i.test(msg)) {
    if (lang === "arabic") {
      return "خدمة الذكاء الاصطناعي على الويب تحتاج إلى مفتاح GEMINI_API_KEY في إعدادات GitHub Secrets.";
    }
    if (lang === "sorani") {
      return "ژیریی دەستکرد لەسەر وێب پێویستی بە زیادکردنی GEMINI_API_KEY هەیە لە GitHub Secrets.";
    }
    return "ژیریا دەستکرد ل سەر وێبی پێدڤی ب زێدەکرنا GEMINI_API_KEY هەیە د GitHub Secrets دا.";
  }
  return msg || "Gemini AI unavailable.";
}

async function callGeminiContent(parts, { jsonMode = true, lang = "badini", fast = false, temperature = 0.3 } = {}) {
  const cfg = state.firebaseConfig || {};
  if (cfg.geminiApiKey) {
    try {
      return await callGeminiRest(cfg.geminiApiKey, parts, jsonMode, { fast, temperature });
    } catch (err) {
      throw new Error(localizedAiConfigError(lang, err));
    }
  }
  if (cfg.recaptchaSiteKey && fbAppCheck) {
    try {
      return await callGeminiFirebaseAi(parts, { fast, temperature });
    } catch (err) {
      if (cfg.apiKey) {
        try {
          return await callGeminiRest(cfg.apiKey, parts, jsonMode, { fast, temperature });
        } catch (err2) {
          throw new Error(localizedAiConfigError(lang, err2));
        }
      }
      throw new Error(localizedAiConfigError(lang, err));
    }
  }
  // No dedicated GEMINI_API_KEY or Web reCAPTCHA key injected yet:
  // Try Gemini Developer API with the project's Web API key first, then Firebase AI SDK.
  if (cfg.apiKey) {
    try {
      return await callGeminiRest(cfg.apiKey, parts, jsonMode, { fast, temperature });
    } catch {
      // fall through to Firebase AI Logic attempt
    }
  }
  try {
    return await callGeminiFirebaseAi(parts, { fast, temperature });
  } catch (err) {
    throw new Error(localizedAiConfigError(lang, err));
  }
}

function parseJsonSafe(raw) {
  const cleaned = String(raw || "").trim().replace(/^```json\s*/i, "").replace(/```$/i, "").trim();
  const start = cleaned.indexOf("{");
  const end = cleaned.lastIndexOf("}");
  if (start >= 0 && end > start) {
    return JSON.parse(cleaned.slice(start, end + 1));
  }
  return JSON.parse(cleaned);
}

async function analyzeSpeechWithAi(targetPhrase, audioData, lang) {
  const langName = lang === "badini"
    ? "Kurdish Badini (Behdini dialect, Arabic script ONLY — never Sorani, never Latin)"
    : lang === "sorani"
      ? "Kurdish Sorani (Arabic script ONLY — never Badini, never Latin)"
      : "Modern Standard Arabic";
  const prompt = `Evaluate the recorded English pronunciation of: "${targetPhrase}".
Judge directly from the audio. Be encouraging and calibrate scores accurately:
- 96 to 100 (award 100 when every word is clearly pronounced and understandable; a mild learner accent still gets 96-100 with mispronouncedSounds: []).
- 80 to 94 only if 1-2 specific sounds are off.
- 50 to 79 if words are missing or hard to understand.
- 0 to 25 if silent or wrong phrase.
Return ONLY compact JSON:
{"score":<0-100>,"mispronouncedSounds":[<max 5 short items>],"phoneticTip":"<short IPA>","advice":"<short helpful tip in ${langName}>"}`;
  const raw = await callGeminiContent(
    [
      { text: prompt },
      { inlineData: { data: audioData.base64, mimeType: audioData.mimeType } }
    ],
    { jsonMode: true, lang, fast: true, temperature: 0.2 }
  );
  const parsed = parseJsonSafe(raw);
  return {
    score: Math.round(Math.max(0, Math.min(100, Number(parsed.score || 0)))),
    mispronouncedSounds: Array.isArray(parsed.mispronouncedSounds)
      ? parsed.mispronouncedSounds.slice(0, 12).map((s) => String(s))
      : [],
    phoneticTip: String(parsed.phoneticTip || ""),
    advice: String(parsed.advice || "").trim() || uiText("no_mispronounced", lang)
  };
}

async function interactWithAriaAi(audioData, userText, lang) {
  const langName = lang === "badini"
    ? "Kurdish Badini (Behdini dialect, Arabic script ONLY — never Sorani, never Latin)"
    : lang === "sorani"
      ? "Kurdish Sorani (Arabic script ONLY — never Badini, never Latin)"
      : "Modern Standard Arabic";
  const parts = [
    {
      text: `You are Aria, a warm female English teacher. Reply fast, concisely, and naturally.
Understand any language (Kurdish Badini, Kurdish Sorani, Arabic, Turkish, or English).
If the learner makes English grammar/pronunciation/word mistakes, set hasMistake=true, explain mistakeReason in ${langName}, and give correctedEnglish.
Keep teacherReplyEnglish crisp (1-2 friendly sentences + 1 short question) and translate/explain warmly in teacherReplyNative (${langName}).
Return compact JSON ONLY:
{"heardTranscript":"...","detectedLanguage":"...","hasMistake":true,"mistakeReason":"...","correctedEnglish":"...","teacherReplyEnglish":"...","teacherReplyNative":"..."}${userText ? `\nLearner message: "${userText}"` : ""}`
    }
  ];
  if (audioData) {
    parts.push({ inlineData: { data: audioData.base64, mimeType: audioData.mimeType } });
  }
  const raw = await callGeminiContent(parts, { jsonMode: true, lang, fast: true, temperature: 0.25 });
  return parseJsonSafe(raw);
}

async function translateMessageWithAi(text, targetLang, uiLang) {
  let prompt = "";
  if (targetLang === "kurdish") {
    if (uiLang === "sorani") {
      prompt = `Translate this chat message 100% accurately into natural Kurdish Sorani (Central Kurdish) written STRICTLY in Kurdish-Arabic script (ئەلفابێی عەرەبی: ئ ب پ ت ج چ ح خ د ر ڕ ز ژ س ش ع غ ف ڤ ق ک گ ل ڵ م ن هـ ە و ۆ ی ێ).
CRITICAL RULES:
- Use ONLY Kurdish-Arabic letters. NEVER write any Latin letters (a-z / Hawar script).
- Use authentic Sorani vocabulary ONLY (do NOT use Badini words).
- Example: "Hello my friend" -> "سڵاو هاوڕێکەم"
- Return ONLY the final Kurdish Sorani sentence, with no quotes or explanation.

Message: ${text}`;
    } else {
      prompt = `Translate this chat message 100% accurately into natural Kurdish Badini (Behdini dialect) written STRICTLY in Kurdish-Arabic script (ئەلفابێتا عەرەبی: ئ ب پ ت ج چ ح خ د ر ڕ ز ژ س ش ع غ ف ڤ ق ک گ ل ڵ م ن هـ ە و ۆ ی ێ).
CRITICAL RULES:
- Use ONLY Kurdish-Arabic letters. NEVER write any Latin letters (a-z / Hawar script like 'Slav', 'hevalê', 'Ez', 'duhokê').
- Use authentic Badini (Duhok/Zakho Behdini) vocabulary ONLY (use دڤێم، گەلەک، هەڤالێ من، پێکڤە، باژێڕێ؛ do NOT use Sorani like دەمەوێت، زۆر، هاوڕێ).
- Example: "Hello my friend" -> "سڵاڤ هەڤالێ من"
- Example: "I want tomorrow together go to cafe in Duhok city" -> "ئەز دڤێم سوباهی پێکڤە بچینە کافێیەکێ ل باژێڕێ دهۆکێ"
- Return ONLY the final Kurdish Badini sentence in Arabic script, with no quotes or explanation.

Message: ${text}`;
    }
  } else {
    const targetDesc = targetLang === "arabic"
      ? "natural Modern Standard Arabic"
      : targetLang === "turkish"
        ? "natural everyday Turkish"
        : "natural everyday English";
    prompt = `Translate the following chat message 100% accurately into ${targetDesc}. Fix minor spelling mistakes in the source when understanding its meaning. Return ONLY the translated sentence:\n\n${text}`;
  }

  let out = String(
    await callGeminiContent([{ text: prompt }], { jsonMode: false, lang: uiLang, fast: true, temperature: 0.1 })
  ).trim().replace(/^["«]|["»]$/g, "");

  if (targetLang === "kurdish" && /[A-Za-z]/.test(out)) {
    const dialectLabel = uiLang === "sorani" ? "Kurdish Sorani" : "Kurdish Badini (Behdini)";
    const rewritePrompt = `Your previous output still contained Latin letters: "${out}".
Translate the original message "${text}" strictly into ${dialectLabel} using PURE Kurdish-Arabic script (ئەلفابێتا عەرەبی) with ZERO English/Latin letters (a-z). Return ONLY the Kurdish-Arabic text.`;
    const retried = String(
      await callGeminiContent([{ text: rewritePrompt }], { jsonMode: false, lang: uiLang, fast: true, temperature: 0.1 })
    ).trim().replace(/^["«]|["»]$/g, "");
    if (retried) out = retried;
  }
  return out;
}

// --- Application State ---
const state = {
  screen: "splash", // "splash" | "onboarding" | "auth" | "banned" | "app"
  onboardingStep: 0,
  language: localStorage.getItem("fp_lang") || "badini",
  theme: localStorage.getItem("fp_theme") || "dark",
  hapticsEnabled: localStorage.getItem("fp_haptics") !== "false",
  soundFxEnabled: localStorage.getItem("fp_sound") !== "false",
  firebaseConfig: loadFirebaseWebConfig(),
  showFirebaseModal: false,
  firebaseStatusMsg: "",
  authBusy: false,
  authUser: null,
  profile: null,
  progressMap: {},
  speakingHistory: [],
  leaderboard: [],
  friendships: [],
  chatRooms: [],
  supportRequests: [],
  adminUsers: [],

  // Navigation & overlays
  tab: "path", // "path" | "sounds" | "speaking" | "vip" | "leaderboard" | "profile" | "admin"
  selectedLevel: "A1",
  socialSubTab: "leaderboard",
  adminSubTab: "users",
  adminFilter: "all",
  adminSearch: "",
  guidebookOpen: false,
  chestOpen: false,
  selectedPeerUid: null,
  socialError: "",
  socialNotice: "",
  activeChatPeerUid: null,
  chatMessages: [],
  chatDraft: "",
  msgTranslations: {},

  // Placement / Lesson Player
  overlay: null, // null | "placement" | "lesson" | "streak" | "chat"
  placementIdx: 0,
  placementSelected: null,
  placementCorrectCount: 0,
  placementDoneLevel: null,

  activeLessonId: null,
  lessonIdx: 0,
  lessonCorrect: 0,
  lessonChecked: false,
  lessonIsCorrect: false,
  lessonChoice: null,
  lessonTiles: [],
  lessonCompletedStats: null,

  // Speaking / Aria
  speakingIdx: 0,
  customPhrase: "",
  isRecording: false,
  speakingBusy: false,
  speakingResult: null,
  speakingError: "",

  vipMessages: [],
  vipDraft: "",
  vipLatestReply: null,
  vipBusy: false,
  vipError: "",
  vipUsedToday: Number(localStorage.getItem(`fp_vip_${todayKey()}`) || 0),
  upgradeNotice: "",

  practicedPhonics: new Set(JSON.parse(localStorage.getItem("fp_phonics") || "[]"))
};

let unsubs = [];
let chatMsgUnsub = null;
let vipTimerInterval = null;

function clearSubs() {
  unsubs.forEach((u) => { try { u(); } catch {} });
  unsubs = [];
  if (chatMsgUnsub) {
    try { chatMsgUnsub(); } catch {}
    chatMsgUnsub = null;
  }
}

function applyTheme() {
  const mode = state.profile?.themeMode || state.theme || "dark";
  const resolved = mode === "system"
    ? (window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light")
    : mode;
  document.documentElement.setAttribute("data-theme", resolved);
}

// --- Firebase Boot & Subscriptions ---
let fbConfigSig = "";

async function initFirebaseIfConfigured() {
  const cfg = state.firebaseConfig;
  if (!isFirebaseWebConfigured(cfg)) {
    return false;
  }
  const sig = `${cfg.apiKey}|${cfg.appId}|${cfg.projectId}`;
  if (fbApp && fbConfigSig === sig) {
    return true;
  }
  try {
    clearSubs();
    const existingApps = getApps();
    if (existingApps.length) {
      await Promise.all(existingApps.map((a) => deleteApp(a).catch(() => {})));
    }
    fbApp = initializeApp(cfg);
    fbConfigSig = sig;
    fbAppCheck = null;
    if (cfg.recaptchaSiteKey) {
      import(`https://www.gstatic.com/firebasejs/${FB_VER}/firebase-app-check.js`)
        .then(({ initializeAppCheck, ReCaptchaV3Provider }) => {
          fbAppCheck = initializeAppCheck(fbApp, {
            provider: new ReCaptchaV3Provider(cfg.recaptchaSiteKey),
            isTokenAutoRefreshEnabled: true
          });
        })
        .catch(() => {});
    }
    try {
      fbAuth = initializeAuth(fbApp, {
        persistence: [indexedDBLocalPersistence, browserLocalPersistence],
        popupRedirectResolver: browserPopupRedirectResolver
      });
    } catch {
      fbAuth = getAuth(fbApp);
    }
    fbDb = getFirestore(fbApp, FIRESTORE_DATABASE_ID);

    getRedirectResult(fbAuth)
      .then(async (res) => {
        if (res?.user) {
          state.authUser = res.user;
          await bootstrapSignedInUser(res.user);
        }
      })
      .catch((e) => {
        state.authBusy = false;
        if (e?.message) state.firebaseStatusMsg = e.message;
        render();
      });

    onAuthStateChanged(fbAuth, async (user) => {
      clearSubs();
      state.authUser = user;
      if (!user) {
        state.profile = null;
        state.authBusy = false;
        if (state.screen === "app" || state.screen === "banned") {
          state.screen = "auth";
        }
        render();
        return;
      }
      try {
        await bootstrapSignedInUser(user);
      } catch (e) {
        state.authBusy = false;
        state.firebaseStatusMsg = e?.message || "Failed to load user profile.";
        render();
      }
    });
    return true;
  } catch (e) {
    state.authBusy = false;
    state.firebaseStatusMsg = e?.message || "Failed to initialize Firebase Web.";
    return false;
  }
}

async function bootstrapSignedInUser(user) {
  const uid = user.uid;
  const userRef = doc(fbDb, "users", uid);
  const lbRef = doc(fbDb, "leaderboard", uid);
  const safeName = String(user.displayName || (user.email ? user.email.split("@")[0] : "Learner")).trim().slice(0, 60) || "Learner";
  const initialPlan = isAdminEmail(user.email) ? "pro" : "basic";

  const snap = await getDoc(userRef);
  if (!snap.exists()) {
    const initial = {
      userId: uid,
      email: String(user.email || "").slice(0, 160),
      displayName: safeName,
      nativeLanguage: state.language,
      currentLevel: "A1",
      placementCompleted: false,
      xp: 0,
      streakDays: 0,
      weeklyDaysMask: 0,
      themeMode: state.theme,
      plan: initialPlan,
      banned: false,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    };
    await setDoc(userRef, initial);
    await setDoc(lbRef, {
      userId: uid,
      displayName: safeName,
      nativeLanguage: initial.nativeLanguage,
      currentLevel: initial.currentLevel,
      xp: 0,
      streakDays: 0,
      online: true,
      plan: initialPlan,
      banned: false,
      lastSeenAt: serverTimestamp(),
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
  } else {
    const existingData = snap.data() || {};
    state.profile = { id: snap.id, ...existingData };
    if (existingData.nativeLanguage) state.language = existingData.nativeLanguage;
    if (existingData.currentLevel) state.selectedLevel = existingData.currentLevel;

    if (user.email && !existingData.email) {
      await updateDoc(userRef, { email: String(user.email).slice(0, 160), updatedAt: serverTimestamp() }).catch(() => {});
    }
    const lbSnap = await getDoc(lbRef).catch(() => null);
    if (lbSnap && !lbSnap.exists()) {
      await setDoc(lbRef, {
        userId: uid,
        displayName: String(existingData.displayName || safeName).slice(0, 60),
        nativeLanguage: existingData.nativeLanguage || state.language,
        currentLevel: existingData.currentLevel || "A1",
        xp: Number(existingData.xp || 0),
        streakDays: Number(existingData.streakDays || 0),
        online: true,
        plan: existingData.plan || initialPlan,
        banned: Boolean(existingData.banned),
        lastSeenAt: serverTimestamp(),
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      }).catch(() => {});
    } else {
      updateDoc(lbRef, {
        online: true,
        lastSeenAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      }).catch(() => {});
    }
  }

  unsubs.push(onSnapshot(userRef, (d) => {
    if (d.exists()) {
      const p = { id: d.id, ...d.data() };
      const prevLevel = state.profile?.currentLevel;
      state.profile = p;
      state.language = p.nativeLanguage || state.language;
      if (!prevLevel && p.currentLevel) state.selectedLevel = p.currentLevel;
      applyTheme();
      state.authBusy = false;
      state.firebaseStatusMsg = "";
      if (p.banned && !isAdminEmail(user.email)) {
        state.screen = "banned";
      } else {
        state.screen = "app";
      }
      render();
    }
  }, (err) => {
    state.authBusy = false;
    state.firebaseStatusMsg = err?.message || "Profile sync failed.";
    render();
  }));

  unsubs.push(onSnapshot(collection(fbDb, "users", uid, "lessonProgress"), (snap2) => {
    const map = {};
    snap2.forEach((docSnap) => { map[docSnap.id] = docSnap.data(); });
    state.progressMap = map;
    render();
  }, () => {}));

  unsubs.push(onSnapshot(
    query(collection(fbDb, "users", uid, "speakingAttempts"), orderBy("createdAt", "desc"), limit(10)),
    (snap2) => {
      state.speakingHistory = snap2.docs.map((d) => ({ id: d.id, ...d.data() }));
      render();
    },
    () => {}
  ));

  unsubs.push(onSnapshot(
    query(collection(fbDb, "leaderboard"), orderBy("xp", "desc"), limit(50)),
    (snap2) => {
      state.leaderboard = snap2.docs
        .map((d) => ({ id: d.id, ...d.data() }))
        .filter((e) => !e.banned);
      render();
    },
    () => {}
  ));

  unsubs.push(onSnapshot(
    query(collection(fbDb, "friendships"), where("memberUids", "array-contains", uid)),
    (snap2) => {
      state.friendships = snap2.docs.map((d) => ({ id: d.id, ...d.data() }));
      render();
    },
    () => {}
  ));

  unsubs.push(onSnapshot(
    query(collection(fbDb, "chats"), where("memberUids", "array-contains", uid)),
    (snap2) => {
      state.chatRooms = snap2.docs
        .map((d) => ({ id: d.id, ...d.data() }))
        .sort((a, b) => (b.lastMessageAt?.seconds || 0) - (a.lastMessageAt?.seconds || 0));
      render();
    },
    () => {}
  ));

  if (isAdminEmail(user.email)) {
    unsubs.push(onSnapshot(collection(fbDb, "users"), (snap2) => {
      state.adminUsers = snap2.docs
        .map((d) => ({ id: d.id, ...d.data() }))
        .sort((a, b) => Number(b.xp || 0) - Number(a.xp || 0));
      render();
    }, () => {}));
    unsubs.push(onSnapshot(collection(fbDb, "supportRequests"), (snap2) => {
      state.supportRequests = snap2.docs
        .map((d) => ({ id: d.id, ...d.data() }))
        .sort((a, b) => (a.status === "pending" ? -1 : 1) - (b.status === "pending" ? -1 : 1));
      render();
    }, () => {}));
  } else {
    unsubs.push(onSnapshot(
      query(collection(fbDb, "supportRequests"), where("userId", "==", uid)),
      (snap2) => {
        state.supportRequests = snap2.docs.map((d) => ({ id: d.id, ...d.data() }));
        render();
      },
      () => {}
    ));
  }

  state.authBusy = false;
  state.firebaseStatusMsg = "";
  if (state.profile?.banned && !isAdminEmail(user.email)) {
    state.screen = "banned";
  } else {
    state.screen = "app";
  }
  render();
}

async function handleGoogleSignIn(triggerEl) {
  if (!fbAuth) {
    state.firebaseStatusMsg = state.language === "arabic"
      ? "تسجيل الدخول غير مفعّل حالياً على هذا الرابط."
      : state.language === "sorani"
        ? "چوونەژوورەوە هێشتا لەسەر ئەم لینکە چالاک نەکراوە."
        : "چوونەژوور هێشتا ل سەر ڤێ لینکێ نەهاتیە چالاککرن.";
    render();
    return;
  }
  if (state.authBusy) return;
  state.authBusy = true;
  state.firebaseStatusMsg = "";
  if (triggerEl) {
    triggerEl.disabled = true;
    triggerEl.textContent = "⏳ ...";
  }

  if (fbAuth.currentUser) {
    try {
      await bootstrapSignedInUser(fbAuth.currentUser);
      return;
    } catch (err) {
      state.authBusy = false;
      state.firebaseStatusMsg = err?.message || "Failed to load account.";
      render();
      return;
    }
  }

  const provider = new GoogleAuthProvider();
  provider.setCustomParameters({ prompt: "select_account" });
  const isIos = /iP(hone|ad|od)/i.test(navigator.userAgent) ||
    (navigator.platform === "MacIntel" && navigator.maxTouchPoints > 1);

  try {
    const cred = await signInWithPopup(fbAuth, provider);
    if (cred?.user && state.screen === "auth") {
      await bootstrapSignedInUser(cred.user);
    }
  } catch (e) {
    const code = e?.code || "";
    if (!isIos && (code === "auth/popup-blocked" || code === "auth/operation-not-supported-in-this-environment")) {
      await signInWithRedirect(fbAuth, provider).catch((err2) => {
        state.authBusy = false;
        state.firebaseStatusMsg = err2?.message || "Redirect sign-in failed.";
        render();
      });
    } else if (code === "auth/popup-blocked") {
      state.authBusy = false;
      state.firebaseStatusMsg = state.language === "arabic"
        ? "تم حظر النافذة المنبثقة في سفاري. اضغط مرة أخرى واختر «السماح»."
        : state.language === "sorani"
          ? "سەفاری پەنجەرەی چوونەژوورەوەی ڕاگرت. دووبارە دابگرە و «Allow» هەڵبژێرە."
          : "سافاری پەنجەرەیا گووگڵی ڕاگرت. جارەکا دی لێ بدە و «Allow / پەسەند بکە» هەلبژێرە.";
      render();
    } else if (code === "auth/api-key-not-valid" || /api-key-not-valid/i.test(e?.message || "")) {
      if (!isFirebaseWebConfigured(DEFAULT_FIREBASE_CONFIG)) {
        state.firebaseConfig = clearSavedFirebaseWebConfig();
        fbApp = null;
        fbAuth = null;
        fbDb = null;
        fbConfigSig = "";
      }
      state.authBusy = false;
      state.firebaseStatusMsg = e?.message || "Invalid Firebase Web API key.";
      render();
    } else {
      state.authBusy = false;
      state.firebaseStatusMsg = e?.message || "Sign-in failed.";
      render();
    }
  }
}

// --- Firestore Write Actions ---
async function savePlacementResult(level, bonusXp) {
  const uid = state.authUser?.uid;
  if (!uid || !fbDb) return;
  const userRef = doc(fbDb, "users", uid);
  const lbRef = doc(fbDb, "leaderboard", uid);
  await runTransaction(fbDb, async (tx) => {
    const snap = await tx.get(userRef);
    const curXp = Number(snap.data()?.xp || 0);
    const nextXp = curXp + bonusXp;
    tx.update(userRef, {
      currentLevel: level,
      placementCompleted: true,
      xp: nextXp,
      updatedAt: serverTimestamp()
    });
    tx.update(lbRef, {
      currentLevel: level,
      xp: nextXp,
      updatedAt: serverTimestamp()
    });
  });
  state.selectedLevel = level;
}

async function completeLessonInFirestore(lesson, scorePercent) {
  const uid = state.authUser?.uid;
  if (!uid || !fbDb) return 1;
  const stars = scorePercent >= 90 ? 3 : scorePercent >= 60 ? 2 : 1;
  const userRef = doc(fbDb, "users", uid);
  const progRef = doc(fbDb, "users", uid, "lessonProgress", lesson.id);
  const lbRef = doc(fbDb, "leaderboard", uid);
  const today = todayKey();
  const yesterday = yesterdayKey();

  const newStreak = await runTransaction(fbDb, async (tx) => {
    const uSnap = await tx.get(userRef);
    const pSnap = await tx.get(progRef);
    const u = uSnap.data() || {};
    const curXp = Number(u.xp || 0);
    const curStreak = Number(u.streakDays || 0);
    const lastDay = u.lastPracticeDay || null;
    const nextStreak = lastDay === today
      ? Math.max(1, curStreak)
      : lastDay === yesterday
        ? curStreak + 1
        : 1;
    const nextXp = curXp + lesson.xpReward;

    tx.update(userRef, {
      xp: nextXp,
      streakDays: nextStreak,
      lastPracticeDay: today,
      updatedAt: serverTimestamp()
    });
    tx.update(lbRef, {
      xp: nextXp,
      streakDays: nextStreak,
      updatedAt: serverTimestamp()
    });
    const prev = pSnap.data() || {};
    tx.set(progRef, {
      lessonId: lesson.id,
      unitId: lesson.unitId,
      level: lesson.level,
      stars: Math.max(Number(prev.stars || 0), stars),
      bestScore: Math.max(Number(prev.bestScore || 0), scorePercent),
      xpEarned: Number(prev.xpEarned || 0) + lesson.xpReward,
      completedCount: Number(prev.completedCount || 0) + 1,
      createdAt: prev.createdAt || serverTimestamp(),
      updatedAt: serverTimestamp()
    });
    return nextStreak;
  });
  return newStreak;
}

async function savePreferences(lang, theme) {
  state.language = lang;
  state.theme = theme;
  localStorage.setItem("fp_lang", lang);
  localStorage.setItem("fp_theme", theme);
  applyTheme();
  const uid = state.authUser?.uid;
  if (uid && fbDb) {
    await updateDoc(doc(fbDb, "users", uid), {
      nativeLanguage: lang,
      themeMode: theme,
      updatedAt: serverTimestamp()
    }).catch(() => {});
    await updateDoc(doc(fbDb, "leaderboard", uid), {
      nativeLanguage: lang,
      updatedAt: serverTimestamp()
    }).catch(() => {});
  }
  render();
}

async function handlePhotoUpload(file) {
  if (!file || !state.authUser?.uid || !fbDb) return;
  const img = new Image();
  const url = URL.createObjectURL(file);
  img.onload = async () => {
    URL.revokeObjectURL(url);
    const canvas = document.createElement("canvas");
    canvas.width = 192;
    canvas.height = 192;
    const ctx = canvas.getContext("2d");
    const side = Math.min(img.width, img.height);
    const sx = (img.width - side) / 2;
    const sy = (img.height - side) / 2;
    ctx.drawImage(img, sx, sy, side, side, 0, 0, 192, 192);
    const dataUrl = canvas.toDataURL("image/jpeg", 0.78);
    const b64 = dataUrl.split(",")[1] || "";
    if (b64.length > 92000) return;
    const uid = state.authUser.uid;
    await updateDoc(doc(fbDb, "users", uid), { photoBase64: b64, updatedAt: serverTimestamp() });
    await updateDoc(doc(fbDb, "leaderboard", uid), { photoBase64: b64, updatedAt: serverTimestamp() });
    alert(uiText("photo_updated_success", state.language));
  };
  img.src = url;
}

async function submitProUpgradeRequest(note) {
  const uid = state.authUser?.uid;
  if (!uid || !fbDb) return;
  const reqId = `${uid}_${Date.now()}`;
  await setDoc(doc(fbDb, "supportRequests", reqId), {
    userId: uid,
    userEmail: String(state.authUser.email || "").slice(0, 160),
    displayName: String(state.profile?.displayName || "Learner").slice(0, 60),
    requestedPlan: "pro",
    note: String(note || "").trim().slice(0, 300),
    status: "pending",
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  });
  state.upgradeNotice = uiText("upgrade_request_sent", state.language);
  render();
}

async function adminSetPlan(targetUid, plan) {
  if (!isAdminEmail(state.authUser?.email) || !fbDb) return;
  const batch = writeBatch(fbDb);
  batch.update(doc(fbDb, "users", targetUid), { plan, updatedAt: serverTimestamp() });
  batch.update(doc(fbDb, "leaderboard", targetUid), { plan, updatedAt: serverTimestamp() });
  await batch.commit();
}

async function adminSetBan(targetUid, banned) {
  if (!isAdminEmail(state.authUser?.email) || !fbDb) return;
  const batch = writeBatch(fbDb);
  batch.update(doc(fbDb, "users", targetUid), { banned, updatedAt: serverTimestamp() });
  batch.update(doc(fbDb, "leaderboard", targetUid), { banned, updatedAt: serverTimestamp() });
  await batch.commit();
}

async function adminResolveRequest(reqId, targetUid, approve) {
  if (!isAdminEmail(state.authUser?.email) || !fbDb) return;
  const batch = writeBatch(fbDb);
  batch.update(doc(fbDb, "supportRequests", reqId), {
    status: approve ? "approved" : "rejected",
    updatedAt: serverTimestamp()
  });
  if (approve) {
    batch.update(doc(fbDb, "users", targetUid), { plan: "pro", updatedAt: serverTimestamp() });
    batch.update(doc(fbDb, "leaderboard", targetUid), { plan: "pro", updatedAt: serverTimestamp() });
  }
  await batch.commit();
}

// --- Friends & Chat Actions ---
async function sendFriendRequest(targetUid) {
  const uid = state.authUser?.uid;
  if (!uid || !fbDb || !targetUid || uid === targetUid) return;
  const pid = pairId(uid, targetUid);
  const existing = state.friendships.find((x) => x.pairId === pid);
  if (existing) {
    if (existing.status === "pending" && existing.recipientId === uid) {
      await acceptFriendRequest(pid);
    }
    return;
  }
  await setDoc(doc(fbDb, "friendships", pid), {
    pairId: pid,
    memberUids: [uid, targetUid].sort(),
    requesterId: uid,
    recipientId: targetUid,
    status: "pending",
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  });
}

async function acceptFriendRequest(pid) {
  if (!fbDb) return;
  await updateDoc(doc(fbDb, "friendships", pid), { status: "accepted", updatedAt: serverTimestamp() });
}

async function removeFriendOrRequest(pid) {
  if (!fbDb) return;
  await deleteDoc(doc(fbDb, "friendships", pid));
}

function openChatRoom(peerUid) {
  state.activeChatPeerUid = peerUid;
  state.overlay = "chat";
  if (chatMsgUnsub) chatMsgUnsub();
  const uid = state.authUser?.uid;
  const pid = pairId(uid, peerUid);
  chatMsgUnsub = onSnapshot(
    query(collection(fbDb, "chats", pid, "messages"), where("memberUids", "array-contains", uid)),
    (snap2) => {
      state.chatMessages = snap2.docs
        .map((d) => ({ id: d.id, ...d.data() }))
        .sort((a, b) => (a.createdAt?.seconds || 0) - (b.createdAt?.seconds || 0))
        .slice(-80);
      markChatSeen(pid, uid);
      render();
      const box = document.getElementById("chat-scroll-box");
      if (box) box.scrollTop = box.scrollHeight;
    },
    () => {}
  );
  render();
}

async function markChatSeen(pid, uid) {
  if (!fbDb) return;
  const room = state.chatRooms.find((r) => r.pairId === pid);
  if (room && room.unreadForUid === uid && room.unreadCount > 0) {
    updateDoc(doc(fbDb, "chats", pid), {
      unreadCount: 0,
      unreadForUid: "",
      lastMessageStatus: "SEEN",
      updatedAt: serverTimestamp()
    }).catch(() => {});
  }
  state.chatMessages.forEach((m) => {
    if (m.recipientId === uid && m.status !== "SEEN") {
      updateDoc(doc(fbDb, "chats", pid, "messages", m.id), {
        status: "SEEN",
        seenAt: serverTimestamp()
      }).catch(() => {});
    }
  });
}

async function sendChatMessage(peerUid, text) {
  const uid = state.authUser?.uid;
  const clean = String(text || "").trim();
  if (!uid || !clean || !fbDb) return;
  const pid = pairId(uid, peerUid);
  const peer = state.leaderboard.find((e) => e.userId === peerUid);
  const status = peer?.online ? "DELIVERED" : "SENT";

  const msgPayload = {
    pairId: pid,
    memberUids: [uid, peerUid].sort(),
    senderId: uid,
    recipientId: peerUid,
    text: clean.slice(0, 1000),
    status,
    createdAt: serverTimestamp()
  };
  if (peer?.online) {
    msgPayload.deliveredAt = serverTimestamp();
  }
  await addDoc(collection(fbDb, "chats", pid, "messages"), msgPayload);

  const roomRef = doc(fbDb, "chats", pid);
  const existingRoom = state.chatRooms.find((r) => r.pairId === pid);
  if (existingRoom) {
    await updateDoc(roomRef, {
      lastMessageText: clean.slice(0, 120),
      lastSenderId: uid,
      lastMessageStatus: status,
      unreadForUid: peerUid,
      unreadCount: Number(existingRoom.unreadForUid === peerUid ? (existingRoom.unreadCount || 0) : 0) + 1,
      lastMessageAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
  } else {
    await setDoc(roomRef, {
      pairId: pid,
      memberUids: [uid, peerUid].sort(),
      lastMessageText: clean.slice(0, 120),
      lastSenderId: uid,
      lastMessageStatus: status,
      unreadForUid: peerUid,
      unreadCount: 1,
      lastMessageAt: serverTimestamp(),
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
  }
}

// --- VIP 10-Minute Timer ---
const VIP_DAILY_LIMIT_SEC = 600;

function syncVipTimer() {
  const shouldRun = state.screen === "app" && state.tab === "vip" && isVipUnlocked(state.profile, state.authUser?.email) && state.vipUsedToday < VIP_DAILY_LIMIT_SEC;
  if (shouldRun && !vipTimerInterval) {
    vipTimerInterval = setInterval(() => {
      if (state.tab === "vip" && state.vipUsedToday < VIP_DAILY_LIMIT_SEC) {
        state.vipUsedToday += 1;
        localStorage.setItem(`fp_vip_${todayKey()}`, String(state.vipUsedToday));
        const el = document.getElementById("vip-timer-text");
        if (el) {
          const rem = Math.max(0, VIP_DAILY_LIMIT_SEC - state.vipUsedToday);
          el.textContent = `${String(Math.floor(rem / 60)).padStart(2, "0")}:${String(rem % 60).padStart(2, "0")}`;
        }
        if (state.vipUsedToday >= VIP_DAILY_LIMIT_SEC) render();
      }
    }, 1000);
  } else if (!shouldRun && vipTimerInterval) {
    clearInterval(vipTimerInterval);
    vipTimerInterval = null;
  }
}

function autoResizeChatInput(el) {
  if (!el) return;
  el.style.height = "auto";
  el.style.height = `${Math.min(el.scrollHeight, 150)}px`;
}

// --- Renderers ---
function render() {
  applyTheme();
  syncVipTimer();
  const root = document.getElementById("app");
  if (!root) return;

  const activeEl = document.activeElement;
  const preserveId = activeEl?.id === "chat-msg-input" || activeEl?.id === "vip-text-input" || activeEl?.id === "custom-speaking-input"
    ? activeEl.id
    : null;
  const selStart = preserveId ? activeEl.selectionStart : null;
  const selEnd = preserveId ? activeEl.selectionEnd : null;

  if (state.screen === "splash") {
    root.innerHTML = renderSplash();
  } else if (state.screen === "onboarding") {
    root.innerHTML = renderOnboarding();
  } else if (state.screen === "auth") {
    root.innerHTML = renderAuth();
  } else if (state.screen === "banned") {
    root.innerHTML = renderBanned();
  } else {
    root.innerHTML = renderMainApp();
  }

  if (state.showFirebaseModal) {
    root.insertAdjacentHTML("beforeend", renderFirebaseConfigModal());
  }
  if (state.guidebookOpen) {
    root.insertAdjacentHTML("beforeend", renderGuidebookModal());
  }
  if (state.chestOpen) {
    root.insertAdjacentHTML("beforeend", renderChestModal());
  }
  if (state.selectedPeerUid) {
    root.insertAdjacentHTML("beforeend", renderPeerProfileModal());
  }

  const chatInput = document.getElementById("chat-msg-input");
  if (chatInput) autoResizeChatInput(chatInput);
  const vipInput = document.getElementById("vip-text-input");
  if (vipInput) autoResizeChatInput(vipInput);
  if (preserveId) {
    const restored = document.getElementById(preserveId);
    if (restored) {
      restored.focus({ preventScroll: true });
      if (selStart !== null && selEnd !== null && typeof restored.setSelectionRange === "function") {
        try { restored.setSelectionRange(selStart, selEnd); } catch {}
      }
    }
  }
}

function renderSplash() {
  const L = state.language;
  return `
    <div class="splash-screen">
      <div style="display:flex;gap:8px;margin-bottom:8px;">
        ${["badini", "sorani", "arabic"].map((code) => `
          <button class="pill" data-action="set-lang" data-lang="${code}" style="${L === code ? "background:#1A73F7;color:#fff;border-color:#1A73F7;" : ""}">
            ${code === "badini" ? "بادینی" : code === "sorani" ? "سۆرانی" : "عربي"}
          </button>
        `).join("")}
      </div>
      <div class="splash-owl-wrap">${owlFaceSvg(96)}</div>
      <h1 class="splash-title ltr">Zimanek</h1>
      <p class="splash-sub">${esc(uiText("app_tagline", L))}</p>
      <p style="font-size:0.9rem;color:#94A3B8;margin:0;">${esc(uiText("splash_subtitle", L))}</p>
      <div style="width:100%;max-width:340px;display:flex;flex-direction:column;gap:12px;margin-top:16px;">
        <button class="tactile-btn" data-action="go-onboarding">${esc(uiText("get_started_btn", L))}</button>
        <button class="tactile-btn outline" data-action="go-auth">${esc(uiText("already_have_account_btn", L))}</button>
      </div>
    </div>
  `;
}

function renderOnboarding() {
  const L = state.language;
  const step = state.onboardingStep;
  return `
    <div style="min-height:100dvh;display:flex;flex-direction:column;max-width:560px;margin:0 auto;padding:20px 16px;">
      <div style="display:flex;align-items:center;gap:12px;margin-bottom:16px;">
        <button class="icon-btn" data-action="onb-back">←</button>
        <div class="progress-track"><div class="progress-fill" style="width:${((step + 1) / 4) * 100}%"></div></div>
      </div>
      <div style="display:flex;align-items:center;gap:12px;margin-bottom:18px;">
        ${owlFaceSvg(64)}
        <div class="card" style="flex:1;padding:12px 14px;font-weight:700;">
          ${esc(uiText(
            step === 0 ? "onboarding_lang_bubble" :
              step === 1 ? "onboarding_level_bubble" :
                step === 2 ? "onboarding_pace_bubble" : "onboarding_start_bubble",
            L
          ))}
        </div>
      </div>
      <div style="flex:1;display:flex;flex-direction:column;gap:10px;">
        ${step === 0 ? [
          ["badini", "کوردی (بادینی)"],
          ["sorani", "کوردی (سۆرانی)"],
          ["arabic", "العربية"]
        ].map(([c, label]) => `
          <button class="choice-card ${L === c ? "selected" : ""}" data-action="onb-lang" data-lang="${c}" style="flex-direction:row;justify-content:space-between;">
            <span>${esc(label)}</span><span>${L === c ? "✓" : ""}</span>
          </button>
        `).join("") : ""}

        ${step === 1 ? ["eng_lvl_1", "eng_lvl_2", "eng_lvl_3", "eng_lvl_4", "eng_lvl_5"].map((k, i) => `
          <button class="choice-card" data-action="onb-next" style="flex-direction:row;justify-content:space-between;">
            <span>${esc(uiText(k, L))}</span><span class="ltr" style="color:var(--blue-primary)">${"▮".repeat(i + 1)}</span>
          </button>
        `).join("") : ""}

        ${step === 2 ? DAILY_PACES.map((p) => `
          <button class="choice-card" data-action="onb-next" style="flex-direction:row;justify-content:space-between;">
            <span>${esc(uiText(p.key, L))}</span><span class="badge basic">${esc(uiText(p.tagKey, L))}</span>
          </button>
        `).join("") : ""}

        ${step === 3 ? `
          <button class="choice-card" data-action="go-auth" style="align-items:flex-start;text-align:start;">
            <strong>${esc(uiText("start_scratch_title", L))}</strong>
            <span style="font-size:0.9rem;color:var(--text-muted);">${esc(uiText("start_scratch_desc", L))}</span>
          </button>
          <button class="choice-card selected" data-action="go-auth" style="align-items:flex-start;text-align:start;">
            <span class="badge pro">${esc(uiText("recommended_badge", L))}</span>
            <strong>${esc(uiText("find_level_title", L))}</strong>
            <span style="font-size:0.9rem;color:var(--text-muted);">${esc(uiText("find_level_desc", L))}</span>
          </button>
        ` : ""}
      </div>
      ${step === 0 ? `<button class="tactile-btn" data-action="onb-next" style="margin-top:14px;">${esc(uiText("continue_btn", L))}</button>` : ""}
    </div>
  `;
}

function renderAuth() {
  const L = state.language;
  return `
    <div style="min-height:100dvh;display:flex;align-items:center;justify-content:center;padding:20px;">
      <div class="card" style="width:100%;max-width:460px;display:flex;flex-direction:column;gap:14px;text-align:center;">
        <div style="margin:0 auto;">${owlFaceSvg(84)}</div>
        <h2 style="margin:0;">${esc(uiText("sign_in_title", L))}</h2>
        <p style="margin:0;color:var(--text-muted);">${esc(uiText("sign_in_subtitle", L))}</p>

        ${state.firebaseStatusMsg ? `<div class="badge banned" style="padding:10px;border-radius:12px;">${esc(state.firebaseStatusMsg)}</div>` : ""}

        <button class="tactile-btn" data-action="google-signin" ${state.authBusy ? "disabled" : ""}>
          ${state.authBusy ? "⏳ ..." : esc(uiText("sign_in_google", L))}
        </button>
      </div>
    </div>
  `;
}

function renderFirebaseConfigModal() {
  return "";
}

function renderBanned() {
  const L = state.language;
  return `
    <div style="min-height:100dvh;display:flex;align-items:center;justify-content:center;padding:20px;">
      <div class="card" style="width:100%;max-width:440px;text-align:center;display:flex;flex-direction:column;gap:14px;">
        <div style="font-size:3rem;">🚫</div>
        <h2 style="margin:0;color:var(--red);">${esc(uiText("account_banned_title", L))}</h2>
        <p style="margin:0;color:var(--text-muted);">${esc(uiText("account_banned_desc", L))}</p>
        <div class="ltr" style="font-weight:700;">${esc(state.authUser?.email || "")}</div>
        <a class="tactile-btn outline" href="mailto:${ADMIN_EMAIL}?subject=Zimanek%20Support" style="text-decoration:none;">
          ✉ ${esc(uiText("email_support_btn", L))} (${ADMIN_EMAIL})
        </a>
        <button class="tactile-btn red" data-action="signout">${esc(uiText("sign_out", L))}</button>
      </div>
    </div>
  `;
}

function renderMainApp() {
  if (state.overlay === "placement") return renderPlacementOverlay();
  if (state.overlay === "lesson") return renderLessonOverlay();
  if (state.overlay === "streak") return renderStreakOverlay();
  if (state.overlay === "chat" && state.activeChatPeerUid) return renderChatOverlay();

  const L = state.language;
  const profile = state.profile || {};
  const email = state.authUser?.email || "";
  const admin = isAdminEmail(email);
  const unlocked = isVipUnlocked(profile, email);
  const darkNow = document.documentElement.getAttribute("data-theme") === "dark";

  const tabs = [
    { id: "path", icon: "🏠", key: "nav_path" },
    { id: "sounds", icon: "👄", key: "nav_sounds" },
    { id: "speaking", icon: "🎙️", key: "nav_speaking" },
    { id: "vip", icon: unlocked ? "👩‍🏫" : "🔒", key: "nav_vip_tutor" },
    { id: "leaderboard", icon: "🏆", key: "nav_leaderboard" },
    { id: "profile", icon: "👤", key: "nav_profile" }
  ];
  if (admin) tabs.push({ id: "admin", icon: "🛡️", key: "nav_admin" });

  let bodyHtml = "";
  if (state.tab === "path") bodyHtml = renderPathTab();
  else if (state.tab === "sounds") bodyHtml = renderSoundsTab();
  else if (state.tab === "speaking") bodyHtml = renderSpeakingTab();
  else if (state.tab === "vip") bodyHtml = renderVipTab();
  else if (state.tab === "leaderboard") bodyHtml = renderLeaderboardTab();
  else if (state.tab === "profile") bodyHtml = renderProfileTab();
  else if (state.tab === "admin" && admin) bodyHtml = renderAdminTab();

  return `
    <header class="top-header">
      <div class="stat-pills">
        <button class="pill ltr" data-action="switch-tab" data-tab="path">📘 ${esc(profile.currentLevel || "A1")}</button>
        <div class="pill xp ltr">⚡ ${Number(profile.xp || 0)}</div>
        <button class="pill streak ltr" data-action="open-streak">🔥 ${Number(profile.streakDays || 0)}</button>
        ${unlocked ? `<div class="pill pro ltr">★ PRO</div>` : ""}
      </div>
      <button class="icon-btn" data-action="toggle-theme" aria-label="Toggle Theme">${darkNow ? "☀️" : "🌙"}</button>
    </header>
    <div class="workspace-body">
      <aside class="nav-rail">
        ${tabs.map((t) => `
          <button class="nav-item ${state.tab === t.id ? "active" : ""}" data-action="switch-tab" data-tab="${t.id}">
            <span class="nav-emoji">${t.icon}</span>
            <span>${esc(uiText(t.key, L))}</span>
          </button>
        `).join("")}
      </aside>
      <main class="main-scroll">${bodyHtml}</main>
    </div>
    <nav class="bottom-nav">
      ${tabs.map((t) => `
        <button class="nav-item ${state.tab === t.id ? "active" : ""}" data-action="switch-tab" data-tab="${t.id}">
          <span class="nav-emoji">${t.icon}</span>
          <span>${esc(uiText(t.key, L))}</span>
        </button>
      `).join("")}
    </nav>
  `;
}

function renderPathTab() {
  const L = state.language;
  const profile = state.profile || {};
  const userLevel = profile.currentLevel || "A1";
  const unit = UNITS.find((u) => u.level === state.selectedLevel) || UNITS[1];
  const firstUncompleted = unit.lessons.find((l) => !(state.progressMap[l.id]?.stars > 0))?.id || unit.lessons[0]?.id;
  const completedInUnit = unit.lessons.filter((l) => (state.progressMap[l.id]?.stars || 0) > 0).length;

  return `
    <div style="display:flex;flex-direction:column;gap:16px;">
      <div>
        <div style="font-size:0.86rem;font-weight:700;color:var(--text-muted);margin-bottom:6px;">${esc(uiText("select_level_hint", L))}</div>
        <div class="level-chips">
          ${CEFR_LEVELS.map((lvl) => {
            const u = UNITS.find((x) => x.level === lvl);
            const done = u.lessons.filter((l) => (state.progressMap[l.id]?.stars || 0) > 0).length;
            const allDone = done === u.lessons.length;
            return `
              <button class="level-chip ltr ${state.selectedLevel === lvl ? "selected" : ""} ${allDone ? "done" : ""}" data-action="select-level" data-level="${lvl}">
                <span>${lvl}</span>
                <span style="font-size:0.78rem;opacity:0.85;">${allDone ? "✓" : `${done}/${u.lessons.length}`}</span>
              </button>
            `;
          }).join("")}
        </div>
      </div>

      <div class="unit-banner">
        <div>
          <div style="font-size:0.82rem;opacity:0.85;font-weight:700;">${esc(unit.level)} • ${esc(uiText("unit_active_badge", L))}</div>
          <div style="font-size:1.18rem;font-weight:800;">${esc(contentText(unit.titleKey, L))}</div>
          <div style="font-size:0.86rem;opacity:0.88;">${esc(contentText(unit.descriptionKey, L))}</div>
        </div>
        <button class="guidebook-btn" data-action="open-guidebook" title="${esc(uiText("guidebook_title", L))}">📖</button>
      </div>

      <div class="winding-path">
        ${unit.lessons.map((lesson, idx) => {
          const stars = Number(state.progressMap[lesson.id]?.stars || 0);
          const done = stars > 0;
          const isCur = lesson.id === firstUncompleted;
          const isSpeaking = lesson.exercises.some((e) => e.type === "SPEAKING");
          const shift = idx % 4 === 1 ? "42px" : idx % 4 === 3 ? "-42px" : "0px";
          return `
            <div class="lesson-node-wrap" style="transform:translateX(${shift});">
              ${isCur ? `<div class="node-tooltip">${esc(uiText("start_node_tooltip", L))}</div>` : ""}
              <button class="stone-btn ${done ? "completed" : isCur ? "" : "pending"}" data-action="start-lesson" data-lesson="${lesson.id}">
                ${isSpeaking ? "🎙️" : done ? "✓" : isCur ? "★" : "▶"}
              </button>
              ${stars > 0 ? `<div style="color:var(--gold);letter-spacing:2px;">${"★".repeat(stars)}${"☆".repeat(3 - stars)}</div>` : ""}
              <div class="lesson-label-card" data-action="start-lesson" data-lesson="${lesson.id}">
                <div>
                  <div style="font-weight:800;font-size:0.95rem;">${esc(contentText(lesson.titleKey, L))}</div>
                  <div style="font-size:0.78rem;color:var(--text-muted);">${esc(contentText(lesson.subtitleKey, L))}</div>
                </div>
                <strong class="ltr" style="color:var(--blue-primary);">+${lesson.xpReward}</strong>
              </div>
              ${idx === 1 ? `
                <button class="icon-btn" data-action="open-chest" style="margin-top:8px;font-size:1.8rem;width:68px;height:68px;border-radius:20px;${completedInUnit >= 2 ? "background:var(--gold-container);border-color:var(--gold);" : ""}">
                  🎁
                </button>
              ` : ""}
            </div>
          `;
        }).join("")}
      </div>

      <div class="card" style="display:flex;flex-direction:column;gap:12px;">
        <div style="display:flex;align-items:center;gap:12px;">
          ${owlFaceSvg(54)}
          <div>
            <strong>${profile.placementCompleted ? `${esc(uiText("your_level", L))}: ${esc(uiText("level_" + userLevel.toLowerCase(), L))}` : esc(uiText("placement_card_title", L))}</strong>
            <div style="font-size:0.88rem;color:var(--text-muted);">${esc(uiText("placement_card_desc", L))}</div>
          </div>
        </div>
        <button class="tactile-btn" data-action="start-placement">${esc(uiText(profile.placementCompleted ? "retake_placement" : "start_placement", L))}</button>
      </div>
    </div>
  `;
}

function renderSoundsTab() {
  const L = state.language;
  const total = PHONICS_VOWELS.length + PHONICS_CONSONANTS.length;
  const done = state.practicedPhonics.size;
  const tile = (p) => `
    <button class="choice-card ${state.practicedPhonics.has(p.id) ? "selected" : ""}" data-action="play-phonics" data-id="${p.id}" data-word="${p.word}">
      <span class="ltr" style="font-size:1.3rem;font-weight:800;color:var(--blue-primary);">/${esc(p.ipa)}/</span>
      <span class="ltr" style="font-size:0.95rem;">${esc(p.word)}</span>
    </button>
  `;
  return `
    <div style="display:flex;flex-direction:column;gap:16px;">
      <div class="card">
        <h2 style="margin:0 0 6px;">${esc(uiText("sounds_title", L))}</h2>
        <p style="margin:0 0 12px;color:var(--text-muted);">${esc(uiText("sounds_subtitle", L))}</p>
        <div class="progress-track" style="margin-bottom:10px;"><div class="progress-fill" style="width:${(done / total) * 100}%"></div></div>
        <button class="tactile-btn" data-action="start-lesson" data-lesson="${PHONICS_DRILL_LESSON.id}">${esc(uiText("start_sounds_drill", L))}</button>
      </div>
      <div>
        <h3 style="margin:0 0 8px;">${esc(uiText("vowels_section", L))}</h3>
        <div class="choice-grid" style="grid-template-columns:repeat(3,1fr);">${PHONICS_VOWELS.map(tile).join("")}</div>
      </div>
      <div>
        <h3 style="margin:0 0 8px;">${esc(uiText("consonants_section", L))}</h3>
        <div class="choice-grid" style="grid-template-columns:repeat(3,1fr);">${PHONICS_CONSONANTS.map(tile).join("")}</div>
      </div>
    </div>
  `;
}

function renderSpeakingTab() {
  const L = state.language;
  const card = SPEAKING_CARDS[state.speakingIdx % SPEAKING_CARDS.length];
  const target = state.customPhrase.trim() || card.englishText;
  return `
    <div style="display:flex;flex-direction:column;gap:14px;">
      <div class="card">
        <h2 style="margin:0 0 4px;">${esc(uiText("speaking_title", L))}</h2>
        <p style="margin:0 0 12px;color:var(--text-muted);">${esc(uiText("speaking_subtitle", L))}</p>
        <div style="display:flex;gap:8px;overflow-x:auto;padding-bottom:8px;">
          ${SPEAKING_CARDS.map((c, idx) => `
            <button class="level-chip ltr ${idx === state.speakingIdx ? "selected" : ""}" data-action="pick-speaking-card" data-idx="${idx}">${c.level} #${idx + 1}</button>
          `).join("")}
        </div>
        <div class="card" style="background:var(--surface-variant);margin:8px 0;text-align:center;">
          <div class="ltr" style="font-size:1.3rem;font-weight:800;color:var(--blue-primary);">${esc(target)}</div>
          <div class="ltr" style="font-size:0.85rem;color:var(--text-muted);">${esc(card.phoneticGuide)}</div>
          <div style="margin-top:4px;font-weight:700;">${esc(contentText(card.meaningKey, L))}</div>
          <div style="display:flex;gap:8px;justify-content:center;margin-top:10px;">
            <button class="pill" data-action="speak-tts" data-text="${esc(target)}">🔊 ${esc(uiText("tap_listen", L))}</button>
            <button class="pill" data-action="speak-tts" data-slow="1" data-text="${esc(target)}">🐢 ${esc(uiText("tap_slow", L))}</button>
          </div>
        </div>
        <label style="display:block;font-size:0.85rem;font-weight:700;margin-bottom:6px;">${esc(uiText("custom_phrase_label", L))}</label>
        <input id="custom-speaking-input" class="text-input ltr" placeholder="${esc(uiText("custom_phrase_placeholder", L))}" value="${esc(state.customPhrase)}" />
        <button class="tactile-btn ${state.isRecording ? "red" : ""}" data-action="toggle-speaking-rec" style="margin-top:12px;" ${state.speakingBusy ? "disabled" : ""}>
          ${state.speakingBusy ? esc(uiText("analyzing_audio", L)) : state.isRecording ? esc(uiText("stop_record_btn", L)) : `🎙️ ${esc(uiText("record_btn", L))}`}
        </button>
        ${state.speakingError ? `<p style="color:var(--red);font-weight:700;">${esc(state.speakingError)}</p>` : ""}
      </div>

      ${state.speakingResult ? `
        <div class="card" style="border-color:var(--blue-primary);">
          <div style="display:flex;justify-content:space-between;align-items:center;">
            <strong>${esc(uiText("pronunciation_score", L))}</strong>
            <span class="ltr" style="font-size:1.6rem;font-weight:900;color:${state.speakingResult.score >= 75 ? "var(--green)" : "var(--gold)"};">${state.speakingResult.score}/100</span>
          </div>
          <div style="margin-top:8px;">
            <strong>${esc(uiText("mispronounced_sounds", L))}</strong>
            <div style="margin-top:4px;color:var(--text-muted);">
              ${state.speakingResult.mispronouncedSounds.length ? state.speakingResult.mispronouncedSounds.map((s) => `<span class="badge banned ltr" style="margin:2px;">${esc(s)}</span>`).join("") : esc(uiText("no_mispronounced", L))}
            </div>
          </div>
          <div style="margin-top:10px;">
            <strong>${esc(uiText("coach_advice", L))}</strong>
            <p style="margin:4px 0 0;">${esc(state.speakingResult.advice)}</p>
          </div>
        </div>
      ` : ""}

      ${state.speakingHistory.length ? `
        <div class="card">
          <h3 style="margin:0 0 8px;">${esc(uiText("recent_speaking_history", L))}</h3>
          <div style="display:flex;flex-direction:column;gap:8px;">
            ${state.speakingHistory.map((h) => `
              <div style="padding:10px;border-radius:14px;background:var(--surface-variant);display:flex;justify-content:space-between;gap:8px;">
                <span class="ltr" style="font-weight:700;">${esc(h.promptText)}</span>
                <strong class="ltr" style="color:var(--blue-primary);">${Number(h.score || 0)}%</strong>
              </div>
            `).join("")}
          </div>
        </div>
      ` : ""}
    </div>
  `;
}

function renderVipTab() {
  const L = state.language;
  const email = state.authUser?.email || "";
  const unlocked = isVipUnlocked(state.profile, email);
  const pendingReq = state.supportRequests.some((r) => r.status === "pending");

  if (!unlocked) {
    return `
      <div class="aria-aurora" style="display:flex;flex-direction:column;align-items:center;text-align:center;gap:14px;">
        <span class="badge pro">${esc(uiText("plan_basic", L))} • ${esc(uiText("vip_locked_badge", L))}</span>
        <div style="position:relative;">
          <img src="./assets/aria.jpg" alt="Aria" class="aria-portrait" style="width:132px;height:132px;filter:blur(6px);opacity:0.65;" />
          <div style="position:absolute;inset:0;display:grid;place-items:center;font-size:2rem;">🔒</div>
        </div>
        <h2 style="margin:0;">${esc(uiText("vip_locked_title", L))}</h2>
        <p style="margin:0;color:var(--text-muted);">${esc(uiText("vip_locked_desc", L))}</p>
        <div style="width:100%;display:flex;flex-direction:column;gap:8px;text-align:start;">
          ${["vip_locked_feat_1", "vip_locked_feat_2", "vip_locked_feat_3"].map((k) => `
            <div style="padding:10px 12px;border-radius:14px;background:var(--surface-variant);font-weight:600;">✨ ${esc(uiText(k, L))}</div>
          `).join("")}
        </div>
        ${state.upgradeNotice || pendingReq ? `
          <div class="badge green" style="padding:14px;border-radius:16px;font-size:0.92rem;line-height:1.5;">
            ✓ ${esc(state.upgradeNotice || uiText("upgrade_request_sent", L))}
          </div>
        ` : `
          <input id="upgrade-note-input" class="text-input" placeholder="${esc(uiText("upgrade_note_hint", L))}" />
          <button class="tactile-btn gold" data-action="submit-pro-request">${esc(uiText("vip_contact_support_btn", L))}</button>
        `}
        <a class="tactile-btn outline" href="mailto:${ADMIN_EMAIL}?subject=Zimanek%20Pro%20Upgrade&body=${encodeURIComponent(email)}" style="text-decoration:none;">
          ✉ ${esc(uiText("email_support_btn", L))} (${ADMIN_EMAIL})
        </a>
      </div>
    `;
  }

  const rem = Math.max(0, VIP_DAILY_LIMIT_SEC - state.vipUsedToday);
  const timerStr = `${String(Math.floor(rem / 60)).padStart(2, "0")}:${String(rem % 60).padStart(2, "0")}`;
  const reply = state.vipLatestReply;

  return `
    <div class="aria-aurora" style="display:flex;flex-direction:column;gap:12px;">
      <div style="display:flex;align-items:center;gap:12px;">
        <img src="./assets/aria.jpg" alt="Aria" class="aria-portrait ${state.isRecording ? "recording" : ""}" />
        <div style="flex:1;">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:6px;">
            <span class="badge" style="background:linear-gradient(90deg,#2563EB,#8B5CF6);color:#fff;">${esc(uiText("vip_badge", L))}</span>
            <span id="vip-timer-text" class="pill ltr" style="min-height:28px;padding:2px 10px;font-size:0.82rem;">⏱ ${timerStr}</span>
          </div>
          <div style="font-weight:800;font-size:1.05rem;margin-top:4px;">${esc(uiText("vip_tutor_name", L))}</div>
          <div style="font-size:0.82rem;color:var(--text-muted);">${esc(state.isRecording ? uiText("vip_listening_now", L) : state.vipBusy ? uiText("vip_thinking_now", L) : uiText("vip_tutor_sub", L))}</div>
        </div>
      </div>

      ${reply?.hasMistake && reply.correctedEnglish ? `
        <div class="mistake-box">
          <strong style="color:var(--red);">⚠ ${esc(uiText("vip_mistake_box_title", L))}</strong>
          ${reply.heardTranscript ? `<div style="font-size:0.88rem;">${esc(uiText("vip_you_said", L))} <span class="ltr" style="text-decoration:line-through;color:var(--red);">${esc(reply.heardTranscript)}</span></div>` : ""}
          <button class="tactile-btn green" data-action="speak-tts" data-woman="1" data-text="${esc(reply.correctedEnglish)}" style="min-height:44px;justify-content:space-between;padding:8px 14px;">
            <span class="ltr">${esc(reply.correctedEnglish)}</span><span>🔊</span>
          </button>
          ${reply.mistakeReason ? `<div style="font-size:0.86rem;">${esc(reply.mistakeReason)}</div>` : ""}
        </div>
      ` : ""}

      <div style="display:flex;flex-direction:column;gap:10px;max-height:360px;overflow-y:auto;">
        ${state.vipMessages.length === 0 ? `
          <div class="card">
            <p style="margin:0 0 10px;">${esc(uiText("vip_teacher_greeting", L))}</p>
            <button class="pill ltr" data-action="speak-tts" data-woman="1" data-text="Hi! I am Aria, your English teacher. Speak or write to me anytime!">🔊 Hi! I am Aria, your English teacher.</button>
          </div>
        ` : state.vipMessages.map((m) => m.isUser ? `
          <div class="bubble mine">${esc(m.text)}</div>
        ` : `
          <div class="card" style="padding:12px;">
            <div style="display:flex;justify-content:space-between;align-items:center;">
              <span class="badge pro ltr">${esc(m.reply.detectedLanguage || "English")}</span>
              <button class="icon-btn" data-action="speak-tts" data-woman="1" data-text="${esc(m.reply.teacherReplyEnglish)}" style="min-width:40px;min-height:40px;">🔊</button>
            </div>
            <div class="ltr" style="font-weight:700;margin-top:6px;">${esc(m.reply.teacherReplyEnglish)}</div>
            <div style="font-size:0.9rem;color:var(--text-muted);margin-top:4px;unicode-bidi:plaintext;">${esc(m.reply.teacherReplyNative)}</div>
          </div>
        `).join("")}
      </div>

      ${state.vipError ? `<div class="badge banned" style="padding:10px;">${esc(state.vipError)}</div>` : ""}

      ${rem <= 0 ? `
        <div class="card" style="text-align:center;">
          <strong style="color:var(--gold);">${esc(uiText("vip_time_up_title", L))}</strong>
          <p style="margin:6px 0 0;font-size:0.88rem;color:var(--text-muted);">${esc(uiText("vip_time_up_desc", L))}</p>
        </div>
      ` : `
        <div style="display:flex;gap:8px;align-items:flex-end;">
          <button class="icon-btn" data-action="toggle-vip-rec" style="background:${state.isRecording ? "var(--red)" : "var(--blue-primary)"};color:#fff;border:none;border-radius:50%;flex-shrink:0;" ${state.vipBusy ? "disabled" : ""}>
            ${state.isRecording ? "⏹" : "🎙️"}
          </button>
          <textarea id="vip-text-input" class="text-input chat-textarea" rows="1" placeholder="${esc(uiText("vip_type_hint", L))}" ${state.vipBusy ? "disabled" : ""}>${esc(state.vipDraft || "")}</textarea>
          <button class="icon-btn" data-action="send-vip-text" style="background:var(--blue-primary);color:#fff;border:none;border-radius:50%;flex-shrink:0;" ${state.vipBusy ? "disabled" : ""}>➤</button>
        </div>
      `}
    </div>
  `;
}

function renderLeaderboardTab() {
  const L = state.language;
  const uid = state.authUser?.uid || "";
  const unreadTotal = state.chatRooms.reduce((acc, r) => acc + (r.unreadForUid === uid ? Number(r.unreadCount || 0) : 0), 0);
  const incoming = state.friendships.filter((f) => f.status === "pending" && f.recipientId === uid);
  const outgoing = state.friendships.filter((f) => f.status === "pending" && f.requesterId === uid);
  const accepted = state.friendships.filter((f) => f.status === "accepted");
  const byUid = Object.fromEntries(state.leaderboard.map((e) => [e.userId, e]));
  const fByPid = Object.fromEntries(state.friendships.map((f) => [f.pairId, f]));

  return `
    <div style="display:flex;flex-direction:column;gap:14px;">
      <div class="subtabs">
        <button class="subtab-btn ${state.socialSubTab === "leaderboard" ? "active" : ""}" data-action="social-subtab" data-sub="leaderboard">${esc(uiText("tab_leaderboard", L))}</button>
        <button class="subtab-btn ${state.socialSubTab === "friends" ? "active" : ""}" data-action="social-subtab" data-sub="friends">${esc(uiText("tab_friends", L))} ${incoming.length ? `(${incoming.length})` : ""}</button>
        <button class="subtab-btn ${state.socialSubTab === "chats" ? "active" : ""}" data-action="social-subtab" data-sub="chats">${esc(uiText("tab_chats", L))} ${unreadTotal ? `(${unreadTotal})` : ""}</button>
      </div>

      ${state.socialError ? `<div class="badge banned" style="padding:10px;border-radius:12px;">${esc(state.socialError)}</div>` : ""}
      ${state.socialNotice ? `<div class="badge green" style="padding:10px;border-radius:12px;">✓ ${esc(state.socialNotice)}</div>` : ""}

      ${state.socialSubTab === "leaderboard" ? `
        <div class="card">
          <h2 style="margin:0 0 4px;">${esc(uiText("leaderboard_title", L))}</h2>
          <p style="margin:0;color:var(--text-muted);">${esc(uiText("leaderboard_subtitle", L))}</p>
        </div>
        ${state.leaderboard.length === 0 ? `<div class="card">${esc(uiText("leaderboard_empty", L))}</div>` :
          state.leaderboard.map((e, i) => {
            const isSelf = e.userId === uid;
            const pid = pairId(uid, e.userId);
            const f = fByPid[pid];
            let quickBtn = "";
            if (!isSelf && uid) {
              if (!f) {
                quickBtn = `<button class="pill" data-action="send-friend" data-uid="${esc(e.userId)}" style="background:var(--blue-primary);color:#fff;border:none;">+ ${esc(uiText("add_friend_btn", L))}</button>`;
              } else if (f.status === "pending" && f.requesterId === uid) {
                quickBtn = `<span class="badge basic">${esc(uiText("request_sent_btn", L))}</span>`;
              } else if (f.status === "pending" && f.recipientId === uid) {
                quickBtn = `<button class="pill" data-action="accept-friend" data-pid="${esc(pid)}" style="background:var(--green);color:#fff;border:none;">✓ ${esc(uiText("accept_friend_btn", L))}</button>`;
              } else if (f.status === "accepted") {
                quickBtn = `<button class="pill" data-action="open-chat" data-uid="${esc(e.userId)}" style="background:var(--blue-container);color:var(--blue-primary);border-color:var(--blue-primary);">💬</button>`;
              }
            }
            return `
              <div class="card" data-action="open-peer" data-uid="${esc(e.userId)}" style="cursor:pointer;display:flex;align-items:center;gap:10px;${isSelf ? "border-color:var(--blue-primary);" : ""}">
                <strong class="ltr" style="width:26px;text-align:center;">#${i + 1}</strong>
                ${renderAvatarHtml(e, 44)}
                <div style="flex:1;min-width:0;">
                  <div style="font-weight:800;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${esc(e.displayName)} ${e.plan === "pro" ? '<span class="badge pro ltr">PRO</span>' : ""}</div>
                  <div style="font-size:0.8rem;color:var(--text-muted);">${esc(e.currentLevel || "A1")} • ${e.online ? esc(uiText("status_online", L)) : esc(uiText("status_offline", L))}</div>
                </div>
                <div style="display:flex;flex-direction:column;align-items:flex-end;gap:4px;">
                  <strong class="ltr" style="color:var(--blue-primary);">${Number(e.xp || 0)} XP</strong>
                  ${quickBtn}
                </div>
              </div>
            `;
          }).join("")}
      ` : ""}

      ${state.socialSubTab === "friends" ? `
        ${incoming.length ? `
          <h3 style="margin:4px 0;">${esc(uiText("friend_requests_section", L))}</h3>
          ${incoming.map((f) => {
            const peer = byUid[f.requesterId] || { userId: f.requesterId, displayName: "Learner" };
            return `
              <div class="card" style="display:flex;align-items:center;gap:10px;">
                ${renderAvatarHtml(peer, 44)}
                <strong style="flex:1;">${esc(peer.displayName)}</strong>
                <button class="pill" data-action="accept-friend" data-pid="${esc(f.pairId)}" style="background:var(--green);color:#fff;border:none;">${esc(uiText("accept_friend_btn", L))}</button>
                <button class="pill" data-action="remove-friend" data-pid="${esc(f.pairId)}" style="background:var(--red);color:#fff;border:none;">${esc(uiText("reject_friend_btn", L))}</button>
              </div>
            `;
          }).join("")}
        ` : ""}
        ${outgoing.length ? `
          <h3 style="margin:4px 0;">${esc(uiText("request_sent_btn", L))}</h3>
          ${outgoing.map((f) => {
            const peer = byUid[f.recipientId] || { userId: f.recipientId, displayName: "Learner" };
            return `
              <div class="card" style="display:flex;align-items:center;gap:10px;">
                ${renderAvatarHtml(peer, 44)}
                <div style="flex:1;">
                  <strong>${esc(peer.displayName)}</strong>
                  <div style="font-size:0.8rem;color:var(--text-muted);">${esc(uiText("request_sent_btn", L))}</div>
                </div>
                <button class="pill" data-action="remove-friend" data-pid="${esc(f.pairId)}">${esc(uiText("cancel_request_btn", L))}</button>
              </div>
            `;
          }).join("")}
        ` : ""}
        <h3 style="margin:4px 0;">${esc(uiText("accepted_friends_section", L))}</h3>
        ${accepted.length === 0 ? `<div class="card">${esc(uiText("no_friends_yet", L))}</div>` :
          accepted.map((f) => {
            const peerUid = f.requesterId === uid ? f.recipientId : f.requesterId;
            const peer = byUid[peerUid] || { userId: peerUid, displayName: "Learner" };
            return `
              <div class="card" data-action="open-peer" data-uid="${esc(peerUid)}" style="cursor:pointer;display:flex;align-items:center;gap:10px;">
                ${renderAvatarHtml(peer, 46)}
                <div style="flex:1;">
                  <strong>${esc(peer.displayName)}</strong>
                  <div style="font-size:0.8rem;color:var(--text-muted);">${peer.online ? esc(uiText("status_online", L)) : esc(uiText("status_offline", L))}</div>
                </div>
                <button class="pill" data-action="open-chat" data-uid="${esc(peerUid)}" style="background:var(--blue-primary);color:#fff;border:none;">💬 ${esc(uiText("send_message_btn", L))}</button>
              </div>
            `;
          }).join("")}
      ` : ""}

      ${state.socialSubTab === "chats" ? `
        ${state.chatRooms.length === 0 ? `<div class="card">${esc(uiText("no_chats_yet", L))}</div>` :
          state.chatRooms.map((r) => {
            const peerUid = (r.memberUids || []).find((x) => x !== uid) || "";
            const peer = byUid[peerUid] || { userId: peerUid, displayName: "Learner" };
            const unread = r.unreadForUid === uid && r.unreadCount > 0;
            const ticks = r.lastSenderId === uid
              ? (r.lastMessageStatus === "SEEN" ? '<span class="ticks seen">✓✓</span>' : r.lastMessageStatus === "DELIVERED" ? '✓✓' : '✓')
              : "";
            return `
              <div class="card" data-action="open-chat" data-uid="${esc(peerUid)}" style="cursor:pointer;display:flex;align-items:center;gap:12px;">
                ${renderAvatarHtml(peer, 48)}
                <div style="flex:1;min-width:0;">
                  <strong>${esc(peer.displayName)}</strong>
                  <div style="font-size:0.86rem;color:var(--text-muted);white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${ticks} ${esc(r.lastMessageText || "")}</div>
                </div>
                ${unread ? `<span class="badge" style="background:var(--green);color:#fff;">${r.unreadCount}</span>` : ""}
              </div>
            `;
          }).join("")}
      ` : ""}
    </div>
  `;
}

function renderProfileTab() {
  const L = state.language;
  const p = state.profile || {};
  const admin = isAdminEmail(state.authUser?.email);
  const pro = admin || String(p.plan || "basic").toLowerCase() === "pro";

  return `
    <div style="display:flex;flex-direction:column;gap:14px;">
      <div class="card" style="display:flex;flex-direction:column;gap:14px;">
        <div style="display:flex;align-items:center;gap:14px;">
          ${renderAvatarHtml(p, 72)}
          <div style="flex:1;">
            <div style="font-size:1.25rem;font-weight:800;">${esc(p.displayName || uiText("default_learner_name", L))}</div>
            <div style="color:var(--blue-primary);font-weight:700;">${esc(uiText("level_" + (p.currentLevel || "A1").toLowerCase(), L))}</div>
            <span class="badge ${pro ? "pro" : "basic"}" style="margin-top:4px;">${esc(uiText(pro ? "plan_pro" : "plan_basic", L))}</span>
          </div>
        </div>
        <label class="pill" style="justify-content:center;cursor:pointer;">
          📷 ${esc(uiText("change_profile_photo", L))}
          <input type="file" accept="image/*" id="profile-photo-input" style="display:none;" />
        </label>
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
          <div style="padding:12px;border-radius:14px;background:var(--blue-container);text-align:center;">
            <strong class="ltr" style="font-size:1.3rem;color:var(--blue-primary);">${Number(p.xp || 0)}</strong>
            <div style="font-size:0.85rem;">${esc(uiText("xp_label", L))}</div>
          </div>
          <div style="padding:12px;border-radius:14px;background:var(--gold-container);text-align:center;">
            <strong class="ltr" style="font-size:1.3rem;color:var(--gold);">${Number(p.streakDays || 0)}</strong>
            <div style="font-size:0.85rem;">${esc(uiText("streak_label", L))}</div>
          </div>
        </div>
      </div>

      <div class="card" style="display:flex;flex-direction:column;gap:10px;">
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <strong>${esc(uiText("haptics_label", L))}</strong>
          <button class="pill" data-action="toggle-haptics">${state.hapticsEnabled ? "✓ ON" : "OFF"}</button>
        </div>
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <strong>${esc(uiText("sound_fx_label", L))}</strong>
          <button class="pill" data-action="toggle-sound">${state.soundFxEnabled ? "✓ ON" : "OFF"}</button>
        </div>
      </div>

      <div class="card" style="display:flex;flex-direction:column;gap:8px;">
        <strong>${esc(uiText("choose_language", L))}</strong>
        ${[["badini", "کوردی (بادینی)"], ["sorani", "کوردی (سۆرانی)"], ["arabic", "العربية"]].map(([c, label]) => `
          <button class="choice-card ${L === c ? "selected" : ""}" data-action="pref-lang" data-lang="${c}" style="flex-direction:row;justify-content:space-between;">
            <span>${esc(label)}</span><span>${L === c ? "✓" : ""}</span>
          </button>
        `).join("")}
      </div>

      <div class="card" style="display:flex;flex-direction:column;gap:8px;">
        <strong>${esc(uiText("theme_label", L))}</strong>
        <div class="subtabs">
          ${["system", "light", "dark"].map((t) => `
            <button class="subtab-btn ${(p.themeMode || state.theme) === t ? "active" : ""}" data-action="pref-theme" data-theme="${t}">${esc(uiText("theme_" + t, L))}</button>
          `).join("")}
        </div>
      </div>

      <button class="tactile-btn" data-action="start-placement">${esc(uiText("retake_placement", L))}</button>
      <button class="tactile-btn red" data-action="signout">${esc(uiText("sign_out", L))}</button>
    </div>
  `;
}

function renderAdminTab() {
  const L = state.language;
  const uid = state.authUser?.uid || "";
  const users = state.adminUsers;
  const reqs = state.supportRequests;
  const pendingCount = reqs.filter((r) => r.status === "pending").length;
  const proCount = users.filter((u) => String(u.plan || "basic").toLowerCase() === "pro").length;
  const bannedCount = users.filter((u) => Boolean(u.banned)).length;

  const q = state.adminSearch.trim().toLowerCase();
  const filtered = users.filter((u) => {
    const isPro = String(u.plan || "basic").toLowerCase() === "pro";
    const mf = state.adminFilter === "all" ||
      (state.adminFilter === "pro" && isPro) ||
      (state.adminFilter === "basic" && !isPro) ||
      (state.adminFilter === "banned" && u.banned);
    const mq = !q || (u.displayName || "").toLowerCase().includes(q) || (u.email || "").toLowerCase().includes(q);
    return mf && mq;
  });

  return `
    <div style="display:flex;flex-direction:column;gap:14px;">
      <div class="unit-banner" style="flex-direction:column;align-items:stretch;">
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <div>
            <strong style="font-size:1.2rem;">🛡️ ${esc(uiText("admin_title", L))}</strong>
            <div class="ltr" style="font-size:0.82rem;opacity:0.9;">${ADMIN_EMAIL}</div>
          </div>
        </div>
        <div style="font-size:0.88rem;opacity:0.92;">${esc(uiText("admin_subtitle", L))}</div>
        <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:8px;text-align:center;">
          <div style="background:rgba(255,255,255,0.16);border-radius:12px;padding:8px;"><strong class="ltr">${users.length}</strong><div style="font-size:0.75rem;">${esc(uiText("admin_filter_all", L))}</div></div>
          <div style="background:rgba(255,255,255,0.16);border-radius:12px;padding:8px;"><strong class="ltr">${proCount}</strong><div style="font-size:0.75rem;">Pro</div></div>
          <div style="background:rgba(255,255,255,0.16);border-radius:12px;padding:8px;"><strong class="ltr">${bannedCount}</strong><div style="font-size:0.75rem;">${esc(uiText("admin_filter_banned", L))}</div></div>
        </div>
      </div>

      <div class="subtabs">
        <button class="subtab-btn ${state.adminSubTab === "users" ? "active" : ""}" data-action="admin-subtab" data-sub="users">${esc(uiText("admin_users_tab", L))} (${users.length})</button>
        <button class="subtab-btn ${state.adminSubTab === "requests" ? "active" : ""}" data-action="admin-subtab" data-sub="requests">${esc(uiText("admin_requests_tab", L))} (${pendingCount})</button>
      </div>

      ${state.adminSubTab === "users" ? `
        <input id="admin-search-input" class="text-input" placeholder="${esc(uiText("admin_search_hint", L))}" value="${esc(state.adminSearch)}" />
        <div class="level-chips">
          ${["all", "pro", "basic", "banned"].map((f) => `
            <button class="level-chip ${state.adminFilter === f ? "selected" : ""}" data-action="admin-filter" data-filter="${f}">${esc(uiText("admin_filter_" + f, L))}</button>
          `).join("")}
        </div>
        ${filtered.length === 0 ? `<div class="card">${esc(uiText("admin_no_users", L))}</div>` :
          filtered.map((u) => {
            const targetUid = u.userId || u.id;
            const isPro = String(u.plan || "basic").toLowerCase() === "pro";
            const self = targetUid === uid || isAdminEmail(u.email);
            return `
              <div class="card" style="display:flex;flex-direction:column;gap:10px;border-color:${u.banned ? "var(--red)" : isPro ? "var(--gold)" : "var(--outline)"};">
                <div style="display:flex;align-items:center;gap:10px;">
                  ${renderAvatarHtml(u, 46)}
                  <div style="flex:1;min-width:0;">
                    <strong>${esc(u.displayName || uiText("default_learner_name", L))}</strong>
                    <div class="ltr" style="font-size:0.8rem;color:var(--text-muted);overflow:hidden;text-overflow:ellipsis;">${esc(u.email || "")}</div>
                    <div class="ltr" style="font-size:0.8rem;color:var(--blue-primary);">${esc(u.currentLevel || "A1")} • ${Number(u.xp || 0)} XP</div>
                  </div>
                  <div style="display:flex;flex-direction:column;gap:4px;align-items:flex-end;">
                    <span class="badge ${isPro ? "pro" : "basic"} ltr">${isPro ? "PRO" : "BASIC"}</span>
                    ${u.banned ? `<span class="badge banned">${esc(uiText("banned_badge", L))}</span>` : ""}
                  </div>
                </div>
                ${!self ? `
                  <div style="display:flex;gap:8px;">
                    <button class="tactile-btn ${isPro ? "outline" : "gold"}" data-action="admin-set-plan" data-uid="${esc(targetUid)}" data-plan="${isPro ? "basic" : "pro"}" style="min-height:42px;font-size:0.86rem;">
                      ${esc(uiText(isPro ? "downgrade_to_basic_btn" : "upgrade_to_pro_btn", L))}
                    </button>
                    <button class="tactile-btn ${u.banned ? "green" : "red"}" data-action="admin-set-ban" data-uid="${esc(targetUid)}" data-ban="${u.banned ? "0" : "1"}" style="min-height:42px;font-size:0.86rem;">
                      ${esc(uiText(u.banned ? "unban_user_btn" : "ban_user_btn", L))}
                    </button>
                  </div>
                ` : ""}
              </div>
            `;
          }).join("")}
      ` : `
        ${reqs.length === 0 ? `<div class="card">${esc(uiText("admin_no_requests", L))}</div>` :
          reqs.map((r) => `
            <div class="card" style="display:flex;flex-direction:column;gap:8px;">
              <div style="display:flex;justify-content:space-between;align-items:center;">
                <div>
                  <strong>${esc(r.displayName || r.userEmail)}</strong>
                  <div class="ltr" style="font-size:0.82rem;color:var(--text-muted);">${esc(r.userEmail || "")}</div>
                </div>
                <span class="badge ${r.status === "approved" ? "green" : r.status === "rejected" ? "banned" : "pro"} ltr">${esc((r.status || "pending").toUpperCase())}</span>
              </div>
              ${r.note ? `<div>${esc(r.note)}</div>` : ""}
              ${r.status === "pending" ? `
                <div style="display:flex;gap:8px;">
                  <button class="tactile-btn green" data-action="admin-resolve-req" data-id="${esc(r.id)}" data-uid="${esc(r.userId)}" data-approve="1" style="min-height:42px;font-size:0.86rem;">${esc(uiText("admin_approve_pro_btn", L))}</button>
                  <button class="tactile-btn outline" data-action="admin-resolve-req" data-id="${esc(r.id)}" data-uid="${esc(r.userId)}" data-approve="0" style="min-height:42px;font-size:0.86rem;">${esc(uiText("admin_reject_request_btn", L))}</button>
                </div>
              ` : ""}
            </div>
          `).join("")}
      `}
    </div>
  `;
}

// --- Overlays: Placement, Lesson, Streak, Chat, Modals ---
function renderPlacementOverlay() {
  const L = state.language;
  if (state.placementDoneLevel) {
    return `
      <div style="min-height:100dvh;display:flex;align-items:center;justify-content:center;padding:20px;">
        <div class="card" style="width:100%;max-width:460px;text-align:center;display:flex;flex-direction:column;gap:14px;">
          <div style="margin:0 auto;">${owlFaceSvg(88)}</div>
          <h2 style="margin:0;">${esc(uiText("placement_result_title", L))}</h2>
          <div class="ltr" style="font-size:2rem;font-weight:900;color:var(--blue-primary);">${esc(state.placementDoneLevel)}</div>
          <p style="margin:0;color:var(--text-muted);">${esc(uiText("placement_result_desc", L))}</p>
          <button class="tactile-btn" data-action="finish-placement">${esc(uiText("continue_btn", L))}</button>
        </div>
      </div>
    `;
  }

  const q = PLACEMENT_QUESTIONS[state.placementIdx];
  return `
    <div style="min-height:100dvh;max-width:560px;margin:0 auto;padding:18px 16px;display:flex;flex-direction:column;gap:16px;">
      <div style="display:flex;align-items:center;gap:10px;">
        <button class="icon-btn" data-action="close-overlay">✕</button>
        <div class="progress-track"><div class="progress-fill" style="width:${((state.placementIdx + 1) / PLACEMENT_QUESTIONS.length) * 100}%"></div></div>
      </div>
      <div class="card" style="display:flex;flex-direction:column;gap:14px;flex:1;">
        <h2 style="margin:0;">${esc(contentText(q.questionKey, L))}</h2>
        ${q.englishPrompt ? `
          <button class="pill ltr" data-action="speak-tts" data-text="${esc(q.englishPrompt)}">🔊 ${esc(q.englishPrompt)}</button>
        ` : ""}
        <div style="display:flex;flex-direction:column;gap:10px;">
          ${q.options.map((opt) => `
            <button class="choice-card ${state.placementSelected === opt.id ? "selected" : ""} ${opt.englishText ? "ltr" : ""}" data-action="pick-placement" data-opt="${opt.id}">
              ${esc(opt.englishText || contentText(opt.translationKey, L))}
            </button>
          `).join("")}
        </div>
      </div>
      <button class="tactile-btn" data-action="next-placement" ${!state.placementSelected ? "disabled" : ""}>${esc(uiText("continue_btn", L))}</button>
    </div>
  `;
}

function renderLessonOverlay() {
  const L = state.language;
  const lesson = findLesson(state.activeLessonId);
  if (!lesson) { state.overlay = null; return ""; }

  if (state.lessonCompletedStats) {
    const st = state.lessonCompletedStats;
    return `
      <div style="min-height:100dvh;display:flex;align-items:center;justify-content:center;padding:20px;">
        <div class="card" style="width:100%;max-width:460px;text-align:center;display:flex;flex-direction:column;gap:14px;">
          <div style="margin:0 auto;">${owlFaceSvg(96)}</div>
          <h2 style="margin:0;">${esc(uiText("lesson_complete_title", L))}</h2>
          <p style="margin:0;color:var(--text-muted);">${esc(uiText("lesson_complete_sub", L))}</p>
          <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
            <div class="card"><strong>${esc(uiText("accuracy_label", L))}</strong><div class="ltr" style="font-size:1.4rem;color:var(--green);font-weight:900;">${st.accuracy}%</div></div>
            <div class="card"><strong>${esc(uiText("earned_xp_label", L))}</strong><div class="ltr" style="font-size:1.4rem;color:var(--blue-primary);font-weight:900;">+${st.xp}</div></div>
          </div>
          <button class="tactile-btn" data-action="claim-lesson">${esc(uiText("claim_xp_btn", L))}</button>
        </div>
      </div>
    `;
  }

  const ex = lesson.exercises[state.lessonIdx];
  let exHtml = "";
  if (ex.type === "PICTURE_CHOICE") {
    exHtml = `
      <div class="ltr" style="display:flex;align-items:center;justify-content:center;gap:10px;font-size:1.4rem;font-weight:800;">
        <span>${esc(ex.englishTarget)}</span>
        <button class="icon-btn" data-action="speak-tts" data-text="${esc(ex.englishTarget)}">🔊</button>
      </div>
      <div class="choice-grid">
        ${ex.options.map((o) => `
          <button class="choice-card ${state.lessonChoice === o.id ? "selected" : ""}" data-action="lesson-pick" data-val="${esc(o.id)}">
            ${pictureVocabSvg(o.visual)}
            <span>${esc(contentText(o.labelKey, L))}</span>
          </button>
        `).join("")}
      </div>
    `;
  } else if (ex.type === "MEANING") {
    const promptTxt = ex.askEnglishToNative ? ex.englishTarget : contentText(ex.englishTarget, L);
    const opts = ex.askEnglishToNative
      ? ex.optionsKeys.map((k) => ({ val: k, label: contentText(k, L), ltr: false }))
      : ex.englishOptions.map((o) => ({ val: o, label: o, ltr: true }));
    exHtml = `
      <div style="text-align:center;font-size:1.35rem;font-weight:800;" class="${ex.askEnglishToNative ? "ltr" : ""}">
        ${esc(promptTxt)}
        ${ex.askEnglishToNative ? `<button class="icon-btn" data-action="speak-tts" data-text="${esc(ex.englishTarget)}" style="margin-inline-start:8px;">🔊</button>` : ""}
      </div>
      <div style="display:flex;flex-direction:column;gap:10px;">
        ${opts.map((o) => `
          <button class="choice-card ${state.lessonChoice === o.val ? "selected" : ""} ${o.ltr ? "ltr" : ""}" data-action="lesson-pick" data-val="${esc(o.val)}">${esc(o.label)}</button>
        `).join("")}
      </div>
    `;
  } else if (ex.type === "LISTENING") {
    exHtml = `
      <div style="display:flex;gap:8px;justify-content:center;">
        <button class="pill" data-action="speak-tts" data-text="${esc(ex.englishTarget)}">🔊 ${esc(uiText("tap_listen", L))}</button>
        <button class="pill" data-action="speak-tts" data-slow="1" data-text="${esc(ex.englishTarget)}">🐢 ${esc(uiText("tap_slow", L))}</button>
      </div>
      <div class="card ltr" style="text-align:center;font-size:1.15rem;font-weight:700;">
        ${esc(ex.sentencePrefix)} <span style="border-bottom:2px solid var(--blue-primary);padding:0 10px;">${esc(state.lessonChoice || "____")}</span> ${esc(ex.sentenceSuffix)}
      </div>
      <div class="choice-grid">
        ${ex.wordChoices.map((w) => `
          <button class="choice-card ltr ${state.lessonChoice === w ? "selected" : ""}" data-action="lesson-pick" data-val="${esc(w)}">${esc(w)}</button>
        `).join("")}
      </div>
    `;
  } else if (ex.type === "SPELLING" || ex.type === "SENTENCE_BUILDING") {
    const bank = getTileBankForExercise(ex);
    const built = ex.type === "SPELLING"
      ? state.lessonTiles.map((idx) => bank[idx]).join("")
      : state.lessonTiles.map((idx) => bank[idx]).join(" ");
    exHtml = `
      <div style="text-align:center;font-weight:800;font-size:1.1rem;">${esc(contentText(ex.meaningKey, L))}</div>
      <div class="card ltr" style="min-height:56px;display:flex;align-items:center;justify-content:center;font-size:1.25rem;font-weight:800;">
        ${esc(built || (ex.type === "SPELLING" ? ex.hint : "..."))}
      </div>
      <div class="tile-bank ltr">
        ${bank.map((t, idx) => `
          <button class="tile-chip ${state.lessonTiles.includes(idx) ? "used" : ""}" data-action="lesson-add-tile" data-idx="${idx}">${esc(t)}</button>
        `).join("")}
      </div>
      <button class="pill" data-action="lesson-clear-tiles" style="align-self:center;">✕ ${esc(uiText("clear_btn", L))}</button>
    `;
  } else if (ex.type === "SPEAKING") {
    exHtml = `
      <div class="card" style="text-align:center;background:var(--surface-variant);">
        <div class="ltr" style="font-size:1.3rem;font-weight:800;color:var(--blue-primary);">${esc(ex.englishTarget)}</div>
        <div class="ltr" style="font-size:0.85rem;color:var(--text-muted);">${esc(ex.phoneticGuide)}</div>
        <div style="margin-top:4px;font-weight:700;">${esc(contentText(ex.meaningKey, L))}</div>
        <div style="display:flex;gap:8px;justify-content:center;margin-top:10px;">
          <button class="pill" data-action="speak-tts" data-text="${esc(ex.englishTarget)}">🔊 ${esc(uiText("tap_listen", L))}</button>
          <button class="pill" data-action="speak-tts" data-slow="1" data-text="${esc(ex.englishTarget)}">🐢 ${esc(uiText("tap_slow", L))}</button>
        </div>
      </div>
      <button class="tactile-btn ${state.isRecording ? "red" : ""}" data-action="lesson-speaking-rec" ${state.speakingBusy ? "disabled" : ""}>
        ${state.speakingBusy ? esc(uiText("analyzing_audio", L)) : state.isRecording ? esc(uiText("stop_record_btn", L)) : `🎙️ ${esc(uiText("record_btn", L))}`}
      </button>
      ${state.speakingResult ? `
        <div class="card">
          <strong class="ltr">${state.speakingResult.score}/100</strong> — ${esc(state.speakingResult.advice)}
        </div>
      ` : ""}
      ${state.speakingError ? `<div class="badge banned">${esc(state.speakingError)}</div>` : ""}
    `;
  }

  const canCheck = ex.type === "SPEAKING"
    ? Boolean(state.speakingResult)
    : ex.type === "SPELLING" || ex.type === "SENTENCE_BUILDING"
      ? state.lessonTiles.length > 0
      : Boolean(state.lessonChoice);

  return `
    <div style="min-height:100dvh;max-width:560px;margin:0 auto;padding:18px 16px;display:flex;flex-direction:column;gap:14px;">
      <div style="display:flex;align-items:center;gap:10px;">
        <button class="icon-btn" data-action="close-overlay">✕</button>
        <div class="progress-track"><div class="progress-fill" style="width:${((state.lessonIdx + 1) / lesson.exercises.length) * 100}%"></div></div>
      </div>
      <h2 style="margin:0;">${esc(uiText(ex.promptKey, L))}</h2>
      <div style="flex:1;display:flex;flex-direction:column;gap:14px;">${exHtml}</div>

      ${state.lessonChecked ? `
        <div class="card" style="background:${state.lessonIsCorrect ? "var(--green-container)" : "var(--red-container)"};border-color:${state.lessonIsCorrect ? "var(--green)" : "var(--red)"};">
          <strong>${esc(uiText(state.lessonIsCorrect ? "correct_title" : "incorrect_title", L))}</strong>
          ${!state.lessonIsCorrect ? `<div class="ltr" style="margin-top:4px;font-weight:700;">${esc(getCorrectDisplay(ex, L))}</div>` : ""}
        </div>
        <button class="tactile-btn ${state.lessonIsCorrect ? "green" : "red"}" data-action="lesson-next">${esc(uiText("continue_btn", L))}</button>
      ` : `
        <button class="tactile-btn" data-action="lesson-check" ${!canCheck ? "disabled" : ""}>${esc(uiText("check_answer", L))}</button>
      `}
    </div>
  `;
}

function getTileBankForExercise(ex) {
  if (ex.type === "SPELLING") {
    return ex.englishTarget.split("").sort();
  }
  if (ex.type === "SENTENCE_BUILDING") {
    return [...ex.englishTarget.split(" "), ...(ex.distractorWords || [])].sort();
  }
  return [];
}

function getCorrectDisplay(ex, L) {
  if (ex.type === "PICTURE_CHOICE") return ex.englishTarget;
  if (ex.type === "MEANING") return ex.askEnglishToNative ? contentText(ex.correctOptionKey, L) : ex.correctEnglishOption;
  if (ex.type === "LISTENING") return ex.correctWord;
  return ex.englishTarget;
}

function renderStreakOverlay() {
  const L = state.language;
  const days = Number(state.profile?.streakDays || 1);
  return `
    <div style="min-height:100dvh;display:flex;align-items:center;justify-content:center;padding:20px;">
      <div class="card" style="width:100%;max-width:440px;text-align:center;display:flex;flex-direction:column;gap:14px;">
        <div style="font-size:4rem;">🔥</div>
        <div class="ltr" style="font-size:3rem;font-weight:900;color:var(--gold);">${days}</div>
        <h2 style="margin:0;">${esc(uiText("streak_day_celebration", L))}</h2>
        <p style="margin:0;color:var(--text-muted);">${esc(uiText("streak_banner_title", L))} — ${esc(uiText("streak_banner_desc", L))}</p>
        <button class="tactile-btn gold" data-action="close-overlay">${esc(uiText("continue_btn", L))}</button>
      </div>
    </div>
  `;
}

function renderChatOverlay() {
  const L = state.language;
  const uid = state.authUser?.uid || "";
  const peerUid = state.activeChatPeerUid;
  const peer = state.leaderboard.find((e) => e.userId === peerUid) || { userId: peerUid, displayName: "Learner" };
  const isFriend = state.friendships.some((f) => f.pairId === pairId(uid, peerUid) && f.status === "accepted");

  return `
    <div class="chat-room">
      <div class="top-header" style="position:static;flex-shrink:0;">
        <div style="display:flex;align-items:center;gap:10px;width:100%;max-width:760px;margin:0 auto;">
          <button class="icon-btn" data-action="close-overlay" aria-label="Back">→</button>
          ${renderAvatarHtml(peer, 42)}
          <div style="min-width:0;flex:1;">
            <strong style="display:block;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${esc(peer.displayName)}</strong>
            <div style="font-size:0.78rem;color:var(--text-muted);">${peer.online ? esc(uiText("status_online", L)) : esc(uiText("status_offline", L))}</div>
          </div>
        </div>
      </div>

      <div id="chat-scroll-box" class="chat-messages">
        ${state.chatMessages.length === 0 ? `<div class="card" style="text-align:center;margin:auto 0;">${esc(uiText("start_chat_hint", L))}</div>` :
          state.chatMessages.map((m) => {
            const mine = m.senderId === uid;
            const trObj = state.msgTranslations[m.id];
            const trText = typeof trObj === "string" ? trObj : trObj?.text;
            const trDir = typeof trObj === "object" && trObj?.dir ? trObj.dir : "auto";
            const ticks = mine ? (m.status === "SEEN" ? '<span class="ticks seen">✓✓</span>' : m.status === "DELIVERED" ? '✓✓' : '✓') : "";
            return `
              <div class="bubble ${mine ? "mine" : "peer"}">
                <div dir="auto" style="unicode-bidi:plaintext;">${esc(m.text)}</div>
                <div style="display:flex;justify-content:space-between;align-items:center;gap:10px;font-size:0.75rem;opacity:0.85;">
                  <span>${ticks}</span>
                  <button data-action="translate-msg" data-id="${esc(m.id)}" data-text="${esc(m.text)}" style="background:none;border:none;color:inherit;cursor:pointer;text-decoration:underline;font-size:0.75rem;padding:2px 0;">🌐 ${esc(uiText("translate_msg_btn", L))}</button>
                </div>
                ${trText ? `<div class="bubble-trans" dir="${trDir}">${esc(trText)}</div>` : ""}
              </div>
            `;
          }).join("")}
      </div>

      <div class="chat-composer">
        ${!isFriend ? `<div style="text-align:center;color:var(--red);font-weight:700;">${esc(uiText("chat_locked_not_friend", L))}</div>` : `
          <div style="display:flex;gap:8px;align-items:flex-end;">
            <textarea id="chat-msg-input" class="text-input chat-textarea" rows="1" placeholder="${esc(uiText("chat_type_hint", L))}">${esc(state.chatDraft || "")}</textarea>
            <button class="icon-btn" data-action="send-chat-msg" aria-label="Send" style="background:var(--blue-primary);color:#fff;border:none;border-radius:50%;flex-shrink:0;">➤</button>
          </div>
        `}
      </div>
    </div>
  `;
}

function renderPeerProfileModal() {
  const L = state.language;
  const uid = state.authUser?.uid || "";
  const peerUid = state.selectedPeerUid;
  const peer = state.leaderboard.find((e) => e.userId === peerUid);
  if (!peer) return "";
  const pid = pairId(uid, peerUid);
  const f = state.friendships.find((x) => x.pairId === pid);

  return `
    <div class="modal-backdrop" data-backdrop-close="1">
      <div class="modal-sheet" style="text-align:center;">
        <div style="display:flex;justify-content:flex-end;">
          <button class="icon-btn" data-action="close-modals" aria-label="Close">✕</button>
        </div>
        <div style="margin:0 auto;">${renderAvatarHtml(peer, 82)}</div>
        <h2 style="margin:0;">${esc(peer.displayName)}</h2>
        <div class="ltr" style="color:var(--blue-primary);font-weight:800;">${esc(peer.currentLevel || "A1")} • ${Number(peer.xp || 0)} XP • 🔥 ${Number(peer.streakDays || 0)}</div>
        ${state.socialError ? `<div class="badge banned" style="padding:8px;border-radius:10px;justify-content:center;">${esc(state.socialError)}</div>` : ""}
        ${peerUid !== uid ? `
          ${!f ? `<button class="tactile-btn" data-action="send-friend" data-uid="${esc(peerUid)}">${esc(uiText("add_friend_btn", L))}</button>` : ""}
          ${f?.status === "pending" && f.requesterId === uid ? `<button class="tactile-btn outline" data-action="remove-friend" data-pid="${esc(pid)}">${esc(uiText("cancel_request_btn", L))}</button>` : ""}
          ${f?.status === "pending" && f.recipientId === uid ? `
            <button class="tactile-btn green" data-action="accept-friend" data-pid="${esc(pid)}">${esc(uiText("accept_friend_btn", L))}</button>
            <button class="tactile-btn red" data-action="remove-friend" data-pid="${esc(pid)}">${esc(uiText("reject_friend_btn", L))}</button>
          ` : ""}
          ${f?.status === "accepted" ? `
            <button class="tactile-btn" data-action="open-chat" data-uid="${esc(peerUid)}">💬 ${esc(uiText("send_message_btn", L))}</button>
            <button class="tactile-btn outline" data-action="remove-friend" data-pid="${esc(pid)}">${esc(uiText("unfriend_btn", L))}</button>
          ` : ""}
        ` : ""}
      </div>
    </div>
  `;
}

function renderGuidebookModal() {
  const L = state.language;
  return `
    <div class="modal-backdrop" data-backdrop-close="1">
      <div class="modal-sheet">
        <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;">
          <h2 style="margin:0;">${esc(uiText("guidebook_title", L))}</h2>
          <button class="icon-btn" data-action="close-modals" aria-label="Close">✕</button>
        </div>
        <p style="margin:0;color:var(--text-muted);">${esc(uiText("guidebook_desc", L))}</p>
        ${GUIDEBOOK_PHRASES.map((g) => `
          <button class="choice-card" data-action="speak-tts" data-text="${esc(g.eng)}" style="flex-direction:row;justify-content:space-between;">
            <div style="text-align:start;">
              <div class="ltr" style="font-weight:800;color:var(--blue-primary);">${esc(g.eng)}</div>
              <div style="font-size:0.88rem;">${esc(contentText(g.key, L))}</div>
            </div>
            <span>🔊</span>
          </button>
        `).join("")}
      </div>
    </div>
  `;
}

function renderChestModal() {
  const L = state.language;
  return `
    <div class="modal-backdrop" data-backdrop-close="1">
      <div class="modal-sheet" style="text-align:center;">
        <div style="font-size:3.5rem;">🎁</div>
        <h2 style="margin:0;">${esc(uiText("chest_title", L))}</h2>
        <p style="margin:0;color:var(--text-muted);">${esc(uiText("chest_desc", L))}</p>
        <button class="tactile-btn" data-action="close-modals">${esc(uiText("continue_btn", L))}</button>
      </div>
    </div>
  `;
}

function renderAvatarHtml(entry, size = 48) {
  const initials = String(entry?.displayName || "L").trim().slice(0, 1).toUpperCase();
  const img = entry?.photoBase64
    ? `<img src="data:image/jpeg;base64,${esc(entry.photoBase64)}" alt="${esc(entry.displayName)}" />`
    : `<span>${esc(initials)}</span>`;
  return `
    <div class="avatar" style="width:${size}px;height:${size}px;font-size:${Math.round(size * 0.42)}px;">
      ${img}
      ${entry?.online ? `<span class="online-dot"></span>` : ""}
    </div>
  `;
}

// --- Event Delegation ---
document.addEventListener("input", (e) => {
  if (e.target.id === "custom-speaking-input") {
    state.customPhrase = e.target.value;
  } else if (e.target.id === "chat-msg-input") {
    state.chatDraft = e.target.value;
    autoResizeChatInput(e.target);
  } else if (e.target.id === "vip-text-input") {
    state.vipDraft = e.target.value;
    autoResizeChatInput(e.target);
  } else if (e.target.id === "admin-search-input") {
    state.adminSearch = e.target.value;
    const pos = e.target.selectionStart;
    render();
    const el = document.getElementById("admin-search-input");
    if (el) { el.focus(); el.setSelectionRange(pos, pos); }
  }
});

document.addEventListener("change", (e) => {
  if (e.target.id === "profile-photo-input" && e.target.files?.[0]) {
    handlePhotoUpload(e.target.files[0]);
  }
});

document.addEventListener("keydown", async (e) => {
  if (e.key === "Enter" && !e.shiftKey && e.target.id === "vip-text-input") {
    e.preventDefault();
    const val = e.target.value.trim();
    if (val && !state.vipBusy) {
      state.vipDraft = "";
      e.target.value = "";
      autoResizeChatInput(e.target);
      await runVipInteraction(null, val);
    }
  } else if (e.key === "Enter" && !e.shiftKey && e.target.id === "chat-msg-input") {
    e.preventDefault();
    const val = e.target.value.trim();
    if (val && state.activeChatPeerUid) {
      state.chatDraft = "";
      e.target.value = "";
      autoResizeChatInput(e.target);
      await sendChatMessage(state.activeChatPeerUid, val);
    }
  }
});

document.addEventListener("click", async (e) => {
  if (e.target?.dataset?.backdropClose === "1") {
    state.showFirebaseModal = false;
    state.guidebookOpen = false;
    state.chestOpen = false;
    state.selectedPeerUid = null;
    render();
    return;
  }
  const el = e.target.closest("[data-action]");
  if (!el) return;
  const act = el.dataset.action;
  ensureAudioCtx();

  if (act === "set-lang") {
    hapticTap();
    state.language = el.dataset.lang;
    localStorage.setItem("fp_lang", state.language);
    render();
  } else if (act === "go-onboarding") {
    hapticTap(true);
    state.screen = "onboarding";
    state.onboardingStep = 0;
    render();
  } else if (act === "go-auth") {
    hapticTap(true);
    state.screen = "auth";
    render();
  } else if (act === "onb-back") {
    hapticTap();
    if (state.onboardingStep > 0) state.onboardingStep -= 1;
    else state.screen = "splash";
    render();
  } else if (act === "onb-lang") {
    hapticTap();
    state.language = el.dataset.lang;
    localStorage.setItem("fp_lang", state.language);
    render();
  } else if (act === "onb-next") {
    hapticTap(true);
    state.onboardingStep = Math.min(3, state.onboardingStep + 1);
    render();
  } else if (act === "open-fb-modal") {
    if (!isFirebaseWebConfigured(state.firebaseConfig)) {
      state.showFirebaseModal = true;
      render();
    }
  } else if (act === "save-fb-config") {
    const apiKey = document.getElementById("fb-api-key")?.value || "";
    const appId = document.getElementById("fb-app-id")?.value || "";
    state.firebaseConfig = saveFirebaseWebConfig(apiKey, appId);
    state.showFirebaseModal = false;
    state.firebaseStatusMsg = "";
    await initFirebaseIfConfigured();
    render();
  } else if (act === "google-signin") {
    hapticTap(true);
    await handleGoogleSignIn(el);
  } else if (act === "signout") {
    hapticTap(true);
    if (fbAuth) await signOut(fbAuth);
    state.screen = "auth";
    render();
  } else if (act === "switch-tab") {
    hapticTap();
    state.tab = el.dataset.tab;
    state.socialError = "";
    state.socialNotice = "";
    render();
  } else if (act === "toggle-theme") {
    hapticTap();
    const cur = document.documentElement.getAttribute("data-theme") === "dark" ? "dark" : "light";
    await savePreferences(state.language, cur === "dark" ? "light" : "dark");
  } else if (act === "select-level") {
    hapticTap();
    state.selectedLevel = el.dataset.level;
    render();
  } else if (act === "open-guidebook") {
    hapticTap();
    state.guidebookOpen = true;
    render();
  } else if (act === "open-chest") {
    hapticTap(true);
    playSuccessChime();
    state.chestOpen = true;
    render();
  } else if (act === "open-streak") {
    hapticTap();
    state.overlay = "streak";
    render();
  } else if (act === "close-modals") {
    state.showFirebaseModal = false;
    state.guidebookOpen = false;
    state.chestOpen = false;
    state.selectedPeerUid = null;
    render();
  } else if (act === "close-overlay") {
    if ("speechSynthesis" in window) { try { window.speechSynthesis.cancel(); } catch {} }
    if (chatMsgUnsub) { chatMsgUnsub(); chatMsgUnsub = null; }
    state.overlay = null;
    state.activeChatPeerUid = null;
    state.lessonCompletedStats = null;
    state.placementDoneLevel = null;
    render();
  } else if (act === "speak-tts") {
    hapticTap();
    speakEnglish(el.dataset.text, el.dataset.slow === "1", el.dataset.woman === "1");
  } else if (act === "play-phonics") {
    hapticTap();
    state.practicedPhonics.add(el.dataset.id);
    localStorage.setItem("fp_phonics", JSON.stringify([...state.practicedPhonics]));
    speakEnglish(el.dataset.word);
    render();
  } else if (act === "start-placement") {
    hapticTap(true);
    state.overlay = "placement";
    state.placementIdx = 0;
    state.placementSelected = null;
    state.placementCorrectCount = 0;
    state.placementDoneLevel = null;
    autoSpeakPlacement(PLACEMENT_QUESTIONS[0]);
    render();
  } else if (act === "pick-placement") {
    hapticTap();
    playTone(740, 35, "sine", 0, 0.05);
    state.placementSelected = el.dataset.opt;
    const q = PLACEMENT_QUESTIONS[state.placementIdx];
    const picked = q?.options?.find((o) => o.id === el.dataset.opt);
    if (picked?.englishText) speakEnglish(picked.englishText);
    render();
  } else if (act === "next-placement") {
    hapticTap(true);
    const q = PLACEMENT_QUESTIONS[state.placementIdx];
    if (state.placementSelected === q.correctOptionId) state.placementCorrectCount += 1;
    if (state.placementIdx + 1 < PLACEMENT_QUESTIONS.length) {
      state.placementIdx += 1;
      state.placementSelected = null;
      autoSpeakPlacement(PLACEMENT_QUESTIONS[state.placementIdx]);
    } else {
      const lvl = evaluatePlacementLevel(state.placementCorrectCount);
      state.placementDoneLevel = lvl;
      playLessonCompleteFanfare();
      hapticCelebrate();
      await savePlacementResult(lvl, 20);
    }
    render();
  } else if (act === "finish-placement") {
    state.overlay = null;
    state.placementDoneLevel = null;
    render();
  } else if (act === "start-lesson") {
    hapticTap(true);
    state.overlay = "lesson";
    state.activeLessonId = el.dataset.lesson;
    state.lessonIdx = 0;
    state.lessonCorrect = 0;
    state.lessonChecked = false;
    state.lessonIsCorrect = false;
    state.lessonChoice = null;
    state.lessonTiles = [];
    state.lessonCompletedStats = null;
    state.speakingResult = null;
    state.speakingError = "";
    const lesson = findLesson(state.activeLessonId);
    autoSpeakExercise(lesson?.exercises?.[0]);
    render();
  } else if (act === "lesson-pick") {
    if (state.lessonChecked) return;
    hapticTap();
    playTone(740, 35, "sine", 0, 0.05);
    state.lessonChoice = el.dataset.val;
    const lesson = findLesson(state.activeLessonId);
    const ex = lesson?.exercises?.[state.lessonIdx];
    if (ex?.type === "MEANING" && !ex.askEnglishToNative) {
      speakEnglish(el.dataset.val);
    }
    render();
  } else if (act === "lesson-add-tile") {
    if (state.lessonChecked) return;
    hapticTap();
    playTone(700, 30, "sine", 0, 0.045);
    const idx = Number(el.dataset.idx);
    if (!state.lessonTiles.includes(idx)) state.lessonTiles.push(idx);
    render();
  } else if (act === "lesson-clear-tiles") {
    if (state.lessonChecked) return;
    hapticTap();
    state.lessonTiles = [];
    render();
  } else if (act === "lesson-speaking-rec") {
    const lesson = findLesson(state.activeLessonId);
    const ex = lesson?.exercises[state.lessonIdx];
    if (!ex) return;
    await toggleMicRecording(async (audio) => {
      state.speakingBusy = true;
      state.speakingError = "";
      render();
      try {
        state.speakingResult = await analyzeSpeechWithAi(ex.englishTarget, audio, state.language);
        if (state.speakingResult.score >= 55) {
          playSuccessChime();
          hapticSuccess();
        } else {
          playErrorBuzz();
          hapticError();
        }
      } catch (err) {
        state.speakingError = err?.message || "Speech analysis unavailable.";
        playErrorBuzz();
        hapticError();
      } finally {
        state.speakingBusy = false;
        render();
      }
    });
  } else if (act === "lesson-check") {
    const lesson = findLesson(state.activeLessonId);
    const ex = lesson?.exercises[state.lessonIdx];
    if (!ex) return;
    let ok = false;
    if (ex.type === "PICTURE_CHOICE") ok = state.lessonChoice === ex.correctOptionId;
    else if (ex.type === "MEANING") {
      ok = ex.askEnglishToNative
        ? state.lessonChoice === ex.correctOptionKey
        : state.lessonChoice === ex.correctEnglishOption;
    } else if (ex.type === "LISTENING") ok = state.lessonChoice === ex.correctWord;
    else if (ex.type === "SPELLING") {
      const bank = getTileBankForExercise(ex);
      ok = state.lessonTiles.map((i) => bank[i]).join("") === ex.englishTarget;
    } else if (ex.type === "SENTENCE_BUILDING") {
      const bank = getTileBankForExercise(ex);
      ok = state.lessonTiles.map((i) => bank[i]).join(" ") === ex.englishTarget;
    } else if (ex.type === "SPEAKING") {
      ok = Number(state.speakingResult?.score || 0) >= 55;
    }
    state.lessonChecked = true;
    state.lessonIsCorrect = ok;
    if (ok) {
      state.lessonCorrect += 1;
      playSuccessChime();
      hapticSuccess();
    } else {
      playErrorBuzz();
      hapticError();
    }
    if ((ex.type === "SPELLING" || ex.type === "SENTENCE_BUILDING") && ex.englishTarget) {
      setTimeout(() => speakEnglish(ex.englishTarget), 360);
    }
    render();
  } else if (act === "lesson-next") {
    const lesson = findLesson(state.activeLessonId);
    if (!lesson) return;
    if (state.lessonIdx + 1 < lesson.exercises.length) {
      state.lessonIdx += 1;
      state.lessonChecked = false;
      state.lessonIsCorrect = false;
      state.lessonChoice = null;
      state.lessonTiles = [];
      state.speakingResult = null;
      state.speakingError = "";
      autoSpeakExercise(lesson.exercises[state.lessonIdx]);
    } else {
      const acc = Math.round((state.lessonCorrect / lesson.exercises.length) * 100);
      await completeLessonInFirestore(lesson, acc);
      state.lessonCompletedStats = { accuracy: acc, xp: lesson.xpReward };
      playLessonCompleteFanfare();
      hapticCelebrate();
    }
    render();
  } else if (act === "claim-lesson") {
    hapticTap(true);
    state.overlay = null;
    state.lessonCompletedStats = null;
    render();
  } else if (act === "pick-speaking-card") {
    hapticTap();
    state.speakingIdx = Number(el.dataset.idx);
    state.speakingResult = null;
    state.speakingError = "";
    const card = SPEAKING_CARDS[state.speakingIdx % SPEAKING_CARDS.length];
    if (card?.englishText) speakEnglish(card.englishText);
    render();
  } else if (act === "toggle-speaking-rec") {
    const card = SPEAKING_CARDS[state.speakingIdx % SPEAKING_CARDS.length];
    const target = state.customPhrase.trim() || card.englishText;
    await toggleMicRecording(async (audio) => {
      state.speakingBusy = true;
      state.speakingError = "";
      render();
      try {
        const res = await analyzeSpeechWithAi(target, audio, state.language);
        state.speakingResult = res;
        if (res.score >= 70) {
          playSuccessChime();
          hapticSuccess();
        } else {
          playErrorBuzz();
          hapticError();
        }
        if (state.authUser?.uid && fbDb) {
          addDoc(collection(fbDb, "users", state.authUser.uid, "speakingAttempts"), {
            promptText: target.slice(0, 240),
            score: Math.round(res.score),
            mispronouncedSounds: res.mispronouncedSounds.slice(0, 12),
            advice: res.advice.slice(0, 600),
            language: state.language,
            createdAt: serverTimestamp()
          }).catch(() => {});
        }
      } catch (err) {
        state.speakingError = err?.message || "Speech analysis unavailable.";
        playErrorBuzz();
        hapticError();
      } finally {
        state.speakingBusy = false;
        render();
      }
    });
  } else if (act === "submit-pro-request") {
    hapticTap(true);
    const note = document.getElementById("upgrade-note-input")?.value || "";
    await submitProUpgradeRequest(note);
  } else if (act === "toggle-vip-rec") {
    await toggleMicRecording(async (audio) => {
      await runVipInteraction(audio, null);
    });
  } else if (act === "send-vip-text") {
    const inp = document.getElementById("vip-text-input");
    const val = inp?.value.trim() || "";
    if (val && !state.vipBusy) {
      state.vipDraft = "";
      inp.value = "";
      autoResizeChatInput(inp);
      await runVipInteraction(null, val);
    }
  } else if (act === "social-subtab") {
    hapticTap();
    state.socialSubTab = el.dataset.sub;
    state.socialError = "";
    state.socialNotice = "";
    render();
  } else if (act === "open-peer") {
    hapticTap();
    state.socialError = "";
    state.socialNotice = "";
    state.selectedPeerUid = el.dataset.uid;
    render();
  } else if (act === "send-friend") {
    hapticTap(true);
    state.socialError = "";
    state.socialNotice = "";
    try {
      await sendFriendRequest(el.dataset.uid);
      playSuccessChime();
      hapticSuccess();
      state.socialNotice = uiText("request_sent_btn", state.language);
      state.selectedPeerUid = null;
    } catch (err) {
      playErrorBuzz();
      hapticError();
      state.socialError = err?.message || "Failed to send friend request.";
    }
    render();
  } else if (act === "accept-friend") {
    hapticTap(true);
    state.socialError = "";
    state.socialNotice = "";
    try {
      await acceptFriendRequest(el.dataset.pid);
      playSuccessChime();
      hapticSuccess();
      state.socialNotice = uiText("friends_badge", state.language);
      state.selectedPeerUid = null;
    } catch (err) {
      playErrorBuzz();
      hapticError();
      state.socialError = err?.message || "Failed to accept friend request.";
    }
    render();
  } else if (act === "remove-friend") {
    hapticTap();
    state.socialError = "";
    state.socialNotice = "";
    try {
      await removeFriendOrRequest(el.dataset.pid);
      state.selectedPeerUid = null;
    } catch (err) {
      playErrorBuzz();
      hapticError();
      state.socialError = err?.message || "Failed to update friend.";
    }
    render();
  } else if (act === "open-chat") {
    hapticTap();
    state.selectedPeerUid = null;
    openChatRoom(el.dataset.uid);
  } else if (act === "send-chat-msg") {
    const inp = document.getElementById("chat-msg-input");
    const val = inp?.value.trim() || "";
    if (val && state.activeChatPeerUid) {
      state.chatDraft = "";
      inp.value = "";
      autoResizeChatInput(inp);
      await sendChatMessage(state.activeChatPeerUid, val);
    }
  } else if (act === "translate-msg") {
    const msgId = el.dataset.id;
    const text = el.dataset.text;
    state.msgTranslations[msgId] = { text: uiText("translating_msg", state.language), dir: "rtl" };
    render();
    try {
      const hasArabicScript = /[\u0600-\u06FF]/.test(text);
      const hasLatinScript = /[A-Za-z]/.test(text);
      const target = hasArabicScript && !hasLatinScript
        ? "english"
        : (state.language === "arabic" ? "arabic" : "kurdish");
      const translatedText = await translateMessageWithAi(text, target, state.language);
      state.msgTranslations[msgId] = {
        text: translatedText,
        dir: target === "english" ? "ltr" : "rtl"
      };
    } catch (err) {
      state.msgTranslations[msgId] = { text: err?.message || "Translation unavailable.", dir: "auto" };
    }
    render();
  } else if (act === "toggle-haptics") {
    state.hapticsEnabled = !state.hapticsEnabled;
    localStorage.setItem("fp_haptics", String(state.hapticsEnabled));
    hapticTap(true);
    render();
  } else if (act === "toggle-sound") {
    state.soundFxEnabled = !state.soundFxEnabled;
    localStorage.setItem("fp_sound", String(state.soundFxEnabled));
    playTone(620, 80, "triangle", 0, 0.09);
    render();
  } else if (act === "pref-lang") {
    hapticTap();
    await savePreferences(el.dataset.lang, state.profile?.themeMode || state.theme);
  } else if (act === "pref-theme") {
    hapticTap();
    await savePreferences(state.language, el.dataset.theme);
  } else if (act === "admin-subtab") {
    state.adminSubTab = el.dataset.sub;
    render();
  } else if (act === "admin-filter") {
    state.adminFilter = el.dataset.filter;
    render();
  } else if (act === "admin-set-plan") {
    hapticTap(true);
    await adminSetPlan(el.dataset.uid, el.dataset.plan);
  } else if (act === "admin-set-ban") {
    hapticTap(true);
    await adminSetBan(el.dataset.uid, el.dataset.ban === "1");
  } else if (act === "admin-resolve-req") {
    hapticTap(true);
    await adminResolveRequest(el.dataset.id, el.dataset.uid, el.dataset.approve === "1");
  }
});

async function toggleMicRecording(onAudioReady) {
  hapticTap(true);
  if (!state.isRecording) {
    try {
      await micRecorder.start();
      state.isRecording = true;
      state.speakingError = "";
      render();
    } catch (err) {
      state.speakingError = err?.message || "Microphone permission denied.";
      render();
    }
  } else {
    state.isRecording = false;
    const audio = await micRecorder.stopAndGetBase64();
    if (!audio) {
      state.speakingError = uiText("recording_too_short", state.language);
      render();
      return;
    }
    await onAudioReady(audio);
  }
}

async function runVipInteraction(audio, text) {
  if (state.vipUsedToday >= VIP_DAILY_LIMIT_SEC) return;
  state.vipBusy = true;
  state.vipError = "";
  if (text) state.vipMessages.push({ isUser: true, text });
  render();
  try {
    const reply = await interactWithAriaAi(audio, text, state.language);
    if (!text && reply.heardTranscript) {
      state.vipMessages.push({ isUser: true, text: reply.heardTranscript });
    }
    state.vipMessages.push({ isUser: false, reply });
    state.vipLatestReply = reply;
    const speech = `${reply.hasMistake && reply.correctedEnglish ? reply.correctedEnglish + ". " : ""}${reply.teacherReplyEnglish || ""}`.trim();
    if (speech) speakEnglish(speech, false, true);
  } catch (err) {
    state.vipError = err?.message || "Teacher Aria unavailable.";
  } finally {
    state.vipBusy = false;
    render();
  }
}

// --- Boot ---
applyTheme();
initFirebaseIfConfigured().finally(() => render());
render();
