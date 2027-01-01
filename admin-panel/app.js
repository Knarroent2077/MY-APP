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
      const events = snapshot.docs.map(item => item.data()).filter(event => event && event.uid);
      const uniqueUsers = new Set(events.map(event => event.uid));
      const cutoff = Date.now() - 7 * 24 * 60 * 60 * 1000;
      const activeUsers = new Set(events.filter(event => event.createdAt?.toMillis?.() >= cutoff).map(event => event.uid));
      const opens = events.filter(event => event.eventType === "app_open").length;
      const completions = events.filter(event => event.eventType === "lesson_completed");
      const syncs = events.filter(event => event.eventType === "progress_sync");
      const recentSyncs = syncs.filter(event => event.createdAt?.toMillis?.() >= cutoff);
      const latestSyncByUid = new Map();
      for (const event of syncs) if (!latestSyncByUid.has(event.uid)) latestSyncByUid.set(event.uid, event);
      const completedLessons = [...latestSyncByUid.values()].reduce((sum,event) => sum + (Number.isInteger(event.completedCount) ? event.completedCount : 0), 0);
      for (const [id, value] of [["users",uniqueUsers.size],["active",activeUsers.size],["lessons",completedLessons],["syncs",syncs.length],["recentSyncs",recentSyncs.length]]) {
        document.getElementById(id).textContent = value.toLocaleString("ru-RU");
      }
      const latest = events.slice(0,10);
      const eventBox = document.querySelector("#events");
      eventBox.className = latest.length ? "feed" : "empty";
      eventBox.textContent = latest.length ? latest.map(event => {
        const label = event.eventType === "progress_sync" ? "Отправка статистики" : event.eventType === "app_open" ? "Открытие приложения" : event.eventType === "lesson_completed" ? "Завершение урока" : "Событие";
        const when = event.createdAt?.toDate?.().toLocaleString("ru-RU") ?? "только что";
        return label + (event.lessonId ? " · " + event.lessonId : "") + (Number.isInteger(event.completedCount) ? " · завершено уроков: " + event.completedCount : "") + " — " + when;
      }).join("\n") : "Пока нет отправок. В приложении открой Настройки, разреши анонимную статистику и нажми «Отправить статистику сейчас».";

      const dayStarts = Array.from({length:7},(_,i)=>{const d=new Date();d.setHours(0,0,0,0);d.setDate(d.getDate()-(6-i));return d;});
      const dayCounts = dayStarts.map(day=>events.filter(event=>{const time=event.createdAt?.toMillis?.();return time>=day.getTime()&&time<day.getTime()+86400000;}).length);
      const maxDay = Math.max(1,...dayCounts);
      const activity = document.querySelector("#activity");
      activity.className = "bars";
      activity.innerHTML = dayStarts.map((day,i)=>{
        const label=day.toLocaleDateString("ru-RU",{day:"2-digit",month:"2-digit"});
        const width=dayCounts[i]?Math.max(4,Math.round(dayCounts[i]/maxDay*100)):0;
        return '<div class="bar-row"><span>'+label+'</span><div class="bar-track"><i style="width:'+width+'%"></i></div><b>'+dayCounts[i]+'</b></div>';
      }).join("");

      const byLesson = new Map();
      for(const event of completions){const id=String(event.lessonId||"Урок без ID");byLesson.set(id,(byLesson.get(id)||0)+1);}
      const ranking=[...byLesson.entries()].sort((a,b)=>b[1]-a[1]).slice(0,10);
      const lessonBox=document.querySelector("#lessonStats");
      lessonBox.className=ranking.length?"ranking":"empty";
      lessonBox.textContent=ranking.length?ranking.map(([id,count],i)=>(i+1)+". "+id+" — "+count).join("\n"):"Пока нет завершённых уроков.";

      const average=uniqueUsers.size?(events.length/uniqueUsers.size).toFixed(1).replace(".",","):"0";
      const lastSync = syncs[0];
      const summary=document.querySelector("#summary");
      summary.className="summary-list";
      summary.textContent=["Всего событий: "+events.length.toLocaleString("ru-RU"),"Отправки статистики: "+syncs.length.toLocaleString("ru-RU"),"Отправки за 7 дней: "+recentSyncs.length.toLocaleString("ru-RU"),"Уроков по последней отправке каждого ID: "+completedLessons.toLocaleString("ru-RU"),"Активных ID за 7 дней: "+activeUsers.size.toLocaleString("ru-RU"),"Событий на один ID в среднем: "+average,"Последняя отправка: "+(lastSync ? (lastSync.completedCount ?? 0)+" завершённых уроков" : "ещё не было")].join("\n");
      updated.textContent="Событий загружено: "+events.length.toLocaleString("ru-RU")+(events.length===5000?" (последние 5 000; выборка ограничена)":"")+". Обновлено: "+new Date().toLocaleString("ru-RU");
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
