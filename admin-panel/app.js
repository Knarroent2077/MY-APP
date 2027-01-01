// Firebase web configuration is public client configuration, never a service-account key.
const firebaseConfig = window.ENGLISH_QUEST_FIREBASE_CONFIG;
const login = document.querySelector("#login");
const dashboard = document.querySelector("#dashboard");
const loginBtn = document.querySelector("#loginBtn");
const logoutBtn = document.querySelector("#logout");
const errorBox = document.querySelector("#loginError");
const dashboardError = document.querySelector("#dashboardError");
const updated = document.querySelector("#updated");
let auth;
let db;
let currentUser;

const show = (element, visible) => element.classList.toggle("hidden", !visible);
const setLoginError = message => { errorBox.textContent = message || ""; };
const setDashboardError = message => { dashboardError.textContent = message || ""; };

function readableAuthError(error) {
  const code = error?.code || "";
  if (code.includes("missing-initial-state") || code.includes("web-storage-unsupported")) {
    return "Браузер не сохранил состояние входа Google. Откройте панель во внешнем Chrome, разрешите cookies и хранилище сайта, затем попробуйте снова.";
  }
  if (code.includes("popup-blocked")) {
    return "Браузер заблокировал вход Google. Попробуйте открыть панель во внешнем браузере.";
  }
  if (code.includes("unauthorized-domain")) {
    return "Домен панели не разрешён в Firebase Authentication → Settings → Authorized domains.";
  }
  return error?.message || "Не удалось выполнить вход. Проверьте подключение и настройки браузера.";
}

async function setup() {
  if (!firebaseConfig) {
    setLoginError("Не найдена веб-конфигурация Firebase. Панель пока находится в режиме настройки.");
    loginBtn.disabled = true;
    return;
  }

  loginBtn.disabled = true;
  setLoginError("Подключаем безопасный вход…");

  const [{ initializeApp }, authSdk, firestoreSdk] = await Promise.all([
    import("https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js"),
    import("https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js"),
    import("https://www.gstatic.com/firebasejs/11.1.0/firebase-firestore.js")
  ]);
  const {
    getAuth, onAuthStateChanged, GoogleAuthProvider,
    signInWithRedirect, getRedirectResult, signOut, setPersistence, browserLocalPersistence
  } = authSdk;
  const { getFirestore, doc, getDoc } = firestoreSdk;

  const app = initializeApp(firebaseConfig);
  auth = getAuth(app);
  db = getFirestore(app);

  // Prefer IndexedDB-backed local persistence instead of relying on
  // a short-lived sessionStorage redirect state in mobile/in-app browsers.
  try {
    await setPersistence(auth, browserLocalPersistence);
  } catch (error) {
    setLoginError(readableAuthError(error));
    loginBtn.disabled = false;
    return;
  }

  // Complete any pending Google redirect before enabling another sign-in.
  let redirectError = null;
  try {
    await getRedirectResult(auth);
  } catch (error) {
    redirectError = error;
    setLoginError(readableAuthError(error));
  }

  if (!redirectError) setLoginError("");
  loginBtn.disabled = false;

  loginBtn.onclick = async () => {
    loginBtn.disabled = true;
    setLoginError("Переходим к безопасному входу Google…");
    try {
      await signInWithRedirect(auth, new GoogleAuthProvider());
    } catch (error) {
      setLoginError(readableAuthError(error));
      loginBtn.disabled = false;
    }
  };

  logoutBtn.onclick = async () => {
    try {
      await signOut(auth);
    } catch (error) {
      setDashboardError(readableAuthError(error));
    }
  };

  document.querySelector("#refresh").onclick = loadMetrics;

  onAuthStateChanged(auth, async user => {
    currentUser = user;
    show(login, !user);
    show(dashboard, !!user);
    show(logoutBtn, !!user);
    setDashboardError("");
    if (user) await loadMetrics();
  }, error => {
    show(login, true);
    show(dashboard, false);
    show(logoutBtn, false);
    setLoginError(readableAuthError(error));
    loginBtn.disabled = false;
  });

  async function loadMetrics() {
    if (!currentUser) return;
    setDashboardError("");
    try {
      const token = await currentUser.getIdTokenResult(true);
      if (token.claims.admin !== true) {
        setLoginError("У этого аккаунта пока нет прав администратора. После назначения прав выйдите и войдите снова.");
        await signOut(auth);
        return;
      }

      const snapshot = await getDoc(doc(db, "adminMetrics", "overview"));
      if (!snapshot.exists()) {
        updated.textContent = "Firebase подключён. Ожидаются агрегированные метрики от защищённого сервера.";
        return;
      }

      const metrics = snapshot.data();
      for (const [id, value] of [
        ["users", metrics.totalUsers],
        ["active", metrics.activeUsers7d],
        ["devices", metrics.activeDevices],
        ["lessons", metrics.completedLessons]
      ]) {
        document.getElementById(id).textContent = Number(value ?? 0).toLocaleString("ru-RU");
      }
      updated.textContent = "Обновлено: " + (metrics.updatedAt?.toDate?.().toLocaleString("ru-RU") ?? "недавно");
    } catch (error) {
      setDashboardError(readableAuthError(error));
    }
  }
}

setup().catch(error => {
  show(login, true);
  show(dashboard, false);
  setLoginError(readableAuthError(error));
  loginBtn.disabled = false;
});
