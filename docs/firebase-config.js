/**
 * Firebase Web & Shared Backend Configuration for FluentPath PWA (GitHub Pages / iPhone Safari).
 *
 * Connected to the exact same Firebase project and named Firestore database as the Android app:
 * - Project ID: gen-lang-client-0948692290
 * - Firestore Database ID: ai-studio-android-zimaneng-ba3ad46d-8626-433f-8dae-40d2b42359ee
 *
 * To enable Google Sign-In & live sync on your GitHub Pages domain:
 * 1. In Firebase Console -> Project Settings -> Your apps -> Add Web app (</>), copy `apiKey` & `appId` below
 *    (or paste them once in the in-app "Firebase Web Setup" modal).
 * 2. In Firebase Console -> Authentication -> Settings -> Authorized domains, add your GitHub Pages domain
 *    (e.g. `<username>.github.io`).
 */
export const ADMIN_EMAIL = "rayanitawfiq@gmail.com";
export const FIRESTORE_DATABASE_ID = "ai-studio-android-zimaneng-ba3ad46d-8626-433f-8dae-40d2b42359ee";

export const DEFAULT_FIREBASE_CONFIG = {
  apiKey: "AIzaSyA6_SMtZ9-6n00mrafN74NhhERc05lVYgU",
  authDomain: "gen-lang-client-0948692290.firebaseapp.com",
  projectId: "gen-lang-client-0948692290",
  storageBucket: "gen-lang-client-0948692290.firebasestorage.app",
  messagingSenderId: "427594830801",
  appId: "1:427594830801:web:c14a89435b0ad44f2686f0"
};

const STORAGE_KEY = "fluentpath_web_firebase_config_v1";

export function loadFirebaseWebConfig() {
  try {
    const saved = JSON.parse(localStorage.getItem(STORAGE_KEY) || "null");
    if (saved && saved.apiKey && saved.appId) {
      return {
        ...DEFAULT_FIREBASE_CONFIG,
        apiKey: String(saved.apiKey).trim(),
        appId: String(saved.appId).trim()
      };
    }
  } catch {
    // ignore storage errors
  }
  return { ...DEFAULT_FIREBASE_CONFIG };
}

export function saveFirebaseWebConfig(apiKey, appId) {
  const clean = {
    apiKey: String(apiKey || "").trim(),
    appId: String(appId || "").trim()
  };
  localStorage.setItem(STORAGE_KEY, JSON.stringify(clean));
  return { ...DEFAULT_FIREBASE_CONFIG, ...clean };
}

export function isFirebaseWebConfigured(cfg) {
  return Boolean(cfg && cfg.apiKey && cfg.appId && cfg.projectId);
}
