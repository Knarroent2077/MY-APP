// Firebase web configuration is intentionally injected after creating the Firebase project.
const firebaseConfig = window.ENGLISH_QUEST_FIREBASE_CONFIG;
const login = document.querySelector("#login"), dashboard = document.querySelector("#dashboard");
const loginBtn = document.querySelector("#loginBtn"), logoutBtn = document.querySelector("#logout");
const errorBox = document.querySelector("#loginError");
let auth, db, currentUser;
const show = (el, yes) => el.classList.toggle("hidden", !yes);
function setError(message){ errorBox.textContent = message || ""; }
async function setup(){
  if(!firebaseConfig){ setError("Сначала создайте Firebase-проект и добавьте веб-конфигурацию. Панель пока работает в режиме настройки."); loginBtn.disabled=true; return; }
  const {initializeApp}=await import("https://www.gstatic.com/firebasejs/11.1.0/firebase-app.js");
  const {getAuth,onAuthStateChanged,GoogleAuthProvider,signInWithPopup,signOut}=await import("https://www.gstatic.com/firebasejs/11.1.0/firebase-auth.js");
  const {getFirestore,doc,getDoc}=await import("https://www.gstatic.com/firebasejs/11.1.0/firebase-firestore.js");
  const app=initializeApp(firebaseConfig); auth=getAuth(app); db=getFirestore(app);
  loginBtn.onclick=async()=>{try{setError("");await signInWithPopup(auth,new GoogleAuthProvider());}catch(e){setError(e.message)}};
  logoutBtn.onclick=()=>signOut(auth);
  document.querySelector("#refresh").onclick=loadMetrics;
  onAuthStateChanged(auth,async user=>{
    currentUser=user;
    show(login,!user);show(dashboard,!!user);show(logoutBtn,!!user);
    if(user) await loadMetrics();
  });
  async function loadMetrics(){
    if(!currentUser)return;
    const token=await currentUser.getIdTokenResult(true);
    if(token.claims.admin!==true){setError("У этого аккаунта нет прав администратора.");await signOut(auth);return;}
    const snap=await getDoc(doc(db,"adminMetrics","overview"));
    if(!snap.exists()){document.querySelector("#updated").textContent="Firebase подключён. Ожидаются агрегированные метрики.";return;}
    const m=snap.data();
    for(const [id,value] of [["users",m.totalUsers],["active",m.activeUsers7d],["devices",m.activeDevices],["lessons",m.completedLessons]]) document.getElementById(id).textContent=Number(value??0).toLocaleString("ru-RU");
    document.querySelector("#updated").textContent="Обновлено: "+(m.updatedAt?.toDate?.().toLocaleString("ru-RU")??"недавно");
  }
}
setup().catch(e=>setError(e.message));