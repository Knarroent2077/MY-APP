package com.myapp.english

import android.os.Bundle
import android.os.Build
import android.view.Display
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink=Color(0xFF203047)
private val SecondaryText=Color(0xFF52657D)
private val Green=Color(0xFF1769B2)
private val Canvas=Color(0xFFEAF4FF)
private val Mint=Color(0xFFDCEEFF)
private val Peach=Color(0xFFFFE8E8)
private val WinterBlue=Color(0xFF0753A6)
private val SnowLine=Color(0xFFB9D9FF)

class MainActivity:ComponentActivity(){
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        requestHighRefreshMode()
        setContent { EnglishQuestApp() }
    }

    override fun onResume(){
        super.onResume()
        requestHighRefreshMode()
    }

    @Suppress("DEPRECATION")
    private fun requestHighRefreshMode(){
        // Request a real supported display mode, not only a nominal refresh-rate hint.
        // Android and the device may still override this request for thermal or power reasons.
        val modes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            display?.supportedModes?.toList().orEmpty()
        } else {
            windowManager.defaultDisplay.supportedModes.toList()
        }
        val preferred = modes
            .filter { it.refreshRate >= 119f }
            .maxByOrNull { it.refreshRate }
            ?: modes.maxByOrNull { it.refreshRate }

        val attributes = window.attributes
        if (preferred != null) {
            attributes.preferredRefreshRate = preferred.refreshRate
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                attributes.preferredDisplayModeId = preferred.modeId
            }
        } else {
            // Keep the 120 Hz hint for devices that do not expose display modes.
            attributes.preferredRefreshRate = 120f
        }
        window.attributes = attributes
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
            Box(Modifier.fillMaxSize().background(Canvas)){
                WinterBackdrop(if(lesson!=null) "lesson" else if(settings) "settings" else tab.name)
                when{
                lesson!=null->LessonScreen(lesson!!,p.animations,{lesson=null},{store.complete(lesson!!.id);refresh();lesson=null;tab=Tab.HOME})
                settings->SettingsScreen(p,{settings=false},{store.goal(it);refresh()},{store.animations(it);refresh()},{store.sound(it);refresh()},{store.reset();refresh();settings=false})
                else->Column(Modifier.fillMaxSize()){
                    Box(Modifier.weight(1f)) {
                    when(tab){
                        Tab.HOME->HomeScreen(p,{lesson=CourseContent.lessons.firstOrNull{it.id !in p.completed}?:CourseContent.lessons.first()},{tab=Tab.LEARN},{tab=Tab.REVIEW})
                        Tab.LEARN->LearnScreen(p,grammar,{grammar=it},{lesson=it},{tab=Tab.HOME})
                        Tab.DICT->DictionaryScreen(query,{query=it},p,{store.favorite(it);refresh()},{speak(it)},{tab=Tab.HOME})
                        Tab.REVIEW->ReviewScreen(p,{id,knew->store.reviewed(id,knew);refresh()},{speak(it)},{tab=Tab.HOME})
                        Tab.PROFILE->ProfileScreen(p,{store.saveName(it);refresh()},{settings=true},{tab=Tab.HOME})
                    }
                    }
                    NavigationBar(containerColor=Color(0xFFF8FCFF),tonalElevation=8.dp){
                        Tab.values().forEach{item->
                            val icon=when(item){Tab.HOME->Icons.Rounded.Home;Tab.LEARN->Icons.Rounded.Route;Tab.DICT->Icons.Rounded.MenuBook;Tab.REVIEW->Icons.Rounded.Replay;Tab.PROFILE->Icons.Rounded.Person}
                            NavigationBarItem(selected=tab==item,onClick={tab=item},icon={Icon(icon,item.label)},label={Text(item.label,fontSize=9.sp,fontWeight=if(tab==item) FontWeight.Bold else FontWeight.Medium)},colors=NavigationBarItemDefaults.colors(selectedIconColor=Color(0xFF064B98),selectedTextColor=Color(0xFF064B98),unselectedIconColor=Color(0xFF52657D),unselectedTextColor=Color(0xFF52657D),indicatorColor=Color(0xFFDCEBFF)))
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable private fun WinterBackdrop(page:String){
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF06458F),Color(0xFF176FC0),Color(0xFF78B8EB),Color(0xFFDCEEFF),Color(0xFFF0F8FF))))){
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()){
            val dots=listOf(.05f to .10f,.18f to .20f,.34f to .08f,.52f to .16f,.76f to .09f,.92f to .20f,.10f to .42f,.88f to .48f,.17f to .72f,.81f to .78f,.48f to .91f)
            dots.forEachIndexed{index,point->drawCircle(Color.White.copy(alpha=if(index%2==0).52f else .32f),radius=if(index%3==0)3.dp.toPx() else 1.8.dp.toPx(),center=Offset(size.width*point.first,size.height*point.second))}
        }
        Text("❄️",Modifier.align(Alignment.TopStart).padding(start=10.dp,top=8.dp),fontSize=24.sp,color=Color.White)
        Text("✦  ❄  ✦",Modifier.align(Alignment.TopEnd).padding(end=12.dp,top=12.dp),fontSize=18.sp,color=Color.White)
        Text("🌲",Modifier.align(Alignment.BottomStart).padding(start=4.dp,bottom=62.dp),fontSize=28.sp)
        Text("❄     ❅      ❄",Modifier.align(Alignment.BottomCenter).padding(bottom=68.dp),fontSize=16.sp,color=Color.White)
    }
}
@Composable private fun Header(k:String,t:String,e:String,onBack:(()->Unit)?=null){
    Card(Modifier.fillMaxWidth().padding(horizontal=14.dp,vertical=8.dp),colors=CardDefaults.cardColors(containerColor=Color.White),border=BorderStroke(1.dp,Color(0xFFB9D9FF)),shape=RoundedCornerShape(20.dp),elevation=CardDefaults.cardElevation(defaultElevation=3.dp)){
        Column(Modifier.fillMaxWidth().padding(horizontal=15.dp,vertical=10.dp)){
            Text(k.uppercase(),color=Color(0xFF0753A6),fontSize=10.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.1.sp)
            Row(verticalAlignment=Alignment.CenterVertically){
                if(onBack!=null) IconButton(onClick=onBack){Icon(Icons.Rounded.ArrowBack,"Назад",tint=Ink)}
                Text(t,Modifier.weight(1f),color=Ink,fontSize=25.sp,fontWeight=FontWeight.ExtraBold)
                FoxMascot(Modifier.size(48.dp))
            }
        }
    }
}
@Composable private fun Metric(v:String,l:String,c:Color,m:Modifier=Modifier){
    Card(m,border=BorderStroke(2.dp,Color.White.copy(alpha=.96f)),shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=c),elevation=CardDefaults.cardElevation(defaultElevation=7.dp)){
        Column(Modifier.padding(12.dp)){Text(v,color=Ink,fontWeight=FontWeight.ExtraBold,fontSize=17.sp);Text(l,color=SecondaryText,fontSize=10.sp)}
    }
}
@Composable private fun HomeScreen(p:ProgressState,go:()->Unit,learn:()->Unit,review:()->Unit){
    val done=p.completed.size;val total=CourseContent.lessons.size
    val next=CourseContent.lessons.firstOrNull{it.id !in p.completed}
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(bottom=14.dp)){
        item{Header("Зимняя английская вселенная","Привет, "+p.name+"!","🦊🎅")}
        item{
            Card(Modifier.fillMaxWidth().padding(horizontal=16.dp),shape=RoundedCornerShape(25.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFF0753A6)),border=BorderStroke(3.dp,Color(0xFFBFE2FF)),elevation=CardDefaults.cardElevation(defaultElevation=9.dp)){
                Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF0753A6),Color(0xFF0B68BE),Color(0xFF06458D)))).padding(18.dp)){
                    Column(Modifier.fillMaxWidth()){
                        Row(verticalAlignment=Alignment.Top,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                            Column(Modifier.weight(1f)){
                                Text("ЗИМНЯЯ АНГЛИЙСКАЯ ВСЕЛЕННАЯ",color=Color(0xFFD8ECFF),fontSize=9.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.1.sp)
                                Text("Английский — шаг за шагом",color=Color.White,fontSize=19.sp,fontWeight=FontWeight.ExtraBold,lineHeight=23.sp,modifier=Modifier.padding(top=5.dp))
                            }
                            FoxMascot(Modifier.size(78.dp))
                        }
                        Text("Буквы, звуки, чтение, слова, грамматика и предложения — с самого нуля.",color=Color(0xFFF2F8FF),fontSize=13.sp,modifier=Modifier.padding(top=8.dp),lineHeight=18.sp)
                        Button(onClick=go,modifier=Modifier.fillMaxWidth().padding(top=14.dp),colors=ButtonDefaults.buttonColors(containerColor=Color.White),shape=RoundedCornerShape(30.dp),elevation=ButtonDefaults.buttonElevation(defaultElevation=4.dp)){Text(if(next==null)"Повторить первый урок" else "Продолжить обучение  ›",color=Color(0xFF06458F),fontWeight=FontWeight.Bold)}
                    }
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
                    Text("Ежедневная цель: "+p.goal+" минут",color=SecondaryText,fontSize=11.sp,modifier=Modifier.padding(top=7.dp))
                }
            }
        }
        item{Text("Следующий урок",Modifier.padding(20.dp),color=Ink,fontWeight=FontWeight.Bold,fontSize=19.sp)}
        item{
            Card(Modifier.fillMaxWidth().padding(horizontal=16.dp).clickable(onClick=learn),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(18.dp)){
                Column(Modifier.padding(16.dp)){Text(next?.level?:"C1",color=Green,fontWeight=FontWeight.Bold);Text(next?.title?:"Курс завершён!",color=Ink,fontWeight=FontWeight.Bold,fontSize=18.sp);Text(next?.unit?:"Повтори изученный материал.",color=SecondaryText,fontSize=12.sp)}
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
    var showAlphabet by remember { mutableStateOf(true) }
    BackHandler(enabled=showSentence){ showSentence=false }
    Column(Modifier.fillMaxSize()){
        Header("Курс от нуля до C1","Обучение","🧭",back)
        OutlinedButton(onClick={showAlphabet=!showAlphabet},modifier=Modifier.fillMaxWidth().padding(horizontal=16.dp)){ Text(if(showAlphabet) "Свернуть алфавит" else "🔤 Начать с букв и звуков A–Z") }
        if(showAlphabet) AlphabetCourse()
        OutlinedButton(onClick={showSentence=true},modifier=Modifier.fillMaxWidth().padding(horizontal=16.dp)){ Text("🧩 Тренажёр составления предложений") }
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal=16.dp)){
            SegmentedButton(selected=!grammar,onClick={toggle(false)},shape=SegmentedButtonDefaults.itemShape(0,2)){Text("Уроки")}
            SegmentedButton(selected=grammar,onClick={toggle(true)},shape=SegmentedButtonDefaults.itemShape(1,2)){Text("Грамматика")}
        }
        if(showSentence) {
            Column(Modifier.fillMaxSize()) { TextButton(onClick={showSentence=false}){Text("← Назад к курсу")}; SentenceTrainerScreen() }
        } else if(grammar) LazyColumn(contentPadding=PaddingValues(bottom=12.dp)){
            items(CourseContent.grammar,key={it.title}){g->
                Card(Modifier.fillMaxWidth().padding(horizontal=15.dp,vertical=5.dp),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(17.dp)){
                    Column(Modifier.padding(15.dp)){
                        Text(g.level,color=Green,fontWeight=FontWeight.Bold,fontSize=10.sp)
                        Text(g.title,color=Ink,fontWeight=FontWeight.Bold,fontSize=17.sp)
                        Text(g.rule,color=Ink,fontSize=12.sp,modifier=Modifier.padding(top=6.dp))
                        Text("Формула: "+g.formula,color=Green,fontWeight=FontWeight.SemiBold,fontSize=12.sp,modifier=Modifier.padding(top=7.dp))
                        g.examples.forEach{Text("• "+it.first+" — "+it.second,color=Ink,fontSize=12.sp,modifier=Modifier.padding(top=4.dp))}
                        Text("Важно: "+g.mistake,color=Color(0xFF85430F),fontSize=11.sp,modifier=Modifier.padding(top=7.dp))
                    }
                }
            }
        } else LazyColumn(contentPadding=PaddingValues(bottom=12.dp)){
            CourseContent.levels.forEach{level->
                val ls=CourseContent.lessons.filter{it.level==level}
                item{
                    val count=ls.count{it.id in p.completed}
                    Column(Modifier.fillMaxWidth().padding(horizontal=18.dp,vertical=8.dp)){
                        Row{Text(level,color=Green,fontWeight=FontWeight.ExtraBold);Spacer(Modifier.weight(1f));Text("$count / "+ls.size,color=SecondaryText,fontSize=11.sp)}
                        LinearProgressIndicator(progress={count.toFloat()/ls.size},Modifier.fillMaxWidth().padding(top=6.dp).height(5.dp),color=Green,trackColor=Mint)
                    }
                }
                items(ls,key={it.id}){l->
                    val complete=l.id in p.completed
                    Card(Modifier.fillMaxWidth().padding(horizontal=15.dp,vertical=4.dp).clickable{open(l)},colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(17.dp)){
                        Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){
                            Box(Modifier.size(40.dp).background(if(complete)Mint else Color(0xFFEAF2FF),CircleShape),contentAlignment=Alignment.Center){Icon(if(complete)Icons.Rounded.Check else Icons.Rounded.MenuBook,null,tint=Green)}
                            Column(Modifier.weight(1f).padding(start=11.dp)){
                                Text(l.unit,color=Green,fontSize=10.sp,fontWeight=FontWeight.Bold)
                                Text(l.title,color=Ink,fontWeight=FontWeight.Bold)
                                Text("5 заданий • 5 слов",color=SecondaryText,fontSize=10.sp)
                            }
                            Text(if(complete)"✓" else "→",color=Green,fontSize=20.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun AlphabetCourse(){
    var chosen by remember { mutableStateOf("A") }
    val ctx=LocalContext.current
    val tts=remember { TextToSpeech(ctx){} }
    DisposableEffect(tts){onDispose{tts.stop();tts.shutdown()}}
    val letters="ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    val words=listOf("apple","book","cat","dog","egg","fish","go","hat","ice","juice","key","lion","moon","nose","orange","pen","queen","red","sun","tree","umbrella","van","water","box","yellow","zoo")
    val sounds=listOf("/æ/","/b/","/k/ or /s/","/d/","/e/","/f/","/g/ or /dʒ/","/h/","/ɪ/ or /aɪ/","/dʒ/","/k/","/l/","/m/","/n/","/ɒ/ or /oʊ/","/p/","/kw/","/r/","/s/","/t/","/ʌ/ or /juː/","/v/","/w/","/ks/","/j/","/z/ or /s/")
    val meanings=listOf("яблоко","книга","кот","собака","яйцо","рыба","идти","шляпа","лёд","сок","ключ","лев","луна","нос","апельсин","ручка","королева","красный","солнце","дерево","зонт","фургон","вода","коробка","жёлтый","зоопарк")
    val names=listOf("эй","би","си","ди","и","эф","джи","эйч","ай","джей","кей","эл","эм","эн","оу","пи","кью","ар","эс","ти","ю","ви","дабл-ю","экс","уай","зи / зэд")
    val index=letters.indexOf(chosen)
    Column(Modifier.fillMaxWidth().padding(horizontal=15.dp,vertical=8.dp)){
        Text("26 букв — от названия до звука",color=Ink,fontWeight=FontWeight.ExtraBold,fontSize=18.sp)
        Text("Нажимай на букву, чтобы изучить её название, звук и слово-пример.",color=SecondaryText,fontSize=12.sp)
        letters.chunked(6).forEach{line->
            Row(horizontalArrangement=Arrangement.spacedBy(5.dp),modifier=Modifier.padding(top=6.dp)){
                line.forEach{ch->
                    Card(Modifier.weight(1f).height(42.dp).clickable{chosen=ch.toString()},colors=CardDefaults.cardColors(containerColor=if(ch.toString()==chosen)Mint else Color.White),shape=RoundedCornerShape(10.dp)){
                        Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text(ch.toString(),color=Ink,fontWeight=FontWeight.ExtraBold,fontSize=18.sp)}
                    }
                }
                repeat(6-line.length){Spacer(Modifier.weight(1f))}
            }
        }
        Card(Modifier.fillMaxWidth().padding(top=10.dp),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(18.dp)){
            Column(Modifier.padding(15.dp)){
                Text(chosen+" "+chosen.lowercase(),color=Ink,fontSize=32.sp,fontWeight=FontWeight.ExtraBold)
                Text("Название буквы: "+names[index],color=Green,fontWeight=FontWeight.Bold)
                Text("Частый звук: "+sounds[index],color=Green,fontWeight=FontWeight.Bold)
                Text(words[index]+" — "+meanings[index],color=Ink,fontSize=18.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(top=6.dp))
                Button(onClick={tts.language=java.util.Locale.UK;tts.speak(words[index],TextToSpeech.QUEUE_FLUSH,null,"letter-sound")},modifier=Modifier.fillMaxWidth().padding(top=8.dp)){Text("🔊 Послушать слово")}
            }
        }
        Card(Modifier.fillMaxWidth().padding(top=9.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFFEAF3FF)),shape=RoundedCornerShape(16.dp)){
            Column(Modifier.padding(13.dp)){
                Text("История алфавита",color=Ink,fontWeight=FontWeight.Bold)
                Text("Английский алфавит основан на латинском письме. Латинский алфавит развивался под влиянием греческого, а греческий восходит к финикийскому письму.",color=SecondaryText,fontSize=12.sp)
            }
        }
    }
}
@Composable private fun DictionaryScreen(query:String,onQuery:(String)->Unit,p:ProgressState,favorite:(String)->Unit,speak:(String)->Unit,back:()->Unit){
    val list=remember(query){CourseContent.words.filter{query.isBlank()||it.en.contains(query,true)||it.ru.contains(query,true)||it.topic.contains(query,true)}}
    Column(Modifier.fillMaxSize()){
        Header("Локальная база слов","Словарь","📚",back)
        OutlinedTextField(query,onQuery,Modifier.fillMaxWidth().padding(horizontal=15.dp),placeholder={Text("Найти слово или перевод")},leadingIcon={Icon(Icons.Rounded.Search,null)},singleLine=true)
        Text(list.size.toString()+" слов • "+p.favorites.size+" в избранном",Modifier.padding(15.dp),color=SecondaryText,fontSize=11.sp)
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
                        Text(w.example,color=SecondaryText,fontSize=11.sp);Text(w.topic+" • "+w.level,color=SecondaryText,fontSize=10.sp)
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
        Text("Покажи перевод, вспомни слово и отметь, если знаешь его.",Modifier.padding(horizontal=18.dp),color=SecondaryText,fontSize=12.sp)
        if(list.isEmpty()) Box(Modifier.fillMaxSize().padding(18.dp),contentAlignment=Alignment.Center){
            Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Color.White),border=BorderStroke(1.dp,Color(0xFFB9D9FF)),shape=RoundedCornerShape(24.dp),elevation=CardDefaults.cardElevation(defaultElevation=4.dp)){
                Column(Modifier.fillMaxWidth().padding(22.dp),horizontalAlignment=Alignment.CenterHorizontally){
                    FoxMascot(Modifier.size(150.dp))
                    Text("На сегодня повторение завершено!",color=Ink,fontSize=21.sp,fontWeight=FontWeight.ExtraBold)
                    Text("Новые карточки появятся по расписанию. 🌟",Modifier.padding(top=8.dp),color=SecondaryText,fontSize=14.sp)
                }
            }
        }
        else LazyColumn(contentPadding=PaddingValues(bottom=12.dp)){
            items(list,key={it.id}){w->
                var reveal by remember(w.id){mutableStateOf(false)}
                Card(Modifier.fillMaxWidth().padding(horizontal=15.dp,vertical=5.dp),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(16.dp)){
                    Column(Modifier.padding(14.dp)){
                        Text(w.en,color=Ink,fontSize=18.sp,fontWeight=FontWeight.Bold)
                        if(reveal){Text(w.ru,color=Green,fontWeight=FontWeight.Bold);Text(w.example,color=SecondaryText,fontSize=11.sp)}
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
    var name by remember(p.name){mutableStateOf(p.name)}
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(bottom=15.dp)){
        item{Header("Твои результаты","Профиль","🦊",back)}
        item{Card(Modifier.fillMaxWidth().padding(horizontal=15.dp),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(22.dp),elevation=CardDefaults.cardElevation(defaultElevation=6.dp)){Column(Modifier.fillMaxWidth().padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally){FoxMascot(Modifier.size(176.dp));Text("Твой зимний помощник",color=Ink,fontWeight=FontWeight.Bold,fontSize=20.sp);Text("Учись каждый день вместе с лисёнком!",color=SecondaryText,fontSize=12.sp)}}}
        item{Card(Modifier.fillMaxWidth().padding(horizontal=15.dp,vertical=8.dp),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(20.dp)){Column(Modifier.padding(16.dp)){Text("Твой никнейм",color=Ink,fontWeight=FontWeight.Bold);OutlinedTextField(name,{name=it},Modifier.fillMaxWidth(),singleLine=true);Button(onClick={save(name)},Modifier.fillMaxWidth().padding(top=8.dp)){Text("Сохранить никнейм")}}}}
        item{Row(Modifier.fillMaxWidth().padding(15.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){Metric("⭐ "+p.xp,"опыта",Mint,Modifier.weight(1f));Metric("📘 "+p.completed.size,"уроков",Peach,Modifier.weight(1f));Metric("❤️ "+p.favorites.size,"избранное",Color(0xFFFFE6EC),Modifier.weight(1f))}}
        item{Card(Modifier.fillMaxWidth().padding(horizontal=15.dp),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(18.dp)){Column(Modifier.padding(15.dp)){Text("Достижения",color=Ink,fontWeight=FontWeight.Bold,fontSize=17.sp);BadgeRow("🌱","Первый урок",p.completed.isNotEmpty());BadgeRow("📖","10 уроков",p.completed.size>=10);BadgeRow("❤️","10 слов в избранном",p.favorites.size>=10);BadgeRow("🚀","500 XP",p.xp>=500)}}}
        item{OutlinedButton(onClick=settings,Modifier.fillMaxWidth().padding(15.dp)){Icon(Icons.Rounded.Settings,null);Spacer(Modifier.width(7.dp));Text("Настройки")};Text("Прогресс хранится только на телефоне. Интернет и аккаунт не нужны.",Modifier.padding(horizontal=18.dp),color=SecondaryText,fontSize=11.sp)}
    }
}
@Composable private fun BadgeRow(e:String,t:String,unlocked:Boolean){
    Row(Modifier.fillMaxWidth().padding(top=10.dp),verticalAlignment=Alignment.CenterVertically){
        Text(e,fontSize=23.sp);Text(t,Modifier.weight(1f).padding(start=10.dp),color=Ink,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
        Text(if(unlocked)"Открыто" else "Впереди",color=if(unlocked)Green else SecondaryText,fontSize=10.sp)
    }
}

@Composable private fun SettingsScreen(p:ProgressState,back:()->Unit,goal:(Int)->Unit,animations:(Boolean)->Unit,sound:(Boolean)->Unit,reset:()->Unit){
    var value by remember(p.goal){mutableIntStateOf(p.goal)}
    var confirm by remember{mutableStateOf(false)}
    Column(Modifier.fillMaxSize().padding(18.dp)){
        Header("Параметры приложения","Настройки","⚙",back)
        Card(Modifier.fillMaxWidth().padding(top=12.dp),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(18.dp)){Column(Modifier.padding(15.dp)){Text("Ежедневная цель: $value минут",color=Ink,fontWeight=FontWeight.Bold);Slider(value=value.toFloat(),onValueChange={value=it.toInt()},valueRange=5f..30f,steps=4,onValueChangeFinished={goal(value)});Row(verticalAlignment=Alignment.CenterVertically){Text("Анимации",Modifier.weight(1f),color=Ink);Switch(p.animations,animations)};Row(verticalAlignment=Alignment.CenterVertically){Text("Звуковое произношение",Modifier.weight(1f),color=Ink);Switch(p.sound,sound)}}}
        OutlinedButton(onClick={confirm=true},Modifier.fillMaxWidth().padding(top=15.dp)){Text("Сбросить учебный прогресс")}
        Text("English Quest • зимнее издание • офлайн",Modifier.padding(top=15.dp),color=SecondaryText,fontSize=11.sp)
    }
    if(confirm) AlertDialog(onDismissRequest={confirm=false},title={Text("Сбросить прогресс?")},text={Text("Удалятся XP, уроки, избранное и история повторения. Никнейм останется.")},confirmButton={TextButton(onClick={confirm=false;reset()}){Text("Сбросить")}},dismissButton={TextButton(onClick={confirm=false}){Text("Отмена")}})
}
@Composable private fun LessonScreen(lesson:Lesson,animations:Boolean,exit:()->Unit,finish:()->Unit){
    var index by remember(lesson.id){mutableIntStateOf(0)}
    var selected by remember(lesson.id){mutableIntStateOf(-1)}
    var checked by remember(lesson.id){mutableStateOf(false)}
    var correct by remember(lesson.id){mutableIntStateOf(0)}
    val q=lesson.questions[index];val right=selected==q.answer
    Column(Modifier.fillMaxSize().padding(18.dp)){
        Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Color.White),border=BorderStroke(1.dp,Color(0xFFB9D9FF)),shape=RoundedCornerShape(18.dp)){
            Row(Modifier.padding(horizontal=8.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically){
                IconButton(onClick=exit){Icon(Icons.Rounded.Close,"Закрыть",tint=Ink)}
                Column(Modifier.weight(1f)){
                    Text(lesson.level+" • "+lesson.unit,color=Color(0xFF0753A6),fontWeight=FontWeight.ExtraBold,fontSize=10.sp)
                    Text(lesson.title,color=Ink,fontWeight=FontWeight.Bold,fontSize=16.sp)
                }
                Text((index+1).toString()+"/"+lesson.questions.size,color=SecondaryText,fontWeight=FontWeight.Bold)
            }
        }
        val lessonProgress by animateFloatAsState(targetValue=(index+if(checked)1 else 0).toFloat()/lesson.questions.size,animationSpec=tween(durationMillis=if(animations)220 else 0),label="lesson-progress")
        LinearProgressIndicator(progress={lessonProgress},Modifier.fillMaxWidth().padding(vertical=14.dp).height(7.dp),color=Green,trackColor=Mint)
        Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(22.dp),border=BorderStroke(2.dp,Color(0xFFB9D9FF)),elevation=CardDefaults.cardElevation(defaultElevation=6.dp)){
            Column(Modifier.padding(17.dp)){
                Text("❄  ВЫБЕРИ ПЕРЕВОД",color=Green,fontWeight=FontWeight.ExtraBold,fontSize=10.sp,letterSpacing=1.sp)
                Text(q.prompt,color=Ink,fontSize=23.sp,fontWeight=FontWeight.ExtraBold,modifier=Modifier.padding(top=12.dp))
            }
        }
        q.options.forEachIndexed{i,opt->
            val bg=when{checked&&i==q.answer->Mint;checked&&i==selected->Color(0xFFFFE6E6);selected==i->Color(0xFFE6F0FF);else->Color.White}
            Card(Modifier.fillMaxWidth().padding(vertical=5.dp).clickable(enabled=!checked){selected=i},colors=CardDefaults.cardColors(containerColor=bg),shape=RoundedCornerShape(18.dp),border=BorderStroke(1.dp,Color(0xFFD8E9FC)),elevation=CardDefaults.cardElevation(defaultElevation=3.dp)){
                Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Text("ABC"[i].toString(),color=Green,fontWeight=FontWeight.Bold);Text(opt,Modifier.padding(start=13.dp),color=Ink,fontWeight=FontWeight.SemiBold);Spacer(Modifier.weight(1f));if(checked&&i==q.answer)Icon(Icons.Rounded.CheckCircle,null,tint=Green)}
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End){FoxMascot(Modifier.size(88.dp))}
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
        Text("Правильных ответов: $correct",Modifier.align(Alignment.CenterHorizontally).padding(top=8.dp),color=SecondaryText,fontSize=11.sp)
    }
}
