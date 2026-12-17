package com.hydraplus.app;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
public class HydrationFeaturesTest {
    @Test public void beverageContributionsAndUnknownFallback(){assertEquals(240,HydrationMath.effective(300,"Coffee"));assertEquals(330,HydrationMath.effective(300,"Milk"));assertEquals(300,HydrationMath.effective(300,"unknown"));}
    @Test public void quietHoursWrapMidnightAndIncludeStartOnly(){assertTrue(QuietHours.contains(1320,1320,420));assertTrue(QuietHours.contains(60,1320,420));assertFalse(QuietHours.contains(420,1320,420));assertFalse(QuietHours.contains(720,1320,420));assertFalse(QuietHours.contains(720,720,720));}
    @Test public void afterMidnightDefersToSameMorning(){Calendar c=Calendar.getInstance();c.set(2025,0,3,1,15,0);c.set(Calendar.MILLISECOND,0);long next=QuietHours.nextAllowed(c.getTimeInMillis(),true,1320,420);c.set(Calendar.HOUR_OF_DAY,7);c.set(Calendar.MINUTE,0);assertEquals(c.getTimeInMillis(),next);}
    @Test public void weatherMapping(){assertEquals(1,HydrationMath.climateForWeather(34,80));assertEquals(2,HydrationMath.climateForWeather(34,20));assertEquals(3,HydrationMath.climateForWeather(5,50));assertEquals(0,HydrationMath.climateForWeather(18,50));}
    @Test public void streakIncludesYesterdayButBreaksAfterGap(){Calendar c=Calendar.getInstance();c.set(2025,0,3,12,0,0);java.util.Set<String> dates=new java.util.HashSet<>();dates.add("2025-01-01");dates.add("2025-01-02");Streaks streak=Streaks.calculate(dates,c.getTimeInMillis());assertEquals(2,streak.current);assertEquals(2,streak.longest);c.add(Calendar.DAY_OF_YEAR,2);assertEquals(0,Streaks.calculate(dates,c.getTimeInMillis()).current);}
}
