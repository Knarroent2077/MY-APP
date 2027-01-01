package com.myapp.english

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape

private data class SentenceTask(val prompt:String,val tiles:List<String>,val answer:String,val rule:String)
private val sentenceTasks=listOf(
    SentenceTask("Я изучаю английский каждый день.",listOf("English","study","I","every","day"),"I study English every day.","В Present Simple порядок слов: подлежащее + глагол + дополнение + обстоятельство."),
    SentenceTask("Она любит музыку.",listOf("music","likes","She","like","the"),"She likes music.","После he, she, it в Present Simple к смысловому глаголу обычно добавляется -s."),
    SentenceTask("Мы сейчас читаем книгу.",listOf("are","book","We","reading","a"),"We are reading a book.","Present Continuous: am/is/are + глагол с окончанием -ing."),
    SentenceTask("Вчера они посетили музей.",listOf("visited","museum","They","yesterday","the"),"They visited the museum yesterday.","Past Simple описывает завершённое действие в прошлом."),
    SentenceTask("Ты говоришь по-английски?",listOf("English","you","Do","speak"),"Do you speak English?","Вопрос в Present Simple: Do + подлежащее + начальная форма глагола."),
    SentenceTask("Я не смотрю телевизор.",listOf("watch","I","don't","TV"),"I don't watch TV.","Отрицание в Present Simple: don't + начальная форма глагола.")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SentenceTrainerScreen(){
    var index by remember { mutableIntStateOf(0) }
    var selected by remember(index) { mutableStateOf(emptyList<String>()) }
    var checked by remember(index) { mutableStateOf(false) }
    val task=sentenceTasks[index]
    val correct=selected.joinToString(" ")==task.answer
    LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
        item {
            Text("КОНСТРУКТОР ПРЕДЛОЖЕНИЙ",color=Color(0xFF35A98B),fontWeight=FontWeight.Bold,fontSize=11.sp)
            Text("Собери предложение",color=Color(0xFF203047),fontSize=23.sp,fontWeight=FontWeight.ExtraBold)
            Text("Переведи на английский:",color=Color(0xFF607080))
            Card(colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(18.dp)){
                Text(task.prompt,Modifier.padding(18.dp),color=Color(0xFF203047),fontSize=19.sp,fontWeight=FontWeight.Bold)
            }
        }
        item {
            Card(Modifier.fillMaxWidth().heightIn(min=82.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFFEAF2FF)),shape=RoundedCornerShape(16.dp)){
                Column(Modifier.padding(12.dp)){
                    Text(if(selected.isEmpty())"Нажимай на слова в правильном порядке" else selected.joinToString(" "),color=Color(0xFF203047),fontSize=17.sp)
                    if(checked) Text(if(correct)"Отлично! Верный порядок." else "Правильный вариант: ${task.answer}",color=if(correct)Color(0xFF35A98B) else Color(0xFFB36B35),fontWeight=FontWeight.Bold)
                }
            }
        }
        item {
            FlowRow(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                task.tiles.forEach { word ->
                    if(word !in selected) AssistChip(onClick={if(!checked)selected=selected+word},label={Text(word)})
                }
            }
        }
        item {
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                OutlinedButton(onClick={selected=emptyList();checked=false},modifier=Modifier.weight(1f)){Text("Очистить")}
                Button(onClick={if(checked){index=(index+1)%sentenceTasks.size}else checked=true},enabled=selected.isNotEmpty(),modifier=Modifier.weight(1f)){Text(if(checked)"Далее" else "Проверить")}
            }
        }
        if(checked) item { Text(task.rule,color=Color(0xFF607080),fontSize=13.sp) }
        item { Text("Упражнение ${index+1} из ${sentenceTasks.size}",color=Color(0xFF607080),fontSize=11.sp) }
    }
}
