package com.myhabits.app

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.time.*
import java.time.temporal.TemporalAdjusters

@Entity data class Habit(@PrimaryKey(autoGenerate=true) val id:Long=0,val name:String,val emoji:String="🎯",val type:String="CHECK",val target:Int=1,val schedule:String="DAILY",val days:String="1,2,3,4,5,6,7",val weekly:Int=3,val created:Long=LocalDate.now().toEpochDay(),val sort:Int=0)
@Entity(primaryKeys=["habitId","date"],foreignKeys=[ForeignKey(entity=Habit::class,parentColumns=["id"],childColumns=["habitId"],onDelete=ForeignKey.CASCADE)]) data class Activity(val habitId:Long,val date:Long,val progress:Int)
@Entity data class Preference(@PrimaryKey val key:String,val value:String)
@Dao interface Dao {
 @Query("SELECT * FROM Habit ORDER BY sort,id") fun habits():Flow<List<Habit>>
 @Query("SELECT * FROM Habit ORDER BY sort,id") suspend fun allHabits():List<Habit>
 @Query("SELECT * FROM Activity") fun activities():Flow<List<Activity>>
 @Query("SELECT * FROM Activity") suspend fun allActivities():List<Activity>
 @Query("SELECT * FROM Preference WHERE `key`='sorting'") fun sorting():Flow<String?>
 @Query("SELECT progress FROM Activity WHERE habitId=:id AND date=:day") suspend fun progress(id:Long,day:Long):Int?
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun save(h:Habit):Long
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun save(a:Activity)
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun save(p:Preference)
 @Delete suspend fun delete(h:Habit)
 @Transaction suspend fun change(h:Habit,day:LocalDate,delta:Int){ if(day.isAfter(LocalDate.now())||!Rules.scheduled(h,day))return; val old=progress(h.id,day.toEpochDay())?:0; save(Activity(h.id,day.toEpochDay(),(old+delta).coerceIn(0,h.target))) }
}
@Database(entities=[Habit::class,Activity::class,Preference::class],version=1,exportSchema=false) abstract class DB:RoomDatabase(){abstract fun dao():Dao
 companion object { @Volatile private var instance:DB?=null
 fun get(c:Context):DB=instance?:synchronized(this){instance?:Room.databaseBuilder(c.applicationContext,DB::class.java,"habits.db").addCallback(object:Callback(){override fun onCreate(db:androidx.sqlite.db.SupportSQLiteDatabase){super.onCreate(db); listOf("Prayer","Exercise","Reading","Discomfort").forEachIndexed{i,n->db.execSQL("INSERT INTO Habit(name,emoji,type,target,schedule,days,weekly,created,sort) VALUES(?,?,?,?,?,?,?,?,?)",arrayOf(n,listOf("🤲","💪","📖","🔥")[i],if(i==3)"NUMBER" else "CHECK",if(i==3)10 else 1,"DAILY","1,2,3,4,5,6,7",3,LocalDate.now().toEpochDay(),i))}}}).build().also{instance=it}} }
}
object Rules {
 fun scheduled(h:Habit,d:LocalDate)=d.toEpochDay()>=h.created && (h.schedule!="DAYS"||d.dayOfWeek.value.toString() in h.days.split(","))
 fun done(h:Habit,a:List<Activity>,d:LocalDate)= (a.firstOrNull{it.habitId==h.id&&it.date==d.toEpochDay()}?.progress?:0)>=h.target
 fun week(d:LocalDate)=d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
 fun range(a:LocalDate,b:LocalDate)=generateSequence(a){it.plusDays(1)}.takeWhile{!it.isAfter(b)}.toList()
 fun streak(h:Habit,a:List<Activity>,today:LocalDate=LocalDate.now()):Pair<Int,Int>{var cur=0;var best=0
 if(h.schedule=="WEEKLY"){var w=week(LocalDate.ofEpochDay(h.created));val end=week(today);while(w<=end){val success=range(w,w.plusDays(6)).count{done(h,a,it)}>=h.weekly;if(success)cur++ else if(w<end)cur=0;best=maxOf(best,cur);w=w.plusWeeks(1)}}else{for(d in range(LocalDate.ofEpochDay(h.created),today).filter{scheduled(h,it)}){if(done(h,a,d))cur++ else if(d<today)cur=0;best=maxOf(best,cur)}};return cur to best }
 fun percent(h:Habit,a:List<Activity>,start:LocalDate,end:LocalDate):Int{if(end<start)return 0;val dates=range(maxOf(start,LocalDate.ofEpochDay(h.created)),end);if(h.schedule=="WEEKLY"){val weeks=dates.map{week(it)}.distinct();return if(weeks.isEmpty())0 else weeks.count{w->range(w,w.plusDays(6)).count{done(h,a,it)}>=h.weekly}*100/weeks.size};val s=dates.filter{scheduled(h,it)};return if(s.isEmpty())0 else s.count{done(h,a,it)}*100/s.size}
}
