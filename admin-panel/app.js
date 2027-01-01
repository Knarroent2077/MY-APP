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

async function setup() {
  if (!firebaseConfig) {
    setLoginError("Не найдена веб-конфигурация Firebase. Панель пока находится в режиме настройки.");
    loginBtn.disabled = true;
    return;
  }

  const [{ initializeApp }, authSdk, firestoreSdk] = await Promise.all([
    import("https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js"),
    import("https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js"),
    import("https://www.gstatic.com/firebasejs/11.1.0/firebase-firestore.js")
  ]);
  const { getAuth, onAuthStateChanged, GoogleAuthProvider, signInWithPopup, signOut } = authSdk;
  const { getFirestore, doc, getDoc } = firestoreSdk;

  const app = initializeApp(firebaseConfig);
  auth = getAuth(app);
  db = getFirestore(app);

  loginBtn.onclick = async () => {
    loginBtn.disabled = true;
    setLoginError("");
    try {
      await signInWithPopup(auth, new GoogleAuthProvider());
    } catch (error) {
      setLoginError(error?.message || "Не удалось выполнить вход через Google.");
    } finally {
      loginBtn.disabled = false;
    }
  };

  logoutBtn.onclick = async () => {
    try {
      await signOut(auth);
    } catch (error) {
      setDashboardError(error?.message || "Не удалось выйти из аккаунта.");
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
  });

  async function loadMetrics() {
    if (!currentUser) return;
    setDashboardError("");
    try {
      const token = await currentUser.getIdTokenResult(true);
      if (token.claims.admin !== true) {
        setLoginError("У этого аккаунта нет прав администратора. Проверьте назначение прав и войдите снова.");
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
      setDashboardError(error?.message || "Не удалось загрузить статистику. Проверьте подключение и права доступа.");
    }
  }
}

setup().catch(error => {
  setLoginError(error?.message || "Не удалось подключить Firebase.");
});
