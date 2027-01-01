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
let refreshTimer = null;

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

  // Keep the login control responsive while Firebase modules initialize.
  loginBtn.disabled = false;
  loginBtn.onclick = () => setLoginError("Подключение к Firebase ещё не завершено. Проверьте соединение и дождитесь сообщения об ошибке загрузки.");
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
  const { getFirestore, collection, query, orderBy, limit, getDocs } = firestoreSdk;

  const app = initializeApp(firebaseConfig);
  auth = getAuth(app);
  db = getFirestore(app);

  try {
    await setPersistence(auth, browserLocalPersistence);
  } catch (error) {
    setLoginError(readableAuthError(error));
    loginBtn.disabled = false;
    return;
  }

  try {
    await getRedirectResult(auth);
    setLoginError("");
  } catch (error) {
    setLoginError(readableAuthError(error));
  }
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
    if (user) { await loadMetrics(); refreshTimer = setInterval(() => { if (currentUser) loadMetrics(); }, 30000); }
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
        setDashboardError("Вход через Google выполнен, но этому аккаунту ещё не выданы права администратора. Не выходите: после назначения прав нажмите «Обновить».");
        updated.textContent = "Ожидается назначение прав администратора.";
        return;
      }

      const eventsQuery = query(collection(db, "events"), orderBy("createdAt", "desc"), limit(5000));
      const snapshot = await getDocs(eventsQuery);
      const events = snapshot.docs.map(item => item.data());
      const uniqueUsers = new Set(events.map(event => event.uid).filter(Boolean));
      const cutoff = Date.now() - 7 * 24 * 60 * 60 * 1000;
      const activeUsers = new Set(events.filter(event => event.createdAt?.toMillis?.() >= cutoff).map(event => event.uid).filter(Boolean));
      const completedLessons = events.filter(event => event.eventType === "lesson_completed").length;
      for (const [id, value] of [
        ["users", uniqueUsers.size],
        ["active", activeUsers.size],
        ["devices", uniqueUsers.size],
        ["lessons", completedLessons]
      ]) document.getElementById(id).textContent = value.toLocaleString("ru-RU");
      const latest = events.slice(0, 8);
      const eventBox = document.querySelector("#events");
      eventBox.className = latest.length ? "" : "empty";
      eventBox.textContent = latest.length ? latest.map(event => {
        const label = event.eventType === "app_open" ? "Открытие приложения" : "Завершение урока";
        const when = event.createdAt?.toDate?.().toLocaleString("ru-RU") ?? "только что";
        return label + (event.lessonId ? " · " + event.lessonId : "") + " — " + when;
      }).join("\n") : "Пока нет событий. Включи анонимную статистику в приложении и открой его.";
      const activity = document.querySelector("#activity");
      const days = Array.from({length: 7}, (_, index) => {
        const date = new Date(Date.now() - (6 - index) * 86400000);
        return date.toLocaleDateString("ru-RU", {day:"2-digit", month:"2-digit"});
      });
      const counts = days.map((_, index) => {
        const dayStart = new Date(); dayStart.setHours(0,0,0,0); dayStart.setDate(dayStart.getDate() - (6-index));
        const dayEnd = new Date(dayStart.getTime() + 86400000);
        return events.filter(event => {
          const time = event.createdAt?.toMillis?.();
          return time >= dayStart.getTime() && time < dayEnd.getTime();
        }).length;
      });
      activity.className = "";
      activity.textContent = days.map((day,index) => day + "  " + "▰".repeat(Math.min(20, counts[index])) + " " + counts[index]).join("\n");
      updated.textContent = "Событий загружено: " + events.length.toLocaleString("ru-RU") + (events.length === 5000 ? " (последние 5 000; выборка ограничена)" : "") + ". Обновлено: " + new Date().toLocaleString("ru-RU");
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
