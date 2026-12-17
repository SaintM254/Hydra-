package com.hydraplus.app;
/** Rules for accepting cached or newly acquired foreground location fixes. */
final class LocationFixRules {
    static boolean fresh(long now,long timestamp,long maxAge){return timestamp>0&&timestamp<=now+30000&&now-timestamp<=maxAge;}
    static boolean valid(double lat,double lon){return !Double.isNaN(lat)&&!Double.isInfinite(lat)&&!Double.isNaN(lon)&&!Double.isInfinite(lon)&&lat>=-90&&lat<=90&&lon>=-180&&lon<=180;}
    static boolean allowed(String provider,boolean fine){return !"gps".equals(provider)||fine;}
    private LocationFixRules(){}
}
