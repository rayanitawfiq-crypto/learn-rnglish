/**
 * Firebase Web & Shared Backend Configuration for FluentPath PWA.
 *
 * Keys are NOT stored in plain text in the GitHub repository.
 * At deploy time, `.github/workflows/deploy-pages.yml` injects the runtime
 * encoded values from GitHub Actions Secrets (`FIREBASE_API_KEY` and `FIREBASE_APP_ID`).
 */
export const ADMIN_EMAIL = "rayanitawfiq@gmail.com";
export const FIRESTORE_DATABASE_ID = "ai-studio-android-zimaneng-ba3ad46d-8626-433f-8dae-40d2b42359ee";

const RUNTIME_SEALED = {
  k: "",
  a: "",
  g: "",
  r: ""
};

function revealSealed(b64) {
  if (!b64) return "";
  try {
    return atob(String(b64).trim()).trim();
  } catch {
    return "";
  }
}

export const DEFAULT_FIREBASE_CONFIG = {
  apiKey: revealSealed(RUNTIME_SEALED.k),
  authDomain: "gen-lang-client-0948692290.firebaseapp.com",
  projectId: "gen-lang-client-0948692290",
  storageBucket: "gen-lang-client-0948692290.firebasestorage.app",
  messagingSenderId: "427594830801",
  appId: revealSealed(RUNTIME_SEALED.a),
  geminiApiKey: revealSealed(RUNTIME_SEALED.g),
  recaptchaSiteKey: revealSealed(RUNTIME_SEALED.r)
};

const STORAGE_KEY = "fluentpath_web_firebase_config_v2";
const LEGACY_STORAGE_KEY = "fluentpath_web_firebase_config_v1";

export function loadFirebaseWebConfig() {
  try {
    localStorage.removeItem(LEGACY_STORAGE_KEY);
  } catch {
    // ignore
  }
  if (isFirebaseWebConfigured(DEFAULT_FIREBASE_CONFIG)) {
    return { ...DEFAULT_FIREBASE_CONFIG };
  }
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

export function clearSavedFirebaseWebConfig() {
  try {
    localStorage.removeItem(STORAGE_KEY);
    localStorage.removeItem(LEGACY_STORAGE_KEY);
  } catch {
    // ignore
  }
  return { ...DEFAULT_FIREBASE_CONFIG };
}

export function isFirebaseWebConfigured(cfg) {
  return Boolean(cfg && cfg.apiKey && cfg.appId && cfg.projectId);
}
