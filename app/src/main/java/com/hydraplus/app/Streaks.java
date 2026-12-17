package com.hydraplus.app;
import java.text.SimpleDateFormat;
import java.util.*;
final class Streaks {
    final int current, longest;
    Streaks(int current,int longest){this.current=current;this.longest=longest;}
    static String day(long time){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date(time));}
    static Streaks calculate(Set<String> completed,long now){
        ArrayList<String> days=new ArrayList<>(completed);Collections.sort(days);int max=0,run=0;String previous=null;
        SimpleDateFormat format=new SimpleDateFormat("yyyy-MM-dd",Locale.US);format.setLenient(false);
        for(String day:days){try{Calendar date=Calendar.getInstance();date.setTime(format.parse(day));date.add(Calendar.DAY_OF_YEAR,-1);run=day(date.getTimeInMillis()).equals(previous)?run+1:1;max=Math.max(max,run);previous=day;}catch(Exception ignored){}}
        Calendar cursor=Calendar.getInstance();cursor.setTimeInMillis(now);if(!completed.contains(day(cursor.getTimeInMillis())))cursor.add(Calendar.DAY_OF_YEAR,-1);
        int current=0;while(completed.contains(day(cursor.getTimeInMillis()))){current++;cursor.add(Calendar.DAY_OF_YEAR,-1);}return new Streaks(current,max);
    }
}
