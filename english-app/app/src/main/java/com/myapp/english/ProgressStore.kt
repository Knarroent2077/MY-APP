package com.myapp.english

import android.content.Context
import java.time.LocalDate

data class ProgressState(
    val name:String,val xp:Int,val completed:Set<String>,val favorites:Set<String>,val reviewed:Set<String>,
    val lastDate:String,val streak:Int,val goal:Int,val animations:Boolean,val sound:Boolean
)

class ProgressStore(context:Context) {
    private val p=context.getSharedPreferences("english_quest_v3",Context.MODE_PRIVATE)
    fun load()=ProgressState(
        p.getString("name","Ученик")?:"Ученик",p.getInt("xp",0),
        p.getStringSet("completed",emptySet())?.toSet()?:emptySet(),
        p.getStringSet("favorites",emptySet())?.toSet()?:emptySet(),
        p.getStringSet("reviewed",emptySet())?.toSet()?:emptySet(),
        p.getString("last_date","")?:"",p.getInt("streak",0),p.getInt("goal",10),
        p.getBoolean("animations",true),p.getBoolean("sound",true)
    )
    fun saveName(v:String){p.edit().putString("name",v.trim().ifBlank{"Ученик"}).apply()}
    fun favorite(id:String){val s=load().favorites.toMutableSet();if(!s.add(id))s.remove(id);p.edit().putStringSet("favorites",s).apply()}
    fun reviewed(id:String){val s=load().reviewed.toMutableSet().apply{add(id)};p.edit().putStringSet("reviewed",s).apply()}
    fun goal(v:Int){p.edit().putInt("goal",v.coerceIn(5,30)).apply()}
    fun animations(v:Boolean){p.edit().putBoolean("animations",v).apply()}
    fun sound(v:Boolean){p.edit().putBoolean("sound",v).apply()}
    fun complete(id:String,today:LocalDate=LocalDate.now()){
        val old=load();val done=old.completed.toMutableSet();val fresh=done.add(id)
        val prev=runCatching{LocalDate.parse(old.lastDate)}.getOrNull()
        val streak=when{prev==today->old.streak;prev==today.minusDays(1)->old.streak+1;else->1}
        p.edit().putStringSet("completed",done).putInt("xp",old.xp+if(fresh)25 else 0)
            .putString("last_date",today.toString()).putInt("streak",streak).apply()
    }
    fun reset(){val n=load().name;p.edit().clear().putString("name",n).apply()}
}

object ReviewScheduler {
    fun intervalDays(streak:Int)=when{streak<=0->0L;streak==1->1L;streak==2->3L;streak==3->7L;streak==4->14L;else->30L}
    fun due(last:LocalDate?,streak:Int,today:LocalDate=LocalDate.now()):Boolean =
        last==null || streak<=0 || !today.isBefore(last.plusDays(intervalDays(streak)))
}
