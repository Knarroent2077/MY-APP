package com.myapp.english

import android.os.Bundle
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.speech.tts.TextToSpeech
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink=Color(0xFF203047)
private val Green=Color(0xFF35A98B)
private val Canvas=Color(0xFFF4FAF8)
private val Mint=Color(0xFFE2F6EE)
private val Peach=Color(0xFFFFEEDC)

class MainActivity:ComponentActivity(){
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{EnglishQuestApp()}}
}
private object QuestTelemetry {
    fun sendProgress(context: android.content.Context, completedCount:Int) {
        val auth = FirebaseAuth.getInstance()
        fun report(message:String) {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
        fun write() {
            val user = auth.currentUser ?: return
            val data = hashMapOf<String, Any>(
                "uid" to user.uid,
                "eventType" to "progress_sync",
                "completedCount" to completedCount.coerceAtLeast(0),
                "createdAt" to FieldValue.serverTimestamp()
            )
            FirebaseFirestore.getInstance().collection("events").add(data)
                .addOnSuccessListener { report("Статистика отправлена в админ-панель.") }
                .addOnFailureListener { report("Не удалось отправить статистику: ${it.localizedMessage ?: "проверь подключение"}") }
        }
        if (auth.currentUser != null) write()
        else auth.signInAnonymously()
            .addOnSuccessListener { write() }
            .addOnFailureListener { report("Не удалось создать анонимную сессию: ${it.localizedMessage ?: "проверь подключение"}") }
    }
}

private enum class Tab(val label:String){HOME("Главная"),LEARN("Обучение"),DICT("Словарь"),REVIEW("Повторение"),PROFILE("Профиль")}

@Composable
fun EnglishQuestApp(){
    val ctx= LocalContext.current
    val store=remember{ProgressStore(ctx)}
    var p by remember{mutableStateOf(store.load())}
    var tab by remember{mutableStateOf(Tab.HOME)}
    var lesson by remember{mutableStateOf<Lesson?>(null)}
    var query by remember{mutableStateOf("")}
    var grammar by remember{mutableStateOf(false)}
    var settings by remember{mutableStateOf(false)}
    var ttsReady by remember{mutableStateOf(false)}
    val tts=remember{TextToSpeech(ctx){status->ttsReady=status==TextToSpeech.SUCCESS}}
    DisposableEffect(tts){onDispose{tts.stop();tts.shutdown()}}
    BackHandler(enabled=lesson!=null || settings || grammar || tab!=Tab.HOME){
        when { lesson!=null -> lesson=null; settings -> settings=false; grammar -> grammar=false; else -> tab=Tab.HOME }
    }
    fun refresh(){p=store.load()}
    fun speak(text:String){
        if(!p.sound) return
        val voice=tts.voices?.firstOrNull{it.locale.language=="en" && !it.isNetworkConnectionRequired}
        if(!ttsReady || voice==null) Toast.makeText(ctx,"Офлайн-голос английского не найден. Установи английский голосовой пакет Android.",Toast.LENGTH_LONG).show()
        else {tts.voice=voice;tts.language=voice.locale;tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,"eq-"+text.hashCode())}
    }
    MaterialTheme(colorScheme=lightColorScheme(primary=Green,secondary=Color(0xFF69A9D8),background=Canvas,surface=Color.White)){
        Surface(Modifier.fillMaxSize(),color=Canvas){
            when{
                lesson!=null->LessonScreen(lesson!!,p.animations,{lesson=null},{store.complete(lesson!!.id);if(p.analyticsConsent) QuestTelemetry.record(ctx, "lesson_completed",lesson!!.id);refresh();lesson=null;tab=Tab.HOME})
                settings->SettingsScreen(p,{settings=false},{store.goal(it);refresh()},{store.animations(it);refresh()},{store.sound(it);refresh()},{store.analyticsConsent(it);refresh()},{store.reset();refresh();settings=false},{if(p.analyticsConsent) QuestTelemetry.sendProgress(ctx,p.completed.size) else Toast.makeText(ctx,"Сначала включи согласие на анонимную статистику.",Toast.LENGTH_LONG).show()})
                else->Column(Modifier.fillMaxSize()){
                    Crossfade(targetState=tab,modifier=Modifier.weight(1f),animationSpec=tween(durationMillis=if(p.animations)180 else 0),label="main-tab"){ currentTab ->
                    when(currentTab){
                        Tab.HOME->HomeScreen(p,{lesson=CourseContent.lessons.firstOrNull{it.id !in p.completed}?:CourseContent.lessons.first()},{tab=Tab.LEARN},{tab=Tab.REVIEW})
                        Tab.LEARN->LearnScreen(p,grammar,{grammar=it},{lesson=it},{tab=Tab.HOME})
                        Tab.DICT->DictionaryScreen(query,{query=it},p,{store.favorite(it);refresh()},{speak(it)},{tab=Tab.HOME})
                        Tab.REVIEW->ReviewScreen(p,{id,knew->store.reviewed(id,knew);refresh()},{speak(it)},{tab=Tab.HOME})
                        Tab.PROFILE->ProfileScreen(p,{store.saveName(it);refresh()},{settings=true},{tab=Tab.HOME})
                    }
                    }
                    NavigationBar(containerColor=Color.White){
                        Tab.values().forEach{item->
                            val icon=when(item){Tab.HOME->Icons.Rounded.Home;Tab.LEARN->Icons.Rounded.Route;Tab.DICT->Icons.Rounded.MenuBook;Tab.REVIEW->Icons.Rounded.Replay;Tab.PROFILE->Icons.Rounded.Person}
                            NavigationBarItem(selected=tab==item,onClick={tab=item},icon={Icon(icon,item.label)},label={Text(item.label,fontSize=9.sp)})
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun Header(k:String,t:String,e:String,onBack:(()->Unit)?=null){
    Column(Modifier.fillMaxWidth().padding(horizontal=20.dp,vertical=15.dp)){
        Text(k.uppercase(),color=Green,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.3.sp)
        Row(verticalAlignment=Alignment.CenterVertically){if(onBack!=null) IconButton(onClick=onBack){Icon(Icons.Rounded.ArrowBack,"Назад",tint=Ink)};Text(t,Modifier.weight(1f),color=Ink,fontSize=26.sp,fontWeight=FontWeight.ExtraBold);Text(e,fontSize=29.sp)}
    }
}
@Composable private fun Metric(v:String,l:String,c:Color,m:Modifier=Modifier){
    Card(m,shape=RoundedCornerShape(17.dp),colors=CardDefaults.cardColors(containerColor=c)){
        Column(Modifier.padding(12.dp)){Text(v,color=Ink,fontWeight=FontWeight.ExtraBold,fontSize=17.sp);Text(l,color=Ink.copy(alpha=.65f),fontSize=10.sp)}
    }
}
@Composable private fun HomeScreen(p:ProgressState,go:()->Unit,learn:()->Unit,review:()->Unit){
    val done=p.completed.size;val total=CourseContent.lessons.size
    val next=CourseContent.lessons.firstOrNull{it.id !in p.completed}
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(bottom=14.dp)){
        item{Header("Твоя английская вселенная","Привет, "+p.name+"!","🌿")}
        item{
            Card(Modifier.fillMaxWidth().padding(horizontal=16.dp),shape=RoundedCornerShape(25.dp),colors=CardDefaults.cardColors(containerColor=Green)){
                Column(Modifier.padding(20.dp)){
                    Text("Английский — шаг за шагом",color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold)
                    Text("Короткие уроки, понятные объяснения и практика каждый день.",color=Color.White,fontSize=13.sp,modifier=Modifier.padding(top=7.dp))
                    Button(onClick=go,modifier=Modifier.padding(top=14.dp),colors=ButtonDefaults.buttonColors(containerColor=Color.White)){Text(if(next==null)"Повторить первый урок" else "Продолжить обучение",color=Green)}
                }
            }
        }
        item{Row(Modifier.fillMaxWidth().padding(16.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Metric("⭐ "+p.xp,"опыта",Mint,Modifier.weight(1f));Metric("📘 $done","уроков",Peach,Modifier.weight(1f));Metric("🔥 "+p.streak,"дней",Color(0xFFE7EDFF),Modifier.weight(1f))
        }}
        item{
            Card(Modifier.fillMaxWidth().padding(horizontal=16.dp),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(20.dp)){
                Column(Modifier.padding(16.dp)){
                    Row{Text("Общий прогресс",color=Ink,fontWeight=FontWeight.Bold);Spacer(Modifier.weight(1f));Text("$done / $total",color=Green,fontWeight=FontWeight.Bold)}
                    LinearProgressIndicator(progress={done.toFloat()/total},Modifier.fillMaxWidth().padding(top=10.dp).height(7.dp),color=Green,trackColor=Mint)
                    Text("Ежедневная цель: "+p.goal+" минут",color=Ink.copy(alpha=.6f),fontSize=11.sp,modifier=Modifier.padding(top=7.dp))
                }
            }
        }
        item{Text("Следующий урок",Modifier.padding(20.dp),color=Ink,fontWeight=FontWeight.Bold,fontSize=19.sp)}
        item{
            Card(Modifier.fillMaxWidth().padding(horizontal=16.dp).clickable(onClick=learn),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(18.dp)){
                Column(Modifier.padding(16.dp)){Text(next?.level?:"C1",color=Green,fontWeight=FontWeight.Bold);Text(next?.title?:"Курс завершён!",color=Ink,fontWeight=FontWeight.Bold,fontSize=18.sp);Text(next?.unit?:"Повтори изученный материал.",color=Ink.copy(alpha=.6f),fontSize=12.sp)}
            }
        }
        item{Row(Modifier.fillMaxWidth().padding(16.dp),horizontalArrangement=Arrangement.spacedBy(10.dp)){
            OutlinedButton(onClick=learn,Modifier.weight(1f)){Text("Карта обучения")}
            Button(onClick=review,Modifier.weight(1f)){Text("Повторение")}
        }}
    }
}

@Composable private fun LearnScreen(p:ProgressState,grammar:Boolean,toggle:(Boolean)->Unit,open:(Lesson)->Unit,back:()->Unit){
    var showSentence by remember { mutableStateOf(false) }
    BackHandler(enabled=showSentence){ showSentence=false }
    Column(Modifier.fillMaxSize()){
        Header("Курс от нуля до C1","Обучение","🧭",back)
        OutlinedButton(onClick={showSentence=true},modifier=Modifier.fillMaxWidth().padding(horizontal=16.dp)){ Text("🧩 Тренажёр составления предложений") }
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal=16.dp)){
            SegmentedButton(selected=!grammar,onClick={toggle(false)},shape=SegmentedButtonDefaults.itemShape(0,2)){Text("Уроки")}
            SegmentedButton(selected=grammar,onClick={toggle(true)},shape=SegmentedButtonDefaults.itemShape(1,2)){Text("Грамматика")}
        }
        if(showSentence) { Column(Modifier.fillMaxSize()) { TextButton(onClick={showSentence=false}){Text("← Назад к курсу")}; SentenceTrainerScreen() } } else if(grammar) LazyColumn(contentPadding=PaddingValues(bottom=12.dp)){
            items(CourseContent.grammar,key={it.title}){g->
                Card(Modifier.fillMaxWidth().padding(horizontal=15.dp,vertical=5.dp),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(17.dp)){
                    Column(Modifier.padding(15.dp)){
                        Text(g.level,color=Green,fontWeight=FontWeight.Bold,fontSize=10.sp);Text(g.title,color=Ink,fontWeight=FontWeight.Bold,fontSize=17.sp)
                        Text(g.rule,color=Ink,fontSize=12.sp,modifier=Modifier.padding(top=6.dp))
                        Text("Формула: "+g.formula,color=Green,fontWeight=FontWeight.SemiBold,fontSize=12.sp,modifier=Modifier.padding(top=7.dp))
                        g.examples.forEach{Text("• "+it.first+" — "+it.second,color=Ink,fontSize=12.sp,modifier=Modifier.padding(top=4.dp))}
                        Text("Важно: "+g.mistake,color=Color(0xFFB36B35),fontSize=11.sp,modifier=Modifier.padding(top=7.dp))
                    }
                }
            }
        } else LazyColumn(contentPadding=PaddingValues(bottom=12.dp)){
            CourseContent.levels.forEach{level->
                val ls=CourseContent.lessons.filter{it.level==level}
                item{
                    val count=ls.count{it.id in p.completed}
                    Column(Modifier.fillMaxWidth().padding(horizontal=18.dp,vertical=8.dp)){
                        Row{Text(level,color=Green,fontWeight=FontWeight.ExtraBold);Spacer(Modifier.weight(1f));Text("$count / "+ls.size,color=Ink.copy(alpha=.5f),fontSize=11.sp)}
                        LinearProgressIndicator(progress={count.toFloat()/ls.size},Modifier.fillMaxWidth().padding(top=6.dp).height(5.dp),color=Green,trackColor=Mint)
                    }
                }
                items(ls,key={it.id}){l->
                    val complete=l.id in p.completed
                    Card(Modifier.fillMaxWidth().padding(horizontal=15.dp,vertical=4.dp).animateContentSize().clickable{open(l)},colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(17.dp)){
                        Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){
                            Box(Modifier.size(40.dp).background(if(complete)Mint else Color(0xFFEAF2FF),CircleShape),contentAlignment=Alignment.Center){Icon(if(complete)Icons.Rounded.Check else Icons.Rounded.MenuBook,null,tint=Green)}
                            Column(Modifier.weight(1f).padding(start=11.dp)){Text(l.unit,color=Green,fontSize=10.sp,fontWeight=FontWeight.Bold);Text(l.title,color=Ink,fontWeight=FontWeight.Bold);Text("5 заданий • 5 слов",color=Ink.copy(alpha=.55f),fontSize=10.sp)}
                            Text(if(complete)"✓" else "→",color=Green,fontSize=20.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun DictionaryScreen(query:String,onQuery:(String)->Unit,p:ProgressState,favorite:(String)->Unit,speak:(String)->Unit,back:()->Unit){
    val list=remember(query){CourseContent.words.filter{query.isBlank()||it.en.contains(query,true)||it.ru.contains(query,true)||it.topic.contains(query,true)}}
    Column(Modifier.fillMaxSize()){
        Header("Локальная база слов","Словарь","📚",back)
        OutlinedTextField(query,onQuery,Modifier.fillMaxWidth().padding(horizontal=15.dp),placeholder={Text("Найти слово или перевод")},leadingIcon={Icon(Icons.Rounded.Search,null)},singleLine=true)
        Text(list.size.toString()+" слов • "+p.favorites.size+" в избранном",Modifier.padding(15.dp),color=Ink.copy(alpha=.55f),fontSize=11.sp)
        LazyColumn(contentPadding=PaddingValues(bottom=12.dp)){
            items(list,key={it.id}){w->
                Card(Modifier.fillMaxWidth().padding(horizontal=15.dp,vertical=4.dp),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(15.dp)){
                    Column(Modifier.padding(13.dp)){
                        Row(verticalAlignment=Alignment.CenterVertically){
                            Column(Modifier.weight(1f)){Text(w.en,color=Ink,fontSize=18.sp,fontWeight=FontWeight.Bold);Text(w.ru,color=Green,fontSize=13.sp)}
                            IconButton(onClick={speak(w.en)}){
                                Icon(Icons.Rounded.VolumeUp,"Произнести",tint=Color(0xFF69A9D8))
                            }
                            IconButton(onClick={favorite(w.id)}){
                                Icon(if(w.id in p.favorites)Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,"Избранное",tint=Color(0xFFE66B82))
                            }
                        }
                        Text(w.example,color=Ink.copy(alpha=.7f),fontSize=11.sp);Text(w.topic+" • "+w.level,color=Ink.copy(alpha=.45f),fontSize=10.sp)
                    }
                }
            }
        }
    }
}

@Composable private fun ReviewScreen(p:ProgressState,mark:(String,Boolean)->Unit,speak:(String)->Unit,back:()->Unit){
    val now=System.currentTimeMillis()
    val list=CourseContent.words.filter{p.reviewDue.containsKey(it.id) && (p.reviewDue[it.id]?:Long.MAX_VALUE)<=now}
    Column(Modifier.fillMaxSize()){
        Header("Закрепляй знания","Повторение","🧠",back)
        Text("Покажи перевод, вспомни слово и отметь, если знаешь его.",Modifier.padding(horizontal=18.dp),color=Ink.copy(alpha=.6f),fontSize=12.sp)
        if(list.isEmpty()) Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text("На сегодня повторение завершено! Новые карточки появятся по расписанию. 🌟",Modifier.padding(25.dp),color=Ink)}
        else LazyColumn(contentPadding=PaddingValues(bottom=12.dp)){
            items(list,key={it.id}){w->
                var reveal by remember(w.id){mutableStateOf(false)}
                Card(Modifier.fillMaxWidth().padding(horizontal=15.dp,vertical=5.dp),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(16.dp)){
                    Column(Modifier.padding(14.dp)){
                        Text(w.en,color=Ink,fontSize=18.sp,fontWeight=FontWeight.Bold)
                        if(reveal){Text(w.ru,color=Green,fontWeight=FontWeight.Bold);Text(w.example,color=Ink.copy(alpha=.6f),fontSize=11.sp)}
                        Row(verticalAlignment=Alignment.CenterVertically){
                            TextButton(onClick={reveal=!reveal}){Text(if(reveal)"Скрыть" else "Показать перевод")}
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick={speak(w.en)}){
                                Icon(Icons.Rounded.VolumeUp,null,tint=Color(0xFF69A9D8))
                            }
                            if(reveal) { Button(onClick={mark(w.id,true)}){Text("Знаю")} ; TextButton(onClick={mark(w.id,false)}){Text("Сложно")} }
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun ProfileScreen(p:ProgressState,save:(String)->Unit,settings:()->Unit,back:()->Unit){
    val context=LocalContext.current
    var name by remember(p.name){mutableStateOf(p.name)}
    var savedAvatar by remember { mutableStateOf(runCatching { BitmapFactory.decodeFile(context.getFileStreamPath("english_quest_avatar.png").absolutePath) }.getOrNull()) }
    var pendingAvatar by remember { mutableStateOf<Bitmap?>(null) }
    val cameraLauncher=rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()){ bitmap -> pendingAvatar=bitmap }
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(bottom=15.dp)){
        item{Header("Твои результаты","Профиль","🏆",back)}
        item{
            Card(Modifier.fillMaxWidth().padding(horizontal=15.dp),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(20.dp)){
                Column(Modifier.fillMaxWidth().padding(16.dp),horizontalAlignment=Alignment.CenterHorizontally){
                    Text("Фото профиля",color=Ink,fontWeight=FontWeight.Bold)
                    val shownAvatar=pendingAvatar ?: savedAvatar
                    if(shownAvatar!=null) Image(bitmap=shownAvatar.asImageBitmap(),contentDescription="Предпросмотр аватарки",modifier=Modifier.size(112.dp).padding(5.dp),contentScale=ContentScale.Crop)
                    else Box(Modifier.size(92.dp).background(Mint,CircleShape),contentAlignment=Alignment.Center){Icon(Icons.Rounded.Person,null,tint=Green,modifier=Modifier.size(48.dp))}
                    Text("Фото остаётся только на этом устройстве и не отправляется в админ-панель.",color=Ink.copy(alpha=.6f),fontSize=10.sp)
                    OutlinedButton(onClick={cameraLauncher.launch(null)},Modifier.fillMaxWidth().padding(top=8.dp)){Text(if(pendingAvatar==null)"Открыть камеру" else "Сделать другое фото")}
                    if(pendingAvatar!=null) Button(onClick={
                        runCatching { context.openFileOutput("english_quest_avatar.png",0).use { pendingAvatar!!.compress(Bitmap.CompressFormat.PNG,100,it) }; savedAvatar=pendingAvatar; pendingAvatar=null }
                            .onFailure { Toast.makeText(context,"Не удалось сохранить фото на устройстве.",Toast.LENGTH_LONG).show() }
                    },Modifier.fillMaxWidth()){Text("Сохранить аватарку")}
                }
            }
        }
        item{
            Card(Modifier.fillMaxWidth().padding(horizontal=15.dp, vertical=8.dp),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(20.dp)){
                Column(Modifier.padding(16.dp)){
                    Text("Твоё имя",color=Ink,fontWeight=FontWeight.Bold)
                    OutlinedTextField(name,{name=it},Modifier.fillMaxWidth(),singleLine=true)
                    Button(onClick={save(name)},Modifier.fillMaxWidth().padding(top=8.dp)){Text("Сохранить")}
                }
            }
        }
        item{Row(Modifier.fillMaxWidth().padding(15.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Metric("⭐ "+p.xp,"опыта",Mint,Modifier.weight(1f));Metric("📘 "+p.completed.size,"уроков",Peach,Modifier.weight(1f));Metric("❤️ "+p.favorites.size,"избранное",Color(0xFFFFE6EC),Modifier.weight(1f))
        }}
        item{
            Card(Modifier.fillMaxWidth().padding(horizontal=15.dp),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(18.dp)){
                Column(Modifier.padding(15.dp)){
                    Text("Достижения",color=Ink,fontWeight=FontWeight.Bold,fontSize=17.sp)
                    BadgeRow("🌱","Первый урок",p.completed.isNotEmpty())
                    BadgeRow("📖","10 уроков",p.completed.size>=10)
                    BadgeRow("❤️","10 слов в избранном",p.favorites.size>=10)
                    BadgeRow("🚀","500 XP",p.xp>=500)
                }
            }
        }
        item{
            OutlinedButton(onClick=settings,Modifier.fillMaxWidth().padding(15.dp)){Icon(Icons.Rounded.Settings,null);Spacer(Modifier.width(7.dp));Text("Настройки")}
            Text("Прогресс хранится на устройстве. Аккаунт и интернет не нужны.",Modifier.padding(horizontal=18.dp),color=Ink.copy(alpha=.5f),fontSize=11.sp)
        }
    }
}
@Composable private fun BadgeRow(e:String,t:String,unlocked:Boolean){
    Row(Modifier.fillMaxWidth().padding(top=10.dp),verticalAlignment=Alignment.CenterVertically){
        Text(e,fontSize=23.sp);Text(t,Modifier.weight(1f).padding(start=10.dp),color=Ink,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
        Text(if(unlocked)"Открыто" else "Впереди",color=if(unlocked)Green else Ink.copy(alpha=.4f),fontSize=10.sp)
    }
}

@Composable private fun SettingsScreen(p:ProgressState,back:()->Unit,goal:(Int)->Unit,animations:(Boolean)->Unit,sound:(Boolean)->Unit,analytics:(Boolean)->Unit,reset:()->Unit,sendStats:()->Unit){
    var value by remember(p.goal){mutableIntStateOf(p.goal)}
    var confirm by remember{mutableStateOf(false)}
    Column(Modifier.fillMaxSize().padding(18.dp)){
        Row(verticalAlignment=Alignment.CenterVertically){IconButton(onClick=back){Icon(Icons.Rounded.ArrowBack,"Назад")};Text("Настройки",color=Ink,fontSize=23.sp,fontWeight=FontWeight.Bold)}
        Card(Modifier.fillMaxWidth().padding(top=12.dp),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(18.dp)){
            Column(Modifier.padding(15.dp)){
                Text("Ежедневная цель: $value минут",color=Ink,fontWeight=FontWeight.Bold)
                Slider(value=value.toFloat(),onValueChange={value=it.toInt()},valueRange=5f..30f,steps=4,onValueChangeFinished={goal(value)})
                Row(verticalAlignment=Alignment.CenterVertically){Text("Анимации",Modifier.weight(1f),color=Ink);Switch(p.animations,animations)}
                Row(verticalAlignment=Alignment.CenterVertically){Text("Звуковое произношение",Modifier.weight(1f),color=Ink);Switch(p.sound,sound)}
                Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("Анонимная статистика",color=Ink);Text("Разрешает отправить анонимный ID и число завершённых уроков только по нажатию кнопки ниже. Без имени, фото и геолокации.",color=Ink.copy(alpha=.55f),fontSize=10.sp)};Switch(p.analyticsConsent,analytics)}
            }
        }
        Button(onClick=sendStats,modifier=Modifier.fillMaxWidth().padding(top=14.dp)){Text("Отправить статистику сейчас")}
        Text("Данные отправятся только после нажатия кнопки: анонимный ID и количество завершённых уроков. Фото и геолокация не отправляются.",Modifier.padding(top=6.dp),color=Ink.copy(alpha=.6f),fontSize=10.sp)
        OutlinedButton(onClick={confirm=true},Modifier.fillMaxWidth().padding(top=15.dp)){Text("Сбросить учебный прогресс")}
        Text("English Quest • версия 4.0 • офлайн",Modifier.padding(top=15.dp),color=Ink.copy(alpha=.5f),fontSize=11.sp)
    }
    if(confirm) AlertDialog(onDismissRequest={confirm=false},title={Text("Сбросить прогресс?")},text={Text("Удалятся XP, завершённые уроки, избранное и история повторения. Имя останется.")},
        confirmButton={TextButton(onClick={confirm=false;reset()}){Text("Сбросить")}},dismissButton={TextButton(onClick={confirm=false}){Text("Отмена")}})
}

@Composable private fun LessonScreen(lesson:Lesson,animations:Boolean,exit:()->Unit,finish:()->Unit){
    var index by remember(lesson.id){mutableIntStateOf(0)}
    var selected by remember(lesson.id){mutableIntStateOf(-1)}
    var checked by remember(lesson.id){mutableStateOf(false)}
    var correct by remember(lesson.id){mutableIntStateOf(0)}
    val q=lesson.questions[index];val right=selected==q.answer
    Column(Modifier.fillMaxSize().padding(18.dp)){
        Row(verticalAlignment=Alignment.CenterVertically){
            IconButton(onClick=exit){Icon(Icons.Rounded.Close,"Закрыть",tint=Ink)}
            Column(Modifier.weight(1f)){Text(lesson.level+" • "+lesson.unit,color=Green,fontWeight=FontWeight.Bold,fontSize=10.sp);Text(lesson.title,color=Ink,fontWeight=FontWeight.Bold,fontSize=16.sp)}
            Text((index+1).toString()+"/"+lesson.questions.size,color=Ink.copy(alpha=.5f))
        }
        val lessonProgress by animateFloatAsState(targetValue=(index+if(checked)1 else 0).toFloat()/lesson.questions.size,animationSpec=tween(durationMillis=if(animations)220 else 0),label="lesson-progress")
        LinearProgressIndicator(progress={lessonProgress},Modifier.fillMaxWidth().padding(vertical=14.dp).height(7.dp),color=Green,trackColor=Mint)
        Text("ВЫБЕРИ ПЕРЕВОД",color=Green,fontWeight=FontWeight.Bold,fontSize=10.sp)
        Text(q.prompt,color=Ink,fontSize=23.sp,fontWeight=FontWeight.ExtraBold,modifier=Modifier.padding(top=15.dp,bottom=15.dp))
        q.options.forEachIndexed{i,opt->
            val bg=when{checked&&i==q.answer->Mint;checked&&i==selected->Color(0xFFFFE6E6);selected==i->Color(0xFFE6F0FF);else->Color.White}
            Card(Modifier.fillMaxWidth().padding(vertical=5.dp).clickable(enabled=!checked){selected=i},colors=CardDefaults.cardColors(containerColor=bg),shape=RoundedCornerShape(15.dp)){
                Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Text("ABC"[i].toString(),color=Green,fontWeight=FontWeight.Bold);Text(opt,Modifier.padding(start=13.dp),color=Ink,fontWeight=FontWeight.SemiBold);Spacer(Modifier.weight(1f));if(checked&&i==q.answer)Icon(Icons.Rounded.CheckCircle,null,tint=Green)}
            }
        }
        AnimatedVisibility(checked,enter=if(animations)fadeIn() else EnterTransition.None){
            Card(Modifier.fillMaxWidth().padding(top=10.dp),colors=CardDefaults.cardColors(containerColor=if(right)Mint else Peach),shape=RoundedCornerShape(15.dp)){
                Column(Modifier.padding(13.dp)){Text(if(right)"Верно! Отличная работа 🎉" else "Ничего страшного — учимся!",color=Ink,fontWeight=FontWeight.Bold);Text(q.note,color=Ink,fontSize=12.sp,modifier=Modifier.padding(top=4.dp))}
            }
        }
        Spacer(Modifier.weight(1f))
        Button(
            onClick={
                if(!checked){checked=true;if(right)correct++}
                else if(index<lesson.questions.lastIndex){index++;selected=-1;checked=false}
                else finish()
            },
            enabled=selected>=0||checked,
            modifier=Modifier.fillMaxWidth().height(52.dp),
            shape=RoundedCornerShape(15.dp)
        ){
            Text(if(!checked)"Проверить" else if(index<lesson.questions.lastIndex)"Продолжить" else "Завершить урок")
        }
        Text("Правильных ответов: $correct",Modifier.align(Alignment.CenterHorizontally).padding(top=8.dp),color=Ink.copy(alpha=.5f),fontSize=11.sp)
    }
}
