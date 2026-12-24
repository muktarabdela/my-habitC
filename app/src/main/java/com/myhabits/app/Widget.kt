package com.myhabits.app
import android.app.*
import android.appwidget.*
import android.content.*
import android.widget.RemoteViews
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import java.time.LocalDate
class Widget:AppWidgetProvider(){companion object{const val ACTION="com.myhabits.app.COMPLETE";fun refresh(c:Context){val m=AppWidgetManager.getInstance(c);c.sendBroadcast(Intent(c,Widget::class.java).setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE).putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS,m.getAppWidgetIds(android.content.ComponentName(c,Widget::class.java))))}}
 override fun onUpdate(c:Context,m:AppWidgetManager,ids:IntArray){val result=goAsync();CoroutineScope(Dispatchers.IO).launch{try{val dao=DB.get(c).dao();val h=dao.habits().first();val a=dao.activities().first();val d=LocalDate.now();for(id in ids){val v=RemoteViews(c.packageName,R.layout.widget);v.setTextViewText(R.id.heading,"My Habits · $d");v.removeAllViews(R.id.list);val list=h.filter{Rules.scheduled(it,d)};if(list.isEmpty()){val row=RemoteViews(c.packageName,R.layout.widget_row);row.setTextViewText(R.id.name,"No habits scheduled");v.addView(R.id.list,row)};for(item in list){val row=RemoteViews(c.packageName,R.layout.widget_row);val p=a.firstOrNull{it.habitId==item.id&&it.date==d.toEpochDay()}?.progress?:0;row.setTextViewText(R.id.name,"${item.emoji}  ${item.name}");row.setTextViewText(R.id.done,(if(p>=item.target)"✓" else "○")+if(item.type=="NUMBER")"  $p/${item.target}" else "");val intent=Intent(c,Widget::class.java).setAction(ACTION).putExtra("id",item.id);val pi=PendingIntent.getBroadcast(c,item.id.toInt(),intent,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE);row.setOnClickPendingIntent(R.id.done,pi);v.addView(R.id.list,row)};m.updateAppWidget(id,v)}}finally{result.finish()}}}
 override fun onReceive(c:Context,i:Intent){super.onReceive(c,i);if(i.action==ACTION){val result=goAsync();CoroutineScope(Dispatchers.IO).launch{try{val dao=DB.get(c).dao();val h=dao.allHabits().firstOrNull{it.id==i.getLongExtra("id",-1)};if(h!=null){val d=LocalDate.now();val p=dao.progress(h.id,d.toEpochDay())?:0;dao.change(h,d,if(h.type=="CHECK"&&p>=h.target)-1 else 1)};refresh(c)}finally{result.finish()}}}else if(i.action==Intent.ACTION_DATE_CHANGED||i.action==Intent.ACTION_TIMEZONE_CHANGED)refresh(c)}
}
