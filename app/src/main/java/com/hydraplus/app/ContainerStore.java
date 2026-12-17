package com.hydraplus.app;

import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

/** Owns the persisted container list and its default, including legacy size-only preferences. */
final class ContainerStore {
    private final SharedPreferences prefs;
    ContainerStore(SharedPreferences prefs){this.prefs=prefs;}
    JSONArray all(){
        try{
            if(prefs.contains("containers"))return new JSONArray(prefs.getString("containers","[]"));
            JSONArray a=new JSONArray();String[] names={"Glass","Bottle","Flask","Large Bottle"};String[] icons={"glass","bottle","flask","bottle"};int[] sizes={250,350,500,750};
            for(int i=0;i<names.length;i++){JSONObject o=new JSONObject();o.put("name",names[i]);o.put("ml",sizes[i]);o.put("icon",icons[i]);a.put(o);}prefs.edit().putString("containers",a.toString()).apply();return a;
        }catch(Exception e){return new JSONArray();}
    }
    int defaultIndex(JSONArray a){
        if(prefs.contains("default_container")){int index=prefs.getInt("default_container",-1);return index>=0&&index<a.length()?index:-1;}
        int size=prefs.getInt("bottle",350);for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&o.optInt("ml")==size)return i;}return -1;
    }
    void select(JSONArray a,int index){JSONObject item=a.optJSONObject(index);if(item!=null)prefs.edit().putInt("default_container",index).putInt("bottle",item.optInt("ml",350)).apply();}
    void save(JSONArray a,int index,JSONObject item) throws org.json.JSONException {
        int active=defaultIndex(a);if(index<0)a.put(item);else a.put(index,item);
        SharedPreferences.Editor e=prefs.edit().putString("containers",a.toString());if(index==active&&index>=0)e.putInt("default_container",active).putInt("bottle",item.optInt("ml",350));e.apply();
    }
    static int afterRemoval(int active,int removed,int remaining){if(active<0||remaining==0)return -1;if(active==removed)return Math.min(removed,remaining-1);return active>removed?active-1:active;}
    void remove(JSONArray a,int index){int old=defaultIndex(a);a.remove(index);int next=afterRemoval(old,index,a.length());SharedPreferences.Editor e=prefs.edit().putString("containers",a.toString()).putInt("default_container",next);if(next>=0)e.putInt("bottle",a.optJSONObject(next).optInt("ml",350));else if(old==index)e.putInt("bottle",350);e.apply();}
}
