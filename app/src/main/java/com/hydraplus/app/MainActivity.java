package com.hydraplus.app;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.text.*;
import java.util.*;

public class MainActivity extends Activity {
    private final int BLUE=Color.rgb(36,59,255), CORAL=Color.rgb(255,107,61), WHITE=Color.WHITE, INK=Color.rgb(13,16,32), MUTED=Color.rgb(109,115,139), SURFACE=Color.rgb(247,248,252);
    private android.content.SharedPreferences p;
    private LinearLayout root, upper, sheet, content;
    private int tab=0, amount=350, period=0;
    private boolean pendingEnable=false;
    private final String[] icons={"◉","◴","♧","⬡"};
    int dp(float x){return (int)(getResources().getDisplayMetrics().density*x+.5f);}
    GradientDrawable bg(int color,float radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(android.graphics.Typeface.create("sans-serif-black",android.graphics.Typeface.NORMAL));t.setIncludeFontPadding(true);return t;}
    void pad(View v,int a,int b,int c,int d){v.setPadding(dp(a),dp(b),dp(c),dp(d));}
    LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));}
    void space(LinearLayout l,int h){l.addView(new View(this),lp(1,h));}
    TextView button(String s,int size,int color,int background){TextView t=text(s,size,color,true);t.setGravity(Gravity.CENTER);t.setBackground(bg(background,50));return t;}
    @Override public void onCreate(Bundle b){super.onCreate(b); p=getSharedPreferences(ReminderReceiver.PREFS,0); amount=p.getInt("bottle",350); ReminderReceiver.channel(this); render();}
    private int goal(){return p.getInt("goal",2800);}
    private String vol(int ml){return p.getBoolean("oz",false)?String.format(Locale.US,"%.1f oz",ml/29.5735):String.format(Locale.US,"%,dml",ml);}
    private String litres(int ml){return p.getBoolean("oz",false)?String.format(Locale.US,"%.1f oz",ml/29.5735):String.format(Locale.US,"%.2fL",ml/1000f);}
    private JSONArray logs(){try{return new JSONArray(p.getString("logs","[]"));}catch(Exception e){return new JSONArray();}}
    private boolean sameDay(long a,long b){Calendar x=Calendar.getInstance(),y=Calendar.getInstance();x.setTimeInMillis(a);y.setTimeInMillis(b);return x.get(Calendar.YEAR)==y.get(Calendar.YEAR)&&x.get(Calendar.DAY_OF_YEAR)==y.get(Calendar.DAY_OF_YEAR);}
    private int total(long day){int n=0;JSONArray a=logs();for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&sameDay(day,o.optLong("time")))n+=o.optInt("amount");}return n;}
    private void add(){JSONArray a=logs();try{JSONObject o=new JSONObject();o.put("time",System.currentTimeMillis());o.put("amount",amount);a.put(o);p.edit().putString("logs",a.toString()).apply();}catch(JSONException ignored){} render();}
    private void render(){
        root=col();root.setBackgroundColor(BLUE);pad(root,10,0,10,10);setContentView(root);
        upper=col();root.addView(upper,lp(-1,-2));
        if(tab==0) homeTop(); else if(tab==1) historyTop(); else if(tab==2) notificationsTop(); else settingsTop();
        sheet=col();sheet.setBackground(bg(SURFACE,34));pad(sheet,18,18,18,12);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,0,1);root.addView(sheet,sp);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.setClipToPadding(false);sheet.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));content=col();scroll.addView(content);
        if(tab==0)homeSheet();else if(tab==1)historySheet();else if(tab==2)notificationsSheet();else settingsSheet();
        nav();
    }
    private void header(String title){TextView t=text(title,30,WHITE,true);pad(t,10,14,0,15);upper.addView(t);}
    private void homeTop(){
        FrameLayout hero=new FrameLayout(this);
        int heroHeight=Math.max(280, Math.min(460, (int)(getResources().getDisplayMetrics().heightPixels/getResources().getDisplayMetrics().density*.50f)));
        upper.addView(hero,lp(-1,heroHeight));
        // Draw the number first so the transparent bottle is genuinely layered over it.
        View progress=new View(this){
            final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas canvas){
                String value=Math.round(total(System.currentTimeMillis())*100f/goal())+"%";
                paint.setColor(CORAL);paint.setTypeface(Typeface.create("sans-serif-black",Typeface.NORMAL));
                paint.setTextSize(getWidth()*.45f);
                float maxWidth=getWidth()*.77f;
                if(paint.measureText(value)>maxWidth)paint.setTextSize(paint.getTextSize()*maxWidth/paint.measureText(value));
                canvas.drawText(value,getWidth()-dp(8)-paint.measureText(value),getHeight()*.72f,paint);
            }
        };
        hero.addView(progress,new FrameLayout.LayoutParams(-1,-1));
        ImageView bottle=new ImageView(this);bottle.setImageResource(R.drawable.bottle);bottle.setScaleType(ImageView.ScaleType.FIT_CENTER);
        FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams((int)(getResources().getDisplayMetrics().widthPixels*.37f),-1,Gravity.LEFT|Gravity.CENTER_VERTICAL);bp.leftMargin=dp(3);bp.topMargin=dp(35);bp.bottomMargin=dp(8);hero.addView(bottle,bp);
        TextView completed=text("Completed",17,WHITE,false);FrameLayout.LayoutParams cp=new FrameLayout.LayoutParams(-2,-2,Gravity.RIGHT|Gravity.BOTTOM);cp.rightMargin=dp(12);cp.bottomMargin=dp(38);hero.addView(completed,cp);
        TextView action=text("DO  ›",15,0xffbdc4ff,true);FrameLayout.LayoutParams ap=new FrameLayout.LayoutParams(-2,-2,Gravity.RIGHT|Gravity.TOP);ap.rightMargin=dp(12);ap.topMargin=heroHeight/3;hero.addView(action,ap);action.setContentDescription("Choose amount to add");action.setOnClickListener(v->sheet.requestFocus());
        LinearLayout stats=row();pad(stats,12,0,0,16);upper.addView(stats);metric(stats,"✦  "+litres(goal()),"Daily goal",WHITE);metric(stats,"▣  "+vol(total(System.currentTimeMillis())),"Consumed",0xffffa0a2);
    }
    private void metric(LinearLayout parent,String val,String label,int color){LinearLayout m=col();parent.addView(m,new LinearLayout.LayoutParams(0,-2,1));m.addView(text(val,18,color,true));m.addView(text("     "+label,11,0xffd4d9ff,false));}
    private void homeSheet(){
        LinearLayout r=row();content.addView(r);
        TextView n=text(vol(amount),48,Color.BLACK,true);n.setSingleLine(true);r.addView(n,new LinearLayout.LayoutParams(0,-2,1));
        TextView add=button("+  Add",18,INK,WHITE);add.setElevation(dp(2));r.addView(add,lp(100,46));add.setOnClickListener(v->add());
        space(content,14);
        IntakeSelector selector=new IntakeSelector(n);content.addView(selector,lp(-1,72));
        LinearLayout ticks=row();for(String label:new String[]{"50","300","550","750","1,000"}){TextView t=text(label,11,MUTED,false);t.setGravity(Gravity.CENTER);ticks.addView(t,new LinearLayout.LayoutParams(0,-2,1));}content.addView(ticks);
    }
    private class IntakeSelector extends View {
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);private final TextView value;
        IntakeSelector(TextView value){super(MainActivity.this);this.value=value;setContentDescription("Intake amount, swipe or tap to select between 50 and 1000 millilitres");setFocusable(true);}
        @Override protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight(),step=w/20f;
            for(int i=0;i<20;i++){float barHeight=dp(14)+i*dp(1.8f);float x=step*(i+.5f);paint.setColor(50+i*50<=amount?INK:0xffbcbfce);float half=Math.min(dp(5),step*.32f);c.drawRoundRect(x-half,h-barHeight-dp(5),x+half,h-dp(5),half,half,paint);}}
        @Override public boolean onTouchEvent(android.view.MotionEvent event){if(event.getAction()==MotionEvent.ACTION_DOWN||event.getAction()==MotionEvent.ACTION_MOVE||event.getAction()==MotionEvent.ACTION_UP){int index=Math.max(0,Math.min(19,(int)(event.getX()/Math.max(1,getWidth())*20)));amount=50+index*50;value.setText(vol(amount));invalidate();if(event.getAction()==MotionEvent.ACTION_UP)performClick();return true;}return super.onTouchEvent(event);}
        @Override public boolean performClick(){super.performClick();return true;}
    }
    private void historyTop(){LinearLayout h=row();pad(h,10,12,10,8);upper.addView(h);h.addView(text("History",30,WHITE,true),new LinearLayout.LayoutParams(0,-2,1));for(int i=0;i<3;i++){final int j=i;TextView b=button(new String[]{"Week","Month","Year"}[i],12,i==period?INK:WHITE,i==period?WHITE:0x556f7fff);h.addView(b,lp(55,34));b.setOnClickListener(v->{period=j;render();});}
        Chart chart=new Chart();upper.addView(chart,lp(-1,150));LinearLayout stats=row();pad(stats,12,4,0,15);upper.addView(stats);int days=period==0?7:period==1?30:365;int sum=0,hit=0;Calendar c=Calendar.getInstance();for(int i=0;i<days;i++){int v=total(c.getTimeInMillis());sum+=v;if(v>=goal())hit++;c.add(Calendar.DAY_OF_YEAR,-1);}metric(stats,litres(sum/days),"Daily avg",WHITE);metric(stats,Math.round(hit*100f/days)+"%","Goal rate",WHITE);
    }
    private class Chart extends View {Paint paint=new Paint(3);Chart(){super(MainActivity.this);}protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight(), base=h-dp(25), max=goal()*1.4f;paint.setTextSize(dp(10));paint.setColor(0xffd2d8ff);c.drawText("Goal: "+litres(goal()),w-dp(100),dp(15),paint);float gy=base-(base-dp(25))*goal()/max;paint.setStrokeWidth(dp(1));paint.setPathEffect(new DashPathEffect(new float[]{dp(5),dp(4)},0));c.drawLine(dp(8),gy,w-dp(8),gy,paint);paint.setPathEffect(null);Calendar cal=Calendar.getInstance();for(int i=0;i<7;i++){cal=Calendar.getInstance();cal.add(Calendar.DAY_OF_YEAR,-6+i);int val=total(cal.getTimeInMillis());float x=(i+.5f)*w/7, bh=(base-dp(25))*Math.min(val/max,1);paint.setColor(val>=goal()?CORAL:0xffcbd2ff);if(val>0)c.drawRoundRect(x-dp(12),base-bh,x+dp(12),base,dp(12),dp(12),paint);paint.setColor(0xffd2d8ff);String label=new SimpleDateFormat("EEEEE",Locale.getDefault()).format(cal.getTime());c.drawText(label,x-dp(4),h-dp(5),paint);}}}
    private void section(String title){TextView t=text(title,14,0xff444b63,true);pad(t,0,4,0,8);content.addView(t);}
    private void historySheet(){JSONArray a=logs();if(a.length()==0){section("Today");content.addView(text("No water logged yet. Add a drink to see your history here.",14,MUTED,false));return;}String last="";long now=System.currentTimeMillis();Calendar y=Calendar.getInstance();y.add(Calendar.DAY_OF_YEAR,-1);for(int i=a.length()-1;i>=0;i--){JSONObject o=a.optJSONObject(i);if(o==null)continue;long time=o.optLong("time");String group=sameDay(time,now)?"Today":sameDay(time,y.getTimeInMillis())?"Yesterday":new SimpleDateFormat("MMM d, yyyy",Locale.getDefault()).format(new Date(time));if(!group.equals(last)){space(content,8);section(group);last=group;}LinearLayout r=row();pad(r,0,5,0,5);content.addView(r);r.addView(iconBubble("♧"),lp(38,38));LinearLayout labels=col();pad(labels,12,0,0,0);r.addView(labels,new LinearLayout.LayoutParams(0,-2,1));labels.addView(text(vol(o.optInt("amount")),18,INK,true));labels.addView(text(new SimpleDateFormat("hh:mm a",Locale.getDefault()).format(new Date(time)),12,MUTED,false));final int index=i;TextView edit=text("✎",20,MUTED,false);r.addView(edit);edit.setOnClickListener(v->editLog(index));}}
    private void editLog(int index){JSONArray a=logs();JSONObject o=a.optJSONObject(index);if(o==null)return;EditText input=new EditText(this);input.setInputType(2);input.setText(String.valueOf(o.optInt("amount")));new AlertDialog.Builder(this).setTitle("Edit intake (ml)").setView(input).setPositiveButton("Save",(d,w)->{try{int n=Integer.parseInt(input.getText().toString());if(n>0&&n<=10000){o.put("amount",n);p.edit().putString("logs",a.toString()).apply();render();}}catch(Exception ignored){}}).setNeutralButton("Delete",(d,w)->{a.remove(index);p.edit().putString("logs",a.toString()).apply();render();}).setNegativeButton("Cancel",null).show();}
    private TextView iconBubble(String s){TextView t=text(s,20,INK,false);t.setGravity(Gravity.CENTER);t.setBackground(bg(0xffe9ebf3,50));return t;}
    private void notificationsTop(){LinearLayout h=row();pad(h,10,12,10,15);upper.addView(h);h.addView(text("Notifications",30,WHITE,true),new LinearLayout.LayoutParams(0,-2,1));TextView clear=button("Clear",14,WHITE,0x666f7fff);h.addView(clear,lp(65,36));clear.setOnClickListener(v->{p.edit().remove("notifications").apply();render();});LinearLayout card=col();card.setBackground(bg(0x556f7fff,20));pad(card,16,12,16,14);upper.addView(card);LinearLayout r=row();card.addView(r);r.addView(text("Smart Reminders",18,WHITE,true),new LinearLayout.LayoutParams(0,-2,1));r.addView(toggle());space(card,12);View line=new View(this);line.setBackgroundColor(0x55ffffff);card.addView(line,lp(-1,1));space(card,10);LinearLayout metrics=row();card.addView(metrics);LinearLayout freq=col();metrics.addView(freq,new LinearLayout.LayoutParams(0,-2,1));freq.addView(text("◷  Every "+p.getInt("frequency",2)+" hrs",15,WHITE,true));freq.addView(text("     Frequency  ›",12,0xffd1d6ff,false));freq.setOnClickListener(v->frequencyDialog());LinearLayout next=col();metrics.addView(next,new LinearLayout.LayoutParams(0,-2,1));long time=p.getLong("next",0);next.addView(text(time==0?"♟  Off":"♟  Next: "+new SimpleDateFormat("h:mm a",Locale.getDefault()).format(new Date(time)),15,WHITE,true));next.addView(text("     Scheduled",12,0xffd1d6ff,false));space(upper,18);}
    private Switch toggle(){Switch s=new Switch(this);s.setChecked(p.getBoolean("reminders",false));s.setThumbTintList(android.content.res.ColorStateList.valueOf(WHITE));s.setTrackTintList(android.content.res.ColorStateList.valueOf(s.isChecked()?CORAL:0xffaeb4c5));s.setOnCheckedChangeListener((b,on)->{if(on){if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){pendingEnable=true;requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},101);}else setReminders(true);}else setReminders(false);});return s;}
    private void setReminders(boolean on){p.edit().putBoolean("reminders",on).apply();ReminderReceiver.schedule(this);render();}
    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){super.onRequestPermissionsResult(request,permissions,results);if(request==101&&pendingEnable){pendingEnable=false;boolean ok=results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED;if(!ok)Toast.makeText(this,"Allow notifications to enable reminders.",Toast.LENGTH_LONG).show();setReminders(ok);}}
    private void frequencyDialog(){String[] labels={"Every hour","Every 2 hours","Every 3 hours","Every 4 hours"};new AlertDialog.Builder(this).setTitle("Reminder frequency").setSingleChoiceItems(labels,p.getInt("frequency",2)-1,(d,which)->{p.edit().putInt("frequency",which+1).apply();ReminderReceiver.schedule(this);d.dismiss();render();}).setNegativeButton("Cancel",null).show();}
    private void notificationsSheet(){JSONArray a;try{a=new JSONArray(p.getString("notifications","[]"));}catch(Exception e){a=new JSONArray();}if(a.length()==0){section("Today");content.addView(text("No notifications yet. Enable Smart Reminders to get a nudge to hydrate.",14,MUTED,false));return;}String last="";for(int i=a.length()-1;i>=0;i--){JSONObject o=a.optJSONObject(i);if(o==null)continue;long t=o.optLong("time");String group=sameDay(t,System.currentTimeMillis())?"Today":"Earlier";if(!group.equals(last)){section(group);last=group;}LinearLayout r=row();pad(r,0,6,0,8);content.addView(r);r.addView(iconBubble("♧"),lp(38,38));LinearLayout labels=col();pad(labels,10,0,0,0);r.addView(labels,new LinearLayout.LayoutParams(0,-2,1));labels.addView(text("Time to Hydrate",17,INK,true));labels.addView(text(o.optString("message"),12,MUTED,false));r.addView(text(new SimpleDateFormat(sameDay(t,System.currentTimeMillis())?"h:mm a":"MMM d",Locale.getDefault()).format(new Date(t)),11,MUTED,false));}}
    private void settingsTop(){header("Settings");LinearLayout profile=row();profile.setBackground(bg(0x556f7fff,20));pad(profile,16,14,16,14);upper.addView(profile);TextView avatar=button("♙",25,0xff263068,WHITE);profile.addView(avatar,lp(52,52));LinearLayout labels=col();pad(labels,15,0,0,0);profile.addView(labels,new LinearLayout.LayoutParams(0,-2,1));labels.addView(text("Hydra+ Member",19,WHITE,true));labels.addView(text("Daily Goal: "+litres(goal()),13,0xffd1d6ff,false));profile.addView(text("›",28,0xffc6ceff,false));space(upper,20);}
    private LinearLayout setting(String icon,String title){LinearLayout r=row();pad(r,0,7,0,7);content.addView(r);r.addView(iconBubble(icon),lp(36,36));TextView name=text(title,17,INK,true);pad(name,12,0,0,0);r.addView(name,new LinearLayout.LayoutParams(0,-2,1));return r;}
    private void settingsSheet(){section("Preferences");LinearLayout g=setting("♧","Daily Goal");g.addView(text(litres(goal())+"  ›",15,MUTED,false));g.setOnClickListener(v->numberDialog("Daily goal (ml)","goal",goal()));LinearLayout u=setting("▤","Units");TextView units=button(p.getBoolean("oz",false)?"ml  |  OZ":"ML  |  oz",13,0xff27316d,0xffe4e7f1);u.addView(units,lp(82,34));u.setOnClickListener(v->{p.edit().putBoolean("oz",!p.getBoolean("oz",false)).apply();render();});LinearLayout rem=setting("◷","Smart Reminders");rem.addView(toggle());LinearLayout b=setting("♙","Bottle Size");b.addView(text(vol(p.getInt("bottle",350))+"  ›",15,MUTED,false));b.setOnClickListener(v->numberDialog("Bottle size (ml)","bottle",p.getInt("bottle",350)));space(content,12);section("App Settings");LinearLayout n=setting("♧","Notifications");n.addView(text("›",26,MUTED,false));n.setOnClickListener(v->openTab(2));LinearLayout about=setting("✦","About Hydra+");about.addView(text("v1.1  ›",15,MUTED,false));about.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("About Hydra+").setMessage("Hydra+ v1.1\nA little reminder to stay hydrated.").setPositiveButton("OK",null).show());}
    private void numberDialog(String title,String key,int value){EditText input=new EditText(this);input.setInputType(2);input.setText(String.valueOf(value));new AlertDialog.Builder(this).setTitle(title).setView(input).setPositiveButton("Save",(d,w)->{try{int n=Integer.parseInt(input.getText().toString());if(n<50||n>10000)throw new Exception();p.edit().putInt(key,n).apply();if(key.equals("bottle"))amount=n;render();}catch(Exception e){Toast.makeText(this,"Enter a value from 50 to 10,000 ml",Toast.LENGTH_LONG).show();}}).setNegativeButton("Cancel",null).show();}
    private void openTab(int i){tab=i;if(i==2&&Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},102);render();}
    private class NavIcon extends View {
        final int kind; final boolean active; Paint pen=new Paint(3);
        NavIcon(int kind,boolean active){super(MainActivity.this);this.kind=kind;this.active=active;setContentDescription(new String[]{"Home","History","Notifications","Settings"}[kind]);}
        protected void onDraw(Canvas c){super.onDraw(c);float cx=getWidth()/2f, cy=getHeight()/2f, d=getResources().getDisplayMetrics().density;
            if(active){pen.setColor(0xffe2e4ea);pen.setStyle(Paint.Style.FILL);c.drawRoundRect(dp(3),dp(1),getWidth()-dp(3),getHeight()-dp(1),dp(30),dp(30),pen);}
            c.save();c.translate(cx,cy);c.scale(d,d);pen.setColor(INK);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(2.4f);pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);Path path=new Path();
            if(kind==0){path.moveTo(0,-13);path.cubicTo(-4,-9,-10,-3,-10,3);path.cubicTo(-10,16,10,16,10,3);path.cubicTo(10,-3,4,-9,0,-13);c.drawPath(path,pen);}
            else if(kind==1){c.drawArc(-12,-12,12,12,-120,300,false,pen);c.drawLine(0,-7,0,0,pen);c.drawLine(0,0,5,4,pen);path.moveTo(-13,-5);path.lineTo(-13,1);path.lineTo(-8,0);c.drawPath(path,pen);}
            else if(kind==2){path.moveTo(-9,7);path.lineTo(-7,4);path.lineTo(-7,-3);path.cubicTo(-7,-12,7,-12,7,-3);path.lineTo(7,4);path.lineTo(9,7);path.close();c.drawPath(path,pen);c.drawArc(-3,6,3,12,0,180,false,pen);c.drawLine(0,-13,0,-11,pen);}
            else {for(int i=0;i<6;i++){double a=Math.PI/3*i-Math.PI/2;float x=(float)Math.cos(a)*12,y=(float)Math.sin(a)*12;if(i==0)path.moveTo(x,y);else path.lineTo(x,y);}path.close();c.drawPath(path,pen);c.drawCircle(0,0,5,pen);}
            c.restore();
        }
    }
    private void nav(){LinearLayout bar=row();bar.setGravity(Gravity.CENTER);GradientDrawable glass=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xeefeffff,0xcce9ebf3,0xeefeffff});glass.setCornerRadius(dp(50));glass.setStroke(dp(1),0xffd6d9e4);bar.setBackground(glass);bar.setElevation(dp(5));pad(bar,4,4,4,4);LinearLayout.LayoutParams bp=lp(-1,64);bp.topMargin=dp(8);bp.leftMargin=dp(8);bp.rightMargin=dp(8);sheet.addView(bar,bp);for(int i=0;i<4;i++){final int j=i;NavIcon icon=new NavIcon(i,i==tab);bar.addView(icon,new LinearLayout.LayoutParams(0,-1,1));icon.setOnClickListener(v->openTab(j));}}
}
