package com.hydraplus.app;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Explicit city searches use Open-Meteo with a Nominatim fallback; forecasts use Open-Meteo. */
final class WeatherClient {
    static final class Place {
        final String label; final double latitude, longitude;
        Place(String label,double latitude,double longitude){this.label=label;this.latitude=latitude;this.longitude=longitude;}
    }
    static final class Forecast {
        final double temperature, humidity;
        Forecast(double temperature,double humidity){this.temperature=temperature;this.humidity=humidity;}
    }
    static String primaryTerm(String query){return query.trim().split(",",2)[0].trim();}
    static String regionTerm(String query){String[] parts=query.trim().split(",",2);return parts.length>1?parts[1].trim().toLowerCase(Locale.ROOT):"";}
    private static String request(String address) throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(address).openConnection();c.setConnectTimeout(10000);c.setReadTimeout(10000);
        c.setRequestProperty("User-Agent","HydraPlus/1.7 (https://github.com/SaintM254/Hydra-)");
        try{if(c.getResponseCode()!=200)throw new IOException("Service unavailable");try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(out.size()+n>524288)throw new IOException("Response too large");out.write(b,0,n);}return out.toString("UTF-8");}}finally{c.disconnect();}
    }
    static List<Place> search(String query) throws Exception {
        String term=primaryTerm(query);if(term.length()<2)throw new IllegalArgumentException("Enter at least two letters.");
        List<Place> places=new ArrayList<>();
        try{
            String url="https://geocoding-api.open-meteo.com/v1/search?count=20&language=en&format=json&name="+URLEncoder.encode(term,"UTF-8");
            JSONArray items=new JSONObject(request(url)).optJSONArray("results");if(items!=null)for(int i=0;i<items.length();i++){JSONObject o=items.optJSONObject(i);if(o==null||!o.has("latitude")||!o.has("longitude"))continue;String name=o.optString("name",""),region=o.optString("admin1",""),country=o.optString("country","");String label=name+(region.isEmpty()||region.equalsIgnoreCase(name)?"":", "+region)+(country.isEmpty()||country.equalsIgnoreCase(region)?"":", "+country);places.add(new Place(label,o.getDouble("latitude"),o.getDouble("longitude")));}
        }catch(Exception e){ /* Try the second provider on an error or empty result. */ }
        if(places.isEmpty()){
            try{String url="https://nominatim.openstreetmap.org/search?format=jsonv2&limit=10&addressdetails=1&q="+URLEncoder.encode(query.trim(),"UTF-8");JSONArray items=new JSONArray(request(url));for(int i=0;i<items.length();i++){JSONObject o=items.optJSONObject(i);if(o!=null)places.add(new Place(o.optString("display_name","Location"),o.getDouble("lat"),o.getDouble("lon")));}}
            catch(Exception e){throw e;}
        }
        String region=regionTerm(query);if(!region.isEmpty())java.util.Collections.sort(places,(a,b)->Boolean.compare(!a.label.toLowerCase(Locale.ROOT).contains(region),!b.label.toLowerCase(Locale.ROOT).contains(region)));
        return places;
    }
    static Forecast forecast(double lat,double lon) throws Exception {
        String url=String.format(Locale.US,"https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,relative_humidity_2m",lat,lon);
        JSONObject current=new JSONObject(request(url)).getJSONObject("current");double t=current.getDouble("temperature_2m"),h=current.getDouble("relative_humidity_2m");if(Double.isNaN(t)||Double.isInfinite(t)||Double.isNaN(h)||Double.isInfinite(h))throw new IOException("Invalid weather data");return new Forecast(t,h);
    }
    private WeatherClient(){}
}
