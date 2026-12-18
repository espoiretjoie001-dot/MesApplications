package com.sawtiyati.app;
import android.*;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.view.Gravity;
import android.widget.*;
import java.util.*;
public class MainActivity extends Activity {
ArrayList<Uri> uris=new ArrayList<>();
ArrayList<String> names=new ArrayList<>();
ArrayAdapter<String> adapter;
MediaPlayer player;
Handler handler=new Handler();
TextView nowText,timeText;
SeekBar seekBar;
Button playBtn;
int current=-1;
boolean seeking=false;
Button btn(String t){
Button b=new Button(this);
b.setText(t);
b.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
return b;
}
String fmt(int ms){
int s=ms/1000;
return String.format(Locale.US,"%d:%02d",s/60,s%60);
}
@Override protected void onCreate(Bundle x){
super.onCreate(x);
LinearLayout root=new LinearLayout(this);
root.setOrientation(LinearLayout.VERTICAL);
root.setPadding(24,24,24,24);
root.setBackgroundColor(Color.rgb(18,18,28));
TextView title=new TextView(this);
title.setText("صوتياتي");
title.setTextSize(28);
title.setTextColor(Color.WHITE);
title.setGravity(Gravity.CENTER);
root.addView(title);
ListView list=new ListView(this);
adapter=new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,names);
list.setAdapter(adapter);
list.setBackgroundColor(Color.WHITE);
root.addView(list,new LinearLayout.LayoutParams(-1,0,1));
list.setOnItemClickListener((p,v,pos,id)->playTrack(pos));
nowText=new TextView(this);
nowText.setText("اختر صوتية");
nowText.setTextColor(Color.WHITE);
nowText.setTextSize(18);
nowText.setGravity(Gravity.CENTER);
root.addView(nowText);
seekBar=new SeekBar(this);
root.addView(seekBar);
timeText=new TextView(this);
timeText.setText("0:00 / 0:00");
timeText.setTextColor(Color.LTGRAY);
timeText.setGravity(Gravity.CENTER);
root.addView(timeText);
LinearLayout row=new LinearLayout(this);
Button prev=btn("⏮ السابق");
playBtn=btn("▶ تشغيل");
Button next=btn("التالي ⏭");
row.addView(prev);
row.addView(playBtn);
row.addView(next);
root.addView(row);
setContentView(root);
playBtn.setOnClickListener(v->togglePlay());
next.setOnClickListener(v->nextTrack());
prev.setOnClickListener(v->prevTrack());
seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
public void onProgressChanged(SeekBar s,int p,boolean u){}
public void onStartTrackingTouch(SeekBar s){seeking=true;}
public void onStopTrackingTouch(SeekBar s){
seeking=false;
if(player!=null)player.seekTo(s.getProgress());
}
});
String perm=Build.VERSION.SDK_INT>=33?Manifest.permission.READ_MEDIA_AUDIO:Manifest.permission.READ_EXTERNAL_STORAGE;
if(checkSelfPermission(perm)==PackageManager.PERMISSION_GRANTED)loadTracks();
else requestPermissions(new String[]{perm},1);
}
    @Override public void onRequestPermissionsResult(int c,String[] p,int[] r){
super.onRequestPermissionsResult(c,p,r);
if(r.length>0&&r[0]==PackageManager.PERMISSION_GRANTED)loadTracks();
else Toast.makeText(this,"نحتاج إذن الصوتيات",Toast.LENGTH_LONG).show();
}
void loadTracks(){
uris.clear();
names.clear();
Uri uri=MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
String[] cols={MediaStore.Audio.Media._ID,MediaStore.Audio.Media.TITLE,MediaStore.Audio.Media.ARTIST};
Cursor c=getContentResolver().query(uri,cols,MediaStore.Audio.Media.IS_MUSIC+"!=0",null,MediaStore.Audio.Media.TITLE+" ASC");
if(c!=null){
while(c.moveToNext()){
uris.add(ContentUris.withAppendedId(uri,c.getLong(0)));
names.add(c.getString(1)+"\n"+c.getString(2));
}
c.close();
}
adapter.notifyDataSetChanged();
if(names.isEmpty())Toast.makeText(this,"لا توجد صوتيات",Toast.LENGTH_LONG).show();
}
void playTrack(int pos){
if(pos<0||pos>=uris.size())return;
current=pos;
try{
if(player!=null)player.release();
player=new MediaPlayer();
player.setDataSource(this,uris.get(pos));
player.prepare();
player.start();
player.setOnCompletionListener(mp->nextTrack());
nowText.setText(names.get(pos));
playBtn.setText("⏸ إيقاف");
seekBar.setMax(player.getDuration());
handler.removeCallbacks(updater);
handler.post(updater);
}catch(Exception e){
Toast.makeText(this,"تعذر التشغيل",Toast.LENGTH_SHORT).show();
}
}
void togglePlay(){
if(player==null){
if(!uris.isEmpty())playTrack(0);
return;
}
if(player.isPlaying()){
player.pause();
playBtn.setText("▶ تشغيل");
}else{
player.start();
playBtn.setText("⏸ إيقاف");
}
}
void nextTrack(){
if(!uris.isEmpty())playTrack((current+1)%uris.size());
}
void prevTrack(){
if(!uris.isEmpty())playTrack((current-1+uris.size())%uris.size());
}
Runnable updater=new Runnable(){
public void run(){
if(player!=null&&!seeking){
try{
seekBar.setProgress(player.getCurrentPosition());
timeText.setText(fmt(player.getCurrentPosition())+" / "+fmt(player.getDuration()));
}catch(Exception e){}
}
handler.postDelayed(this,500);
}
};
@Override protected void onDestroy(){
handler.removeCallbacks(updater);
if(player!=null)player.release();
super.onDestroy();
}
}
