package com.myapp.english

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

private val Ink = Color(0xFF20284A)
private val Purple = Color(0xFF7564E8)
private val Cream = Color(0xFFFFF9F0)
private val Mint = Color(0xFFBDF4DF)
private val Orange = Color(0xFFFFC875)

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { EnglishQuestApp() } }
}

@Composable
fun EnglishQuestApp() {
 val ctx = LocalContext.current
 val prefs = remember { ctx.getSharedPreferences("english_quest", 0) }
 var tab by remember { mutableIntStateOf(0) }
 var xp by remember { mutableIntStateOf(prefs.getInt("xp", 0)) }
 var done by remember { mutableIntStateOf(prefs.getInt("done", 0)) }
 var name by remember { mutableStateOf(prefs.getString("name", "Ученик") ?: "Ученик") }
 var lesson by remember { mutableIntStateOf(-1) }
 var choice by remember { mutableIntStateOf(-1) }
 var checked by remember { mutableStateOf(false) }
 MaterialTheme(colorScheme = lightColorScheme(primary = Purple, background = Cream, surface = Color.White)) {
  Surface(Modifier.fillMaxSize(), color = Cream) {
   Column(Modifier.fillMaxSize()) {
    if (lesson >= 0) LessonPage(lesson, choice, checked, { choice = it; checked = false }, {
     if (!checked) { checked = true; if (choice == correctAnswers[lesson]) { xp += 10; done++; prefs.edit().putInt("xp", xp).putInt("done", done).apply() } }
     else { lesson = -1; choice = -1; checked = false }
    }, { lesson = -1; choice = -1; checked = false })
    else {
     when(tab) {
      0 -> HomePage(name, xp, done) { lesson = 0 }
      1 -> PathPage { lesson = it }
      2 -> PracticePage { lesson = it }
      else -> ProfilePage(name, xp, done) { name = it; prefs.edit().putString("name", it).apply() }
     }
     NavigationBar(containerColor = Color.White) {
      val labels = listOf("Главная", "Мой путь", "Практика", "Профиль")
      val icons = listOf(Icons.Rounded.Home, Icons.Rounded.Map, Icons.Rounded.School, Icons.Rounded.Person)
      labels.forEachIndexed { i, label -> NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Icon(icons[i], label) }, label = { Text(label, fontSize = 10.sp) }) }
     }
    }
   }
  }
 }
}

@Composable
fun PageHeader(kicker: String, title: String, emoji: String) {
 Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 18.dp)) {
  Text(kicker.uppercase(), color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
  Row(verticalAlignment = Alignment.CenterVertically) {
   Text(title, color = Ink, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
   Text(emoji, fontSize = 34.sp)
  }
 }
}
@Composable
fun Stat(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
 Card(modifier, shape = RoundedCornerShape(19.dp), colors = CardDefaults.cardColors(containerColor = color)) {
  Column(Modifier.padding(12.dp)) { Text(value, color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp); Text(label, color = Ink.copy(alpha = .7f), fontSize = 11.sp) }
 }
}
@Composable
fun HomePage(name: String, xp: Int, done: Int, start: () -> Unit) {
 LazyColumn(Modifier.fillMaxSize()) {
  item { PageHeader("Твоя английская вселенная", "Привет, $name!", "🌈") }
  item {
   Card(Modifier.fillMaxWidth().padding(horizontal = 18.dp), shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Purple)) {
    Column(Modifier.padding(22.dp)) {
     Text("Маленькие шаги — большой результат", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
     Text("Учись играя, открывай новые уровни и собирай звёзды.", color = Color(0xFFECE9FF), fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
     Button(onClick = start, modifier = Modifier.padding(top = 18.dp), colors = ButtonDefaults.buttonColors(containerColor = Orange)) { Text("Начать урок  →", color = Ink, fontWeight = FontWeight.Bold) }
    }
   }
  }
  item { Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
   Stat("⭐ $xp", "опыта", Mint, Modifier.weight(1f)); Stat("📚 $done", "уроков", Color(0xFFFFE6C6), Modifier.weight(1f)); Stat("🔥 1", "серия", Color(0xFFFFDCE3), Modifier.weight(1f))
  } }
  item { Text("Твой маршрут", Modifier.padding(start = 22.dp, top = 6.dp, bottom = 8.dp), color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
  item { Level("🌱", "Старт", "Первые слова и фразы", "A0 • Самый первый уровень", Purple) }
  item { Level("🐣", "Начинающий", "Расскажи о себе и семье", "A1 • Базовый английский", Color(0xFF35A98B)) }
  item { Level("🚀", "Уверенный старт", "Общение и повседневные темы", "A2 • Элементарный", Color(0xFFE99B38)) }
  item { Level("🌍", "Самостоятельный", "Фильмы, книги и разговоры", "B1 • Средний", Color(0xFF6486D9)) }
  item { Spacer(Modifier.height(18.dp)) }
 }
}
@Composable
fun Level(emoji: String, title: String, desc: String, level: String, accent: Color) {
 Card(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
  Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
   Box(Modifier.size(48.dp).background(accent.copy(alpha = .13f), CircleShape), contentAlignment = Alignment.Center) { Text(emoji, fontSize = 25.sp) }
   Column(Modifier.weight(1f).padding(start = 13.dp)) { Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp); Text(desc, color = Ink.copy(alpha = .7f), fontSize = 12.sp); Text(level, color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
  }
 }
}
@Composable
fun PathPage(open: (Int) -> Unit) {
 LazyColumn(Modifier.fillMaxSize()) {
  item { PageHeader("Уровни и достижения", "Твой путь", "🗺️") }
  item { Text("Проходи уроки по порядку. Каждый урок — новый маленький навык!", Modifier.padding(horizontal = 22.dp), color = Ink.copy(alpha = .7f), fontSize = 13.sp) }
  val titles = listOf("Hello! Приветствие", "My name is…", "Numbers", "Colours", "My family")
  val desc = listOf("Поздороваться и попрощаться", "Назвать своё имя", "Числа от 1 до 10", "Цвета вокруг нас", "Рассказать о семье")
  titles.forEachIndexed { i, title -> item {
   Card(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp).clickable { open(i) }, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
     Text(listOf("🧡","💜","💚","💛","💙")[i], fontSize = 28.sp)
     Column(Modifier.weight(1f).padding(start = 12.dp)) { Text("УРОК " + (i+1), color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold); Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp); Text(desc[i], color = Ink.copy(alpha = .65f), fontSize = 12.sp) }
     Text("5 мин", color = Ink.copy(alpha = .6f), fontSize = 11.sp)
    }
   }
  } }
 }
}
@Composable
fun PracticePage(open: (Int) -> Unit) {
 LazyColumn(Modifier.fillMaxSize()) {
  item { PageHeader("Играй и запоминай", "Практика", "🎯") }
  val titles = listOf("🧠  Словарик", "✍️  Проверь себя", "💬  Полезные фразы", "🎨  Учимся играя")
  val desc = listOf("Повторяй полезные слова", "Короткие задания с выбором ответа", "Английский на каждый день", "Цвета, числа и простые слова")
  titles.forEachIndexed { i, title -> item {
   Card(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 7.dp).clickable { open(i.coerceAtMost(4)) }, shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
    Column(Modifier.padding(18.dp)) { Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp); Text(desc[i], color = Ink.copy(alpha = .65f), fontSize = 12.sp); Text("Тренироваться  →", color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp)) }
   }
  } }
 }
}
@Composable
fun ProfilePage(name: String, xp: Int, done: Int, save: (String) -> Unit) {
 var edit by remember(name) { mutableStateOf(name) }
 Column(Modifier.fillMaxSize().padding(22.dp)) {
  PageHeader("Твои успехи", "Мой профиль", "🏆")
  Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
   Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
    Text("🦊", fontSize = 55.sp); Text("Молодец, $name!", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
    Text("Каждый день ты становишься сильнее", color = Ink.copy(alpha = .6f), fontSize = 12.sp)
    OutlinedTextField(value = edit, onValueChange = { edit = it }, label = { Text("Как тебя называть?") }, singleLine = true)
    Button(onClick = { save(edit.ifBlank { "Ученик" }) }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("Сохранить имя") }
   }
  }
  Row(Modifier.fillMaxWidth().padding(top = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
   Stat("⭐ $xp", "опыта", Mint, Modifier.weight(1f)); Stat("📘 $done", "уроков", Orange, Modifier.weight(1f))
  }
  Text("Прогресс хранится на этом устройстве. Аккаунт не нужен 💜", Modifier.padding(top = 18.dp), color = Ink.copy(alpha = .65f), fontSize = 13.sp)
 }
}
private val lessonTitles = listOf("Hello!", "My name is…", "Numbers", "Colours", "My family")
private val correctAnswers = listOf(0, 1, 1, 2, 1)
private val questions = listOf(
 Triple("Как сказать «Привет»?", listOf("Hello", "Goodbye", "Please"), "Hello — привет!"),
 Triple("Как сказать «Меня зовут Сэм»?", listOf("I am Sam", "My name is Sam", "I like Sam"), "My name is… — меня зовут…"),
 Triple("Как будет «три»?", listOf("Two", "Three", "Five"), "Three — три."),
 Triple("Как будет «красный»?", listOf("Blue", "Green", "Red"), "Red — красный."),
 Triple("Как будет «мама»?", listOf("Sister", "Mother", "Brother"), "Mother — мама.")
)
@Composable
fun LessonPage(index: Int, choice: Int, checked: Boolean, choose: (Int) -> Unit, check: () -> Unit, back: () -> Unit) {
 val q = questions[index.coerceIn(0, 4)]
 Column(Modifier.fillMaxSize().padding(22.dp)) {
  Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = back) { Icon(Icons.Rounded.Close, "Закрыть", tint = Ink) }; Text("МИНИ-УРОК", color = Purple, fontWeight = FontWeight.Bold, fontSize = 11.sp); Spacer(Modifier.weight(1f)); Text("⭐ +10 XP", color = Purple, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
  LinearProgressIndicator(progress = { (index + 1) / 5f }, modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp), color = Purple, trackColor = Purple.copy(alpha = .15f))
  Text("Урок " + (index+1) + " из 5", color = Ink.copy(alpha = .6f), fontSize = 12.sp)
  Text(lessonTitles[index], color = Ink, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 8.dp))
  Text("Выбери правильный ответ 👇", color = Ink.copy(alpha = .7f), modifier = Modifier.padding(top = 18.dp))
  Card(Modifier.fillMaxWidth().padding(top = 22.dp), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
   Column(Modifier.padding(20.dp)) {
    Text("🦊", fontSize = 38.sp); Text(q.first, color = Ink, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.padding(vertical = 15.dp))
    q.second.forEachIndexed { i, option ->
     val selected = choice == i
     Row(Modifier.fillMaxWidth().padding(vertical = 5.dp).background(if (selected) Color(0xFFEAE6FF) else Color(0xFFF7F6FB), RoundedCornerShape(14.dp)).clickable(enabled = !checked) { choose(i) }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
      Text(if (selected) "🔘" else "⚪"); Text(option, color = Ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 10.dp))
     }
    }
    if (checked) Text(if (choice == correctAnswers[index]) "🎉 Правильно! " + q.third else "Правильный ответ: " + q.second[correctAnswers[index]] + ". " + q.third, color = if (choice == correctAnswers[index]) Color(0xFF23876C) else Color(0xFFB66A2B), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
    Button(onClick = check, enabled = choice >= 0, modifier = Modifier.fillMaxWidth().padding(top = 18.dp), shape = RoundedCornerShape(16.dp)) { Text(if (checked) "Готово" else "Проверить") }
   }
  }
  Spacer(Modifier.weight(1f)); Text("Ошибаться — нормально. Так мы учимся! 💜", color = Ink.copy(alpha = .55f), fontSize = 12.sp)
 }
}
