package com.myhabits.app
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
class RulesTest {
 @Test fun daily(){val d=LocalDate.of(2026,12,21);val h=Habit(id=1,name="Test",created=d.toEpochDay());val a=(0L..2L).map{Activity(1,d.plusDays(it).toEpochDay(),1)};assertEquals(3,Rules.streak(h,a,d.plusDays(2)).first);assertEquals(100,Rules.percent(h,a,d,d.plusDays(2)))}
 @Test fun numerical(){val d=LocalDate.now();val h=Habit(id=1,name="Test",target=10);assertFalse(Rules.done(h,listOf(Activity(1,d.toEpochDay(),9)),d))}
}
