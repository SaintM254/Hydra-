package com.hydraplus.app;
import java.util.Calendar;
final class QuietHours {
    static boolean contains(int minute,int start,int end){
        if(start==end)return false;
        return start<end ? minute>=start&&minute<end : minute>=start||minute<end;
    }
    static long nextAllowed(long millis,boolean enabled,int start,int end){
        if(!enabled)return millis;
        Calendar c=Calendar.getInstance();c.setTimeInMillis(millis);
        int minute=c.get(Calendar.HOUR_OF_DAY)*60+c.get(Calendar.MINUTE);
        if(!contains(minute,start,end))return millis;
        if(start>end&&minute>=start)c.add(Calendar.DAY_OF_YEAR,1);
        c.set(Calendar.HOUR_OF_DAY,end/60);c.set(Calendar.MINUTE,end%60);c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);
        return c.getTimeInMillis();
    }
    private QuietHours(){}
}
