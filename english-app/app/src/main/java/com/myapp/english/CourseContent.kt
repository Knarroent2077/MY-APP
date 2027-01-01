package com.myapp.english

data class Word(val id:String,val en:String,val ru:String,val example:String,val topic:String,val level:String)
data class Question(val prompt:String,val options:List<String>,val answer:Int,val note:String)
data class Lesson(val id:String,val level:String,val unit:String,val title:String,val words:List<Word>,val questions:List<Question>)
data class Grammar(val title:String,val level:String,val rule:String,val formula:String,val examples:List<Pair<String,String>>,val mistake:String)

object CourseContent {
    private data class Seed(val level:String,val unit:String,val topic:String,val entries:List<Pair<String,String>>)
    private val seeds = listOf(
        Seed("START","Первые шаги","Приветствия", listOf("hello" to "привет","goodbye" to "до свидания","please" to "пожалуйста","thanks" to "спасибо","sorry" to "извини")),
        Seed("START","Первые шаги","Знакомство", listOf("name" to "имя","friend" to "друг","age" to "возраст","student" to "ученик","from" to "из")),
        Seed("A1","Базовый словарь","Семья", listOf("mother" to "мама","father" to "папа","sister" to "сестра","brother" to "брат","parents" to "родители")),
        Seed("A1","Базовый словарь","Дом", listOf("kitchen" to "кухня","bedroom" to "спальня","window" to "окно","table" to "стол","chair" to "стул")),
        Seed("A1","Базовый словарь","Еда", listOf("bread" to "хлеб","water" to "вода","apple" to "яблоко","cheese" to "сыр","breakfast" to "завтрак")),
        Seed("A1","Школа и день","Школа", listOf("lesson" to "урок","teacher" to "учитель","book" to "книга","pencil" to "карандаш","homework" to "домашнее задание")),
        Seed("A1","Школа и день","Распорядок", listOf("wake up" to "просыпаться","work" to "работать","study" to "учиться","usually" to "обычно","sometimes" to "иногда")),
        Seed("A1","Школа и день","Время", listOf("today" to "сегодня","tomorrow" to "завтра","yesterday" to "вчера","morning" to "утро","evening" to "вечер")),
        Seed("A2","Повседневная жизнь","Город и транспорт", listOf("station" to "станция","ticket" to "билет","traffic" to "дорожное движение","crossroad" to "перекрёсток","journey" to "поездка")),
        Seed("A2","Повседневная жизнь","Покупки", listOf("price" to "цена","cheap" to "дешёвый","expensive" to "дорогой","receipt" to "чек","change" to "сдача")),
        Seed("A2","Повседневная жизнь","Путешествия", listOf("luggage" to "багаж","airport" to "аэропорт","reservation" to "бронирование","abroad" to "за границей","map" to "карта")),
        Seed("B1","Общение и работа","Мнения", listOf("opinion" to "мнение","although" to "хотя","however" to "однако","suggest" to "предлагать","agree" to "соглашаться")),
        Seed("B1","Общение и работа","Образование", listOf("experience" to "опыт","improve" to "улучшать","opportunity" to "возможность","responsible" to "ответственный","achieve" to "достигать")),
        Seed("B2","Продвинутый английский","Аргументация", listOf("evidence" to "доказательство","despite" to "несмотря на","whereas" to "тогда как","consequently" to "следовательно","assumption" to "предположение")),
        Seed("B2","Продвинутый английский","Точные выражения", listOf("eventually" to "в конечном итоге","reliable" to "надёжный","considerable" to "значительный","maintain" to "поддерживать","approach" to "подход")),
        Seed("C1","Свободное владение","Академическая лексика", listOf("comprehensive" to "всесторонний","interpret" to "интерпретировать","subsequent" to "последующий","significant" to "существенный","perspective" to "точка зрения")),
        Seed("C1","Свободное владение","Оттенки значения", listOf("subtle" to "тонкий","compelling" to "убедительный","ambiguous" to "неоднозначный","underlying" to "лежащий в основе","inevitable" to "неизбежный"))
    )
    val words:List<Word> = seeds.flatMap { s -> s.entries.map { Word(it.first.replace(" ","_"),it.first,it.second,example(it.first),s.topic,s.level) } }
    val lessons:List<Lesson> = seeds.mapIndexed { i,s ->
        val ws=s.entries.map { entry -> words.first { it.en==entry.first && it.level==s.level && it.topic==s.topic } }
        val qs=ws.mapIndexed { n,w ->
            val wrong=ws.filterNot { it.id==w.id }.take(2)
            val opts=when(n%3) { 0 -> listOf(w.ru,wrong[0].ru,wrong[1].ru); 1 -> listOf(wrong[0].ru,w.ru,wrong[1].ru); else -> listOf(wrong[0].ru,wrong[1].ru,w.ru) }
            Question("Как переводится «"+w.en+"»?",opts,opts.indexOf(w.ru),"«"+w.en+"» — "+w.ru+". Пример: "+w.example)
        }
        Lesson("unit_"+i,s.level,s.unit,s.topic,ws,qs)
    }
    private fun example(word:String)=when(word) {
        "hello"->"Hello, Sam!"; "goodbye"->"Goodbye, see you!"; "mother"->"My mother is kind."
        "apple"->"The apple is red."; "study"->"We study English."; "journey"->"The journey takes two hours."
        "opinion"->"In my opinion, it is useful."; "improve"->"Practice will improve your English."
        "reliable"->"This is a reliable source."; "perspective"->"Try another perspective."
        else -> "I can use the word "+word+"."
    }
    val levels=listOf("START","A1","A2","B1","B2","C1")
    val grammar=listOf(
        Grammar("Глагол to be","START / A1","To be означает «быть». Форма зависит от подлежащего.","I am • He/She/It is • You/We/They are",listOf("I am a student." to "Я ученик.","She is happy." to "Она счастлива."),"С I используется am, не is."),
        Grammar("Артикли a / an","A1","Ставятся перед одним исчисляемым предметом, о котором говорим впервые.","a + согласный звук • an + гласный звук",listOf("a book" to "книга","an apple" to "яблоко"),"Выбирай по первому звуку, а не только по букве."),
        Grammar("Present Simple","A1","Привычки, факты и регулярные действия.","I/you/we/they + verb • he/she/it + verb-s",listOf("I play tennis." to "Я играю в теннис.","She plays tennis." to "Она играет в теннис."),"После does основной глагол без -s: Does she play?"),
        Grammar("Present Continuous","A2","Действие происходит сейчас или в текущий период.","am/is/are + verb-ing",listOf("I am reading now." to "Я сейчас читаю."),"Не забывай am/is/are."),
        Grammar("Past Simple","A2","Завершённые действия в прошлом. Правильные глаголы обычно получают -ed.","subject + V2 / verb-ed",listOf("We visited London." to "Мы посетили Лондон.","He went home." to "Он пошёл домой."),"После did используй начальную форму: Did you go?"),
        Grammar("Present Perfect","B1","Связывает прошлое с настоящим: опыт или результат.","have/has + V3",listOf("I have finished my work." to "Я закончил работу."),"Не используй с конкретным завершённым временем yesterday."),
        Grammar("First Conditional","B1","Вероятное условие в будущем.","If + Present Simple, will + verb",listOf("If it rains, we will stay home." to "Если пойдёт дождь, мы останемся дома."),"После if обычно не ставится will."),
        Grammar("Passive Voice","B2","В центре предложения действие или объект, а не исполнитель.","be + V3",listOf("The bridge was built in 1990." to "Мост был построен в 1990 году."),"Согласуй be со временем и подлежащим."),
        Grammar("Third Conditional","C1","Воображаемая ситуация в прошлом.","If + had + V3, would have + V3",listOf("If I had known, I would have helped." to "Если бы я знал, я бы помог."),"Используй had known в условной части.")
    )
}
