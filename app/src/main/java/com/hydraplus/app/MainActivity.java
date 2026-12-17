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
    private String profileDraft;
    private static final int PICK_PROFILE_PHOTO=201;
    int dp(float x){return (int)(getResources().getDisplayMetrics().density*x+.5f);}
    GradientDrawable bg(int color,float radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(android.graphics.Typeface.create("sans-serif-black",android.graphics.Typeface.NORMAL));t.setIncludeFontPadding(true);return t;}
    void pad(View v,int a,int b,int c,int d){v.setPadding(dp(a),dp(b),dp(c),dp(d));}
    LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w<0?w:dp(w),h<0?h:dp(h));}
    void space(LinearLayout l,int h){l.addView(new View(this),lp(1,h));}
    TextView button(String s,int size,int color,int background){TextView t=text(s,size,color,true);t.setGravity(Gravity.CENTER);t.setBackground(bg(background,50));return t;}
    @Override public void onCreate(Bundle b){super.onCreate(b); p=getSharedPreferences(ReminderReceiver.PREFS,0); amount=p.getInt("bottle",350);if(b!=null){profileDraft=b.getString("profile_draft");tab=b.getInt("selected_tab",0);} ReminderReceiver.channel(this); render();}
    private int goal(){return p.getInt("goal",2800);}
    private int selectedProfile(){return HydrationPlan.safeProfile(p.getInt("physiology",0));}
    private int selectedClimate(){return HydrationPlan.safeClimate(p.getInt("climate",0));}
    private boolean customGoal(){return p.getBoolean("goal_custom",true);}
    private String signedAmount(int amount){return (amount>=0?"+ ":"− ")+vol(Math.abs(amount));}
    private String breakdown(int profile,int climate){
        int base=HydrationPlan.BASES[profile],adjust=HydrationPlan.ADJUSTMENTS[climate],sum=base+adjust,result=HydrationPlan.recommend(profile,climate);
        String equation=vol(base)+" "+signedAmount(adjust)+" = "+vol(sum);
        return result!=sum?equation+"\nCool-weather minimum: "+vol(result):equation;
    }
    private void applyPlan(int profile,int climate){p.edit().putInt("physiology",profile).putInt("climate",climate).putInt("goal",HydrationPlan.recommend(profile,climate)).putBoolean("goal_custom",false).apply();render();}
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
        View bottle=new BottleView();
        FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams((int)(getResources().getDisplayMetrics().widthPixels*.37f),-1,Gravity.LEFT|Gravity.CENTER_VERTICAL);bp.leftMargin=dp(3);bp.topMargin=dp(35);bp.bottomMargin=dp(8);hero.addView(progress,new FrameLayout.LayoutParams(-1,-1));hero.addView(bottle,bp);
        TextView completed=text("Completed",17,WHITE,false);FrameLayout.LayoutParams cp=new FrameLayout.LayoutParams(-2,-2,Gravity.RIGHT|Gravity.BOTTOM);cp.rightMargin=dp(12);cp.bottomMargin=dp(38);hero.addView(completed,cp);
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
    private void historySheet(){JSONArray a=logs();if(a.length()==0){section("Today");content.addView(text("No water logged yet. Add a drink to see your history here.",14,MUTED,false));return;}String last="";long now=System.currentTimeMillis();Calendar y=Calendar.getInstance();y.add(Calendar.DAY_OF_YEAR,-1);for(int i=a.length()-1;i>=0;i--){JSONObject o=a.optJSONObject(i);if(o==null)continue;long time=o.optLong("time");String group=sameDay(time,now)?"Today":sameDay(time,y.getTimeInMillis())?"Yesterday":new SimpleDateFormat("MMM d, yyyy",Locale.getDefault()).format(new Date(time));if(!group.equals(last)){space(content,8);section(group);last=group;}LinearLayout r=row();pad(r,0,5,0,5);content.addView(r);r.addView(iconBubble("drop"),lp(38,38));LinearLayout labels=col();pad(labels,12,0,0,0);r.addView(labels,new LinearLayout.LayoutParams(0,-2,1));labels.addView(text(vol(o.optInt("amount")),18,INK,true));labels.addView(text(new SimpleDateFormat("hh:mm a",Locale.getDefault()).format(new Date(time)),12,MUTED,false));final int index=i;TextView edit=text("✎",20,MUTED,false);r.addView(edit);edit.setOnClickListener(v->editLog(index));}}
    private void editLog(int index){JSONArray a=logs();JSONObject o=a.optJSONObject(index);if(o==null)return;numberModal("Edit intake","Update the amount you logged.",o.optInt("amount"),true,n->{try{o.put("amount",n);p.edit().putString("logs",a.toString()).apply();render();}catch(Exception ignored){}},()->{a.remove(index);p.edit().putString("logs",a.toString()).apply();render();});}
    private View iconBubble(String name){LineIcon icon=new LineIcon(name);icon.setBackground(bg(0xffe9ebf3,50));return icon;}
    private void notificationsTop(){LinearLayout h=row();pad(h,10,12,10,15);upper.addView(h);h.addView(text("Notifications",30,WHITE,true),new LinearLayout.LayoutParams(0,-2,1));TextView clear=button("Clear",14,WHITE,0x666f7fff);h.addView(clear,lp(65,36));clear.setOnClickListener(v->{p.edit().remove("notifications").apply();render();});LinearLayout card=col();card.setBackground(bg(0x556f7fff,20));pad(card,16,12,16,14);upper.addView(card);LinearLayout r=row();card.addView(r);r.addView(text("Smart Reminders",18,WHITE,true),new LinearLayout.LayoutParams(0,-2,1));r.addView(toggle());space(card,12);View line=new View(this);line.setBackgroundColor(0x55ffffff);card.addView(line,lp(-1,1));space(card,10);LinearLayout metrics=row();card.addView(metrics);LinearLayout freq=col();metrics.addView(freq,new LinearLayout.LayoutParams(0,-2,1));freq.addView(text("◷  Every "+p.getInt("frequency",2)+" hrs",15,WHITE,true));freq.addView(text("     Frequency  ›",12,0xffd1d6ff,false));freq.setOnClickListener(v->frequencyDialog());LinearLayout next=col();metrics.addView(next,new LinearLayout.LayoutParams(0,-2,1));long time=p.getLong("next",0);next.addView(text(time==0?"♟  Off":"♟  Next: "+new SimpleDateFormat("h:mm a",Locale.getDefault()).format(new Date(time)),15,WHITE,true));next.addView(text("     Scheduled",12,0xffd1d6ff,false));space(upper,18);}
    private View toggle(){boolean enabled=p.getBoolean("reminders",false);FrameLayout track=new FrameLayout(this);track.setBackground(bg(enabled?CORAL:0xffd9dce6,50));LinearLayout.LayoutParams size=lp(48,28);track.setLayoutParams(size);View thumb=new View(this);thumb.setBackground(bg(WHITE,50));thumb.setElevation(dp(2));FrameLayout.LayoutParams tp=new FrameLayout.LayoutParams(dp(24),dp(24),enabled?Gravity.RIGHT|Gravity.CENTER_VERTICAL:Gravity.LEFT|Gravity.CENTER_VERTICAL);tp.leftMargin=dp(2);tp.rightMargin=dp(2);track.addView(thumb,tp);track.setContentDescription(enabled?"Reminders on":"Reminders off");track.setOnClickListener(v->{if(!enabled){if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){pendingEnable=true;requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},101);}else setReminders(true);}else setReminders(false);});return track;}
    private void setReminders(boolean on){p.edit().putBoolean("reminders",on).apply();ReminderReceiver.schedule(this);render();}
    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){super.onRequestPermissionsResult(request,permissions,results);if(request==101&&pendingEnable){pendingEnable=false;boolean ok=results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED;if(!ok)Toast.makeText(this,"Allow notifications to enable reminders.",Toast.LENGTH_LONG).show();setReminders(ok);}}
    private void frequencyDialog(){Dialog d=modal("Reminder frequency","Choose how often you would like a reminder.");LinearLayout box=(LinearLayout)d.findViewById(1001);for(int i=1;i<=4;i++){final int hours=i;TextView choice=button("Every "+i+(i==1?" hour":" hours"),16,i==p.getInt("frequency",2)?WHITE:INK,i==p.getInt("frequency",2)?BLUE:WHITE);LinearLayout.LayoutParams cp=lp(-1,48);cp.topMargin=dp(8);box.addView(choice,cp);choice.setOnClickListener(v->{p.edit().putInt("frequency",hours).apply();ReminderReceiver.schedule(this);d.dismiss();render();});}modalButtons(d,box,null,null,null);d.show();}
    private void notificationsSheet(){JSONArray a;try{a=new JSONArray(p.getString("notifications","[]"));}catch(Exception e){a=new JSONArray();}if(a.length()==0){section("Today");content.addView(text("No notifications yet. Enable Smart Reminders to get a nudge to hydrate.",14,MUTED,false));return;}String last="";for(int i=a.length()-1;i>=0;i--){JSONObject o=a.optJSONObject(i);if(o==null)continue;long t=o.optLong("time");String group=sameDay(t,System.currentTimeMillis())?"Today":"Earlier";if(!group.equals(last)){section(group);last=group;}LinearLayout r=row();pad(r,0,6,0,8);content.addView(r);r.addView(iconBubble("drop"),lp(38,38));LinearLayout labels=col();pad(labels,10,0,0,0);r.addView(labels,new LinearLayout.LayoutParams(0,-2,1));labels.addView(text("Time to Hydrate",17,INK,true));labels.addView(text(o.optString("message"),12,MUTED,false));r.addView(text(new SimpleDateFormat(sameDay(t,System.currentTimeMillis())?"h:mm a":"MMM d",Locale.getDefault()).format(new Date(t)),11,MUTED,false));}}
    private View profileAvatar(){
        java.io.File file=new java.io.File(getFilesDir(),"profile-photo.jpg");
        if(file.exists()){Bitmap image=BitmapFactory.decodeFile(file.getAbsolutePath());if(image!=null){ImageView photo=new ImageView(this);photo.setImageBitmap(image);photo.setScaleType(ImageView.ScaleType.CENTER_CROP);photo.setBackground(bg(WHITE,100));photo.setClipToOutline(true);photo.setContentDescription("Profile photo");return photo;}}
        View avatar=new LineIcon("profile");avatar.setBackground(bg(WHITE,50));return avatar;
    }
    private void settingsTop(){header("Settings");LinearLayout profile=row();profile.setBackground(bg(0x556f7fff,20));pad(profile,16,14,16,14);upper.addView(profile);profile.addView(profileAvatar(),lp(52,52));LinearLayout labels=col();pad(labels,15,0,0,0);profile.addView(labels,new LinearLayout.LayoutParams(0,-2,1));TextView name=text(p.getString("profile_name","Hydra+ Member"),19,WHITE,true);name.setSingleLine(true);name.setEllipsize(android.text.TextUtils.TruncateAt.END);labels.addView(name);labels.addView(text("Daily Goal: "+litres(goal())+(customGoal()?" · Custom":""),13,0xffd1d6ff,false));labels.addView(text(HydrationPlan.PROFILE_SHORT[selectedProfile()]+" · "+HydrationPlan.CLIMATE_SHORT[selectedClimate()],12,0xffd1d6ff,false));profile.addView(text("›",28,0xffc6ceff,false));profile.setContentDescription("Customize profile");profile.setOnClickListener(v->profileDialog(null));space(upper,20);}
    private void profileDialog(String draft){
        Dialog d=modal("Your profile","Choose a name and a photo. Your profile stays on this device.");LinearLayout box=(LinearLayout)d.findViewById(1001);
        EditText name=new EditText(this);name.setSingleLine(true);name.setText(draft==null?p.getString("profile_name","Hydra+ Member"):draft);name.setTextSize(17);name.setTextColor(INK);name.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(40)});GradientDrawable field=bg(WHITE,24);field.setStroke(dp(1),0xffbcc3d4);name.setBackground(field);pad(name,18,0,18,0);box.addView(name,lp(-1,52));
        TextView choose=button("Choose profile photo",15,BLUE,WHITE);LinearLayout.LayoutParams cp=lp(-1,48);cp.topMargin=dp(12);box.addView(choose,cp);
        choose.setOnClickListener(v->{profileDraft=name.getText().toString();Intent picker=new Intent(Intent.ACTION_OPEN_DOCUMENT);picker.addCategory(Intent.CATEGORY_OPENABLE);picker.setType("image/*");try{d.dismiss();startActivityForResult(picker,PICK_PROFILE_PHOTO);}catch(android.content.ActivityNotFoundException ex){Toast.makeText(this,"No photo picker is available on this device.",Toast.LENGTH_LONG).show();profileDialog(profileDraft);}});
        modalButtons(d,box,"Save",()->{String value=name.getText().toString().trim();p.edit().putString("profile_name",value.isEmpty()?"Hydra+ Member":value).apply();d.dismiss();render();},null);d.show();
    }
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putString("profile_draft",profileDraft);out.putInt("selected_tab",tab);}
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request!=PICK_PROFILE_PHOTO)return;
        if(result==RESULT_OK&&data!=null&&data.getData()!=null){try{
            android.net.Uri uri=data.getData();BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;try(java.io.InputStream in=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,bounds);}if(bounds.outWidth<=0||bounds.outHeight<=0)throw new java.io.IOException("Unsupported image");
            BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=1;while(bounds.outWidth/opts.inSampleSize>1024||bounds.outHeight/opts.inSampleSize>1024)opts.inSampleSize*=2;Bitmap photo;try(java.io.InputStream in=getContentResolver().openInputStream(uri)){photo=BitmapFactory.decodeStream(in,null,opts);}if(photo==null)throw new java.io.IOException("Invalid image");
            java.io.File temp=new java.io.File(getFilesDir(),"profile-photo.tmp");try(java.io.FileOutputStream out=new java.io.FileOutputStream(temp)){if(!photo.compress(Bitmap.CompressFormat.JPEG,88,out))throw new java.io.IOException("Cannot save photo");}photo.recycle();java.io.File target=new java.io.File(getFilesDir(),"profile-photo.jpg");if(!temp.renameTo(target))throw new java.io.IOException("Cannot save photo");render();
        }catch(Exception e){Toast.makeText(this,"Could not open that photo. Please choose another.",Toast.LENGTH_LONG).show();}}
        profileDialog(profileDraft);
    }
    private LinearLayout setting(String icon,String title){LinearLayout r=row();pad(r,0,7,0,7);content.addView(r);r.addView(iconBubble(icon),lp(36,36));TextView name=text(title,17,INK,true);pad(name,12,0,0,0);r.addView(name,new LinearLayout.LayoutParams(0,-2,1));return r;}
    private void settingsSheet(){
        section("Preferences");
        LinearLayout g=setting("drop","Daily Goal");g.addView(text(litres(goal())+(customGoal()?" · Custom":"")+"  ›",13,MUTED,false));g.setOnClickListener(v->numberDialog("Daily goal (ml)","goal",goal()));
        LinearLayout climate=setting("climate","Climate / Location");climate.addView(text(HydrationPlan.CLIMATE_SHORT[selectedClimate()]+"  ›",13,MUTED,false));climate.setOnClickListener(v->planPicker(false));
        LinearLayout physiology=setting("profile","Physiological Profile");physiology.addView(text(HydrationPlan.PROFILE_SHORT[selectedProfile()]+"  ›",13,MUTED,false));physiology.setOnClickListener(v->planPicker(true));
        LinearLayout u=setting("cup","Units");LinearLayout units=row();units.setBackground(bg(0xffe7e9f0,40));pad(units,2,2,2,2);u.addView(units,lp(84,36));for(int i=0;i<2;i++){final boolean oz=i==1;boolean active=p.getBoolean("oz",false)==oz;TextView item=button(oz?"oz":"ml",12,active?WHITE:MUTED,active?0xff253263:Color.TRANSPARENT);units.addView(item,new LinearLayout.LayoutParams(0,-1,1));item.setOnClickListener(v->{p.edit().putBoolean("oz",oz).apply();render();});}u.setOnClickListener(v->{p.edit().putBoolean("oz",!p.getBoolean("oz",false)).apply();render();});
        LinearLayout rem=setting("clock","Smart Reminders");rem.addView(toggle());LinearLayout b=setting("bottle","Bottle Size");b.addView(text(vol(p.getInt("bottle",350))+"  ›",15,MUTED,false));b.setOnClickListener(v->numberDialog("Bottle size (ml)","bottle",p.getInt("bottle",350)));
        space(content,8);LinearLayout summary=col();summary.setBackground(bg(0xffe9ecfa,18));pad(summary,14,10,14,10);content.addView(summary);summary.addView(text("Recommended: "+vol(HydrationPlan.recommend(selectedProfile(),selectedClimate())),14,0xff253263,true));summary.addView(text(breakdown(selectedProfile(),selectedClimate()),12,MUTED,false));if(customGoal())summary.addView(text("Your daily goal is custom; selecting a profile or climate applies its recommendation.",12,MUTED,false));summary.addView(text("General wellness estimates, not medical advice.",11,MUTED,false));
        space(content,12);section("App Settings");LinearLayout n=setting("bell","Notifications");n.addView(text("›",26,MUTED,false));n.setOnClickListener(v->openTab(2));LinearLayout about=setting("sparkle","About Hydra+");about.addView(text("v1.4  ›",15,MUTED,false));about.setOnClickListener(v->{Dialog d=modal("About Hydra+","Hydra+ v1.4 · A little reminder to stay hydrated.");modalButtons(d,(LinearLayout)d.findViewById(1001),null,null,null);d.show();});
    }
    private void planPicker(boolean physiological){
        String title=physiological?"Physiological profile":"Climate / Location";
        String helper=physiological?"Choose a general wellness estimate. Needs vary; this is not medical advice.":"Each choice previews your goal. Tap one to apply it. Needs vary with conditions and activity.";
        Dialog d=modal(title,helper);LinearLayout box=(LinearLayout)d.findViewById(1001);
        TextView current=text("Base + climate = recommended goal",12,0xff253263,true);box.addView(current);TextView equation=text(breakdown(selectedProfile(),selectedClimate()),12,MUTED,false);pad(equation,0,2,0,8);box.addView(equation);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);int maxHeight=Math.min(dp(physiological?235:330),(int)(getResources().getDisplayMetrics().heightPixels*.40f));box.addView(scroll,lp(-1,(int)(maxHeight/getResources().getDisplayMetrics().density)));LinearLayout options=col();scroll.addView(options);
        int count=physiological?HydrationPlan.PROFILES.length:HydrationPlan.CLIMATES.length;
        for(int i=0;i<count;i++){final int index=i;int profile=physiological?i:selectedProfile(),climate=physiological?selectedClimate():i;boolean selected=physiological?i==selectedProfile():i==selectedClimate();
            LinearLayout card=col();GradientDrawable surface=bg(WHITE,18);surface.setStroke(dp(selected?2:1),selected?BLUE:0xffe0e3ec);card.setBackground(surface);pad(card,12,8,12,8);LinearLayout.LayoutParams cardp=lp(-1,-2);cardp.bottomMargin=dp(7);options.addView(card,cardp);
            LinearLayout top=row();card.addView(top);TextView name=text(physiological?HydrationPlan.PROFILES[i]:HydrationPlan.CLIMATES[i],14,INK,true);top.addView(name,new LinearLayout.LayoutParams(0,-2,1));top.addView(text(vol(HydrationPlan.recommend(profile,climate)),13,selected?BLUE:INK,true));
            String detail=physiological?"Base "+vol(HydrationPlan.BASES[i])+" · goal with "+HydrationPlan.CLIMATE_SHORT[climate]:signedAmount(HydrationPlan.ADJUSTMENTS[i])+" · "+HydrationPlan.DETAILS[i];
            card.addView(text(detail,11,MUTED,false));if(HydrationPlan.BASES[profile]+HydrationPlan.ADJUSTMENTS[climate]<HydrationPlan.recommend(profile,climate))card.addView(text("Includes "+vol(HydrationPlan.COOL_FLOOR)+" minimum",11,BLUE,false));
            card.setContentDescription((physiological?HydrationPlan.PROFILES[i]:HydrationPlan.CLIMATES[i])+", recommended "+vol(HydrationPlan.recommend(profile,climate)));card.setOnClickListener(v->{d.dismiss();applyPlan(physiological?index:selectedProfile(),physiological?selectedClimate():index);});
        }
        modalButtons(d,box,null,null,null);d.show();
    }
    private void numberDialog(String title,String key,int value){numberModal(title,"Enter a value between 50 and 10,000 ml.",value,false,n->{android.content.SharedPreferences.Editor e=p.edit().putInt(key,n);if(key.equals("goal"))e.putBoolean("goal_custom",true);e.apply();if(key.equals("bottle"))amount=n;render();},null);}
    private interface NumberAction {void accept(int number);}
    private Dialog modal(String title,String helper){Dialog d=new Dialog(this);LinearLayout box=col();box.setId(1001);pad(box,24,22,24,22);box.setBackground(bg(SURFACE,28));box.addView(text(title,23,INK,true));TextView sub=text(helper,14,MUTED,false);pad(sub,0,4,0,12);box.addView(sub);d.setContentView(box);Window w=d.getWindow();if(w!=null){w.setBackgroundDrawableResource(android.R.color.transparent);w.setLayout(getResources().getDisplayMetrics().widthPixels-dp(40),-2);w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);WindowManager.LayoutParams attrs=w.getAttributes();attrs.dimAmount=.55f;w.setAttributes(attrs);}return d;}
    private void modalButtons(Dialog d,LinearLayout box,String positive,Runnable save,Runnable delete){if(delete!=null){TextView del=button("Delete entry",14,CORAL,0xfff3e9ea);LinearLayout.LayoutParams p=lp(-1,44);p.topMargin=dp(12);box.addView(del,p);del.setOnClickListener(v->{d.dismiss();delete.run();});}LinearLayout buttons=row();LinearLayout.LayoutParams rowp=lp(-1,48);rowp.topMargin=dp(18);box.addView(buttons,rowp);TextView cancel=button(positive==null?"Close":"Cancel",15,INK,0xffe5e7ee);buttons.addView(cancel,new LinearLayout.LayoutParams(0,-1,1));cancel.setOnClickListener(v->d.dismiss());if(positive!=null){TextView ok=button(positive,15,WHITE,BLUE);LinearLayout.LayoutParams op=new LinearLayout.LayoutParams(0,-1,1);op.leftMargin=dp(10);buttons.addView(ok,op);ok.setOnClickListener(v->save.run());}}
    private void numberModal(String title,String helper,int value,boolean deleting,NumberAction action,Runnable delete){Dialog d=modal(title,helper);LinearLayout box=(LinearLayout)d.findViewById(1001);EditText input=new EditText(this);input.setSingleLine(true);input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);input.setText(String.valueOf(value));input.setTextSize(18);input.setTextColor(INK);GradientDrawable field=bg(WHITE,24);field.setStroke(dp(1),0xffbcc3d4);input.setBackground(field);pad(input,18,0,18,0);input.setOnFocusChangeListener((v,focused)->field.setStroke(dp(focused?2:1),focused?BLUE:0xffbcc3d4));box.addView(input,lp(-1,54));modalButtons(d,box,"Save",()->{try{int n=Integer.parseInt(input.getText().toString());if(n<50||n>10000)throw new Exception();d.dismiss();action.accept(n);}catch(Exception e){input.setError("Enter 50–10,000 ml");}},delete);d.show();}
    private void openTab(int i){tab=i;if(i==2&&Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},102);render();}
    // One hand-drawn, rounded outline set is shared by navigation and settings.
    private void drawIcon(Canvas c,String kind,int color){
        Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);pen.setColor(color);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(1.9f);pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);Path path=new Path();
        switch(kind){
        case "drop":path.moveTo(0,-12);path.cubicTo(-4,-7,-9,-2,-9,3);path.cubicTo(-9,15,9,15,9,3);path.cubicTo(9,-2,4,-7,0,-12);c.drawPath(path,pen);break;
        case "history":c.drawArc(-10,-10,10,10,180,310,false,pen);path.moveTo(-14,-3);path.lineTo(-10,1);path.lineTo(-6,-3);c.drawPath(path,pen);c.drawLine(0,-6,0,0,pen);c.drawLine(0,0,4,3,pen);break;
        case "climate":c.drawCircle(0,0,5,pen);for(int i=0;i<8;i++){double a=Math.PI*i/4;c.drawLine((float)Math.cos(a)*8,(float)Math.sin(a)*8,(float)Math.cos(a)*11,(float)Math.sin(a)*11,pen);}break;
        case "clock":c.drawCircle(0,0,10,pen);c.drawLine(0,-6,0,0,pen);c.drawLine(0,0,4,3,pen);break;
        case "bell":path.moveTo(-9,7);path.lineTo(-7,4);path.lineTo(-7,-3);path.cubicTo(-7,-12,7,-12,7,-3);path.lineTo(7,4);path.lineTo(9,7);path.close();c.drawPath(path,pen);c.drawArc(-3,6,3,12,0,180,false,pen);break;
        case "settings":for(int i=0;i<6;i++){double a=Math.PI/3*i-Math.PI/2;float x=(float)Math.cos(a)*11,y=(float)Math.sin(a)*11;if(i==0)path.moveTo(x,y);else path.lineTo(x,y);}path.close();c.drawPath(path,pen);c.drawCircle(0,0,4.5f,pen);break;
        case "profile":c.drawCircle(0,-5,4.5f,pen);c.drawArc(-8,1,8,15,180,180,false,pen);break;
        case "cup":path.moveTo(-8,-10);path.lineTo(-6,10);path.lineTo(6,10);path.lineTo(8,-10);path.close();c.drawPath(path,pen);c.drawLine(-4,-4,1,-4,pen);c.drawLine(-4,0,0,0,pen);c.drawLine(-4,4,1,4,pen);break;
        case "bottle":c.drawRoundRect(-6,-6,6,11,2,2,pen);c.drawRoundRect(-3,-11,3,-6,1,1,pen);c.drawLine(-6,0,6,0,pen);break;
        case "sparkle":path.moveTo(0,-11);path.quadTo(1,-2,9,0);path.quadTo(1,2,0,11);path.quadTo(-1,2,-9,0);path.quadTo(-1,-2,0,-11);c.drawPath(path,pen);break;
        }
    }
    private class LineIcon extends View {final String kind;LineIcon(String kind){super(MainActivity.this);this.kind=kind;setContentDescription(kind);}@Override protected void onDraw(Canvas c){super.onDraw(c);c.save();c.translate(getWidth()/2f,getHeight()/2f);float scale=Math.min(getWidth(),getHeight())/(float)dp(40)*getResources().getDisplayMetrics().density;c.scale(scale,scale);drawIcon(c,kind,INK);c.restore();}}
    private class NavIcon extends View {final int kind;final boolean active;final Paint paint=new Paint(3);NavIcon(int kind,boolean active){super(MainActivity.this);this.kind=kind;this.active=active;setContentDescription(new String[]{"Home","History","Notifications","Settings"}[kind]);}@Override protected void onDraw(Canvas c){super.onDraw(c);if(active){paint.setColor(0xffe2e4ea);c.drawRoundRect(dp(3),dp(1),getWidth()-dp(3),getHeight()-dp(1),dp(30),dp(30),paint);}c.save();c.translate(getWidth()/2f,getHeight()/2f);float scale=getResources().getDisplayMetrics().density*1.2f;c.scale(scale,scale);drawIcon(c,new String[]{"drop","history","bell","settings"}[kind],INK);c.restore();}}
    private class BottleView extends View {
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);final Path shape=new Path();final Bitmap glass=BitmapFactory.decodeResource(getResources(),R.drawable.bottle_glass);float shownLevel;
        BottleView(){super(MainActivity.this);setContentDescription("Water bottle showing progress toward your daily goal");float target=Math.max(0,Math.min(1,total(System.currentTimeMillis())/(float)goal()));android.animation.ValueAnimator anim=android.animation.ValueAnimator.ofFloat(0,target);anim.setDuration(700);anim.addUpdateListener(a->{shownLevel=(float)a.getAnimatedValue();invalidate();});anim.start();}
        @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);canvas.save();float sc=Math.min(getWidth()/120f,getHeight()/370f);canvas.translate((getWidth()-120*sc)/2,(getHeight()-370*sc)/2);canvas.scale(sc,sc);
            // The animated, lightly tinted water is clipped to the interior of the photo.
            shape.reset();shape.moveTo(40,39);shape.lineTo(40,59);shape.cubicTo(39,72,7,82,7,117);shape.lineTo(7,324);shape.cubicTo(7,355,20,366,34,366);shape.lineTo(86,366);shape.cubicTo(100,366,113,355,113,324);shape.lineTo(113,117);shape.cubicTo(113,82,81,72,80,59);shape.lineTo(80,39);shape.close();
            canvas.save();canvas.clipPath(shape);paint.setStyle(Paint.Style.FILL);paint.setColor(0x3044c7ff);float top=363-shownLevel*293;canvas.drawRect(0,top,120,370,paint);paint.setColor(0x42c3f4ff);canvas.drawOval(7,top-2,113,top+2,paint);canvas.restore();
            // A partially transparent photo sits over the number; the number stays legible through it.
            paint.setColor(Color.WHITE);paint.setAlpha(145);if(glass!=null)canvas.drawBitmap(glass,null,new RectF(0,0,120,370),paint);paint.setAlpha(255);canvas.restore();}
    }
    private void nav(){LinearLayout bar=row();bar.setGravity(Gravity.CENTER);GradientDrawable glass=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xeefeffff,0xcce9ebf3,0xeefeffff});glass.setCornerRadius(dp(50));glass.setStroke(dp(1),0xffd6d9e4);bar.setBackground(glass);bar.setElevation(dp(5));pad(bar,4,4,4,4);LinearLayout.LayoutParams bp=lp(-1,64);bp.topMargin=dp(8);bp.leftMargin=dp(8);bp.rightMargin=dp(8);sheet.addView(bar,bp);for(int i=0;i<4;i++){final int j=i;NavIcon icon=new NavIcon(i,i==tab);bar.addView(icon,new LinearLayout.LayoutParams(0,-1,1));icon.setOnClickListener(v->openTab(j));}}
}
