package com.sawtiyati.app;
import android.app.*;import android.content.*;import android.database.Cursor;
import android.graphics.*;import android.graphics.drawable.*;import android.media.*;
import android.media.audiofx.*;import android.net.Uri;import android.os.*;
import android.provider.DocumentsContract;import android.text.*;import android.view.*;
import android.webkit.*;import android.widget.*;import java.util.*;import org.json.*;
public class MainActivity extends Activity{
ArrayList<Uri>allU=new ArrayList<>(),uris=new ArrayList<>();
ArrayList<String>allN=new ArrayList<>(),names=new ArrayList<>();
MediaPlayer mp=new MediaPlayer();Handler h=new Handler();SharedPreferences p;
ListView list;TextView now,time,folder;SeekBar seek;Button playBtn;
LinearLayout mainV,playerV,webV;WebView web;int cur=-1,page=0;
boolean favOnly=false;String curList=null;float tx,ty;long tt;
Equalizer eq;BassBoost bass;Runnable sleepR;
String[][]L={
{"صوتياتي","المصدر","إضافة مجلد","المفضلة","قوائم التشغيل","إضافة إلى قائمة","قائمة جديدة","الكل","بحث","اختر صوتية","صوتية","الإعدادات","الواجهة","اللغة","السرعة","التكرار","مؤقّت النوم","الصوت","تعزيز الباس","لا شيء هنا بعد","اسم القائمة","حذف","المكتبة","رجوع"},
{"Mes Audios","Source","Ajouter un dossier","Favoris","Playlists","Ajouter à une playlist","Nouvelle playlist","Tout","Rechercher","Choisissez un audio","audios","Réglages","Thème","Langue","Vitesse","Répéter","Minuterie","Son","Basses","Rien ici","Nom","Supprimer","Bibliothèque","Retour"},
{"My Audios","Source","Add folder","Favorites","Playlists","Add to playlist","New playlist","All","Search","Choose an audio","audios","Settings","Theme","Language","Speed","Repeat","Sleep timer","Sound","Bass boost","Nothing here yet","Name","Delete","Library","Back"},
{"Mis Audios","Fuente","Añadir carpeta","Favoritos","Listas","Añadir a lista","Nueva lista","Todo","Buscar","Elige un audio","audios","Ajustes","Tema","Idioma","Velocidad","Repetir","Temporizador","Sonido","Graves","Nada aquí","Nombre","Eliminar","Biblioteca","Volver"},
{"Iselwan-inu","Aɣbalu","Rnu aslag","Iḥemmlen","Tibdartin","Rnu ɣer tebdart","Tabdart tamaynut","Akk","Nadi","Fren aselwi","iselwan","Iɣewwaren","Aɣan","Tutlayt","Tazla","Ales","Aneggaru n yiḍes","Imesli","Bass","Ulac acemma","Isem","Kkes","Tasedlist","Uɣal"}};
String[]thN={"الزجاجي","الليل","النهار","البحر","الغابة","الرمل","الورد","البنفسج","الفحم","السماء"};
int[]bg={0xFF0A3D42,0xFF121212,0xFFF5F5F5,0xFF062A3A,0xFF0E2A18,0xFFF3E9D2,0xFFFFF0F3,0xFF1E1233,0xFF1C1C1E,0xFFE8F4FD};
int[]card={0x334D7C82,0xFF1E1E1E,0xFFFFFFFF,0xFF0B3D54,0xFF173D26,0xFFFFFFFF,0xFFFFFFFF,0xFF2C1B4D,0xFF2C2C2E,0xFFFFFFFF};
int[]fg={0xFFFFFFFF,0xFFFFFFFF,0xFF212121,0xFFE0F2F7,0xFFE8F5E9,0xFF4E342E,0xFF5D2331,0xFFEDE7F6,0xFFF2F2F7,0xFF103A5C};
int[]ac={0xFF2DD4BF,0xFFBB86FC,0xFF6200EE,0xFF4FC3F7,0xFF81C784,0xFF8D6E63,0xFFE91E63,0xFFB39DDB,0xFFFF9800,0xFF1E88E5};
String t(int i){return L[p.getInt("lang",0)][i];}
int th(){return p.getInt("theme",0);}
int dp(int v){return(int)(v*getResources().getDisplayMetrics().density);}
GradientDrawable rnd(int c,int r){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp(r));return g;}
TextView tv(String s,int size,int col){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(col);return v;}
protected void onCreate(Bundle b){super.onCreate(b);p=getSharedPreferences("s",0);
mp.setAudioAttributes(new AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).setUsage(AudioAttributes.USAGE_MEDIA).build());
mp.setOnCompletionListener(m->{int r=p.getInt("repeat",1);
if(r==2){m.seekTo(0);m.start();}else if(r==1&&cur>=0)play((cur+1)%uris.size());else upd();});
build();loadSources();tick();}
void build(){int T=th();FrameLayout root=new FrameLayout(this);
root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
new int[]{bg[T],Color.argb(255,Color.red(bg[T])/2,Color.green(bg[T])/2+40,Color.blue(bg[T])/2+40)}));
mainV=new LinearLayout(this);mainV.setOrientation(1);mainV.setPadding(dp(14),dp(14),dp(14),dp(14));
TextView title=tv(t(0),22,fg[T]);title.setTypeface(null,Typeface.BOLD);mainV.addView(title);
folder=tv("",12,fg[T]);mainV.addView(folder);
LinearLayout bar=new LinearLayout(this);bar.setOrientation(0);
bar.addView(tool("📁",t(1),v->showSource()));
bar.addView(tool("♥",t(3),v->{favOnly=!favOnly;curList=null;filter("");}));
bar.addView(tool("☰",t(4),v->showLists()));
bar.addView(tool("📚",t(22),v->showPage(2)));
bar.addView(tool("⚙",t(11),v->showSettings()));
mainV.addView(bar);
EditText search=new EditText(this);search.setHint(t(8));search.setTextColor(fg[T]);
search.setHintTextColor(fg[T]);search.setBackground(rnd(card[T],16));search.setPadding(dp(14),dp(8),dp(14),dp(8));
search.addTextChangedListener(new TextWatcher(){public void afterTextChanged(Editable e){filter(e.toString());}
public void beforeTextChanged(CharSequence s,int a,int b,int c){}
public void onTextChanged(CharSequence s,int a,int b,int c){}});
mainV.addView(search);
list=new ListView(this);list.setDivider(null);
list.setAdapter(new ArrayAdapter<String>(this,0,names){public View getView(int i,View cv,ViewGroup g){
LinearLayout row=new LinearLayout(MainActivity.this);row.setOrientation(0);
row.setPadding(dp(12),dp(10),dp(12),dp(10));row.setBackground(rnd(card[th()],14));
LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(4),0,dp(4));row.setLayoutParams(lp);
TextView n=tv(names.get(i),14,i==cur?ac[th()]:fg[th()]);n.setSingleLine(true);n.setEllipsize(TextUtils.TruncateAt.END);
row.addView(n,new LinearLayout.LayoutParams(0,-2,1));
TextView heart=tv(isFav(uris.get(i))?"♥":"♡",18,isFav(uris.get(i))?0xFFE91E63:fg[th()]);
heart.setPadding(dp(10),0,dp(4),0);heart.setOnClickListener(v->{toggleFav(uris.get(i),names.get(i));notifyDataSetChanged();});
row.addView(heart);return row;}});
list.setOnItemClickListener((a,v,i,id)->play(i));
list.setOnItemLongClickListener((a,v,i,id)->{addToList(i);return true;});
mainV.addView(list,new LinearLayout.LayoutParams(-1,0,1));
now=tv(cur>=0&&cur<names.size()?names.get(cur):t(9),14,fg[T]);now.setSingleLine(true);
now.setEllipsize(TextUtils.TruncateAt.END);mainV.addView(now);
seek=new SeekBar(this);seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
public void onProgressChanged(SeekBar s,int pr,boolean u){if(u&&mp.getDuration()>0)mp.seekTo(pr);}
public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});
mainV.addView(seek);time=tv("0:00 / 0:00",12,fg[T]);mainV.addView(time);
LinearLayout ctl=new LinearLayout(this);ctl.setGravity(Gravity.CENTER);
ctl.addView(ctlBtn("⏮",v->{if(cur>0)play(cur-1);}));
playBtn=ctlBtn("▶",v->toggle());ctl.addView(playBtn);
ctl.addView(ctlBtn("⏭",v->{if(cur>=0&&cur+1<uris.size())play(cur+1);}));
mainV.addView(ctl);root.addView(mainV);
playerV=new LinearLayout(this);playerV.setOrientation(1);playerV.setGravity(Gravity.CENTER);
playerV.setPadding(dp(24),dp(24),dp(24),dp(24));
TextView disc=tv("💿",110,fg[T]);disc.setGravity(Gravity.CENTER);playerV.addView(disc);
TextView pn=tv("",18,fg[T]);pn.setGravity(Gravity.CENTER);pn.setId(99);playerV.addView(pn);
Button back=new Button(this);back.setText(t(23));back.setOnClickListener(v->showPage(0));playerV.addView(back);
playerV.setVisibility(View.GONE);root.addView(playerV);
webV=new LinearLayout(this);webV.setOrientation(1);
Button wb=new Button(this);wb.setText(t(23));wb.setOnClickListener(v->showPage(0));webV.addView(wb);
web=new WebView(this);web.getSettings().setJavaScriptEnabled(true);
web.setWebViewClient(new WebViewClient());web.loadUrl("https://archive.org/details/audio");
webV.addView(web,new LinearLayout.LayoutParams(-1,0,1));webV.setVisibility(View.GONE);root.addView(webV);
setContentView(root);upd();}
LinearLayout tool(String icon,String label,View.OnClickListener c){
LinearLayout b=new LinearLayout(this);b.setOrientation(1);b.setGravity(Gravity.CENTER);
b.setPadding(dp(4),dp(6),dp(4),dp(6));b.setBackground(rnd(card[th()],16));
LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(3),dp(8),dp(3),dp(8));
b.setLayoutParams(lp);TextView i=tv(icon,17,fg[th()]);i.setGravity(Gravity.CENTER);b.addView(i);
TextView l=tv(label,9,fg[th()]);l.setGravity(Gravity.CENTER);l.setSingleLine(true);
l.setEllipsize(TextUtils.TruncateAt.END);b.addView(l);b.setOnClickListener(c);return b;}
Button ctlBtn(String s,View.OnClickListener c){Button b=new Button(this);b.setText(s);b.setTextSize(20);
b.setTextColor(fg[th()]);b.setBackground(rnd(card[th()],28));b.setOnClickListener(c);
LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(64),dp(56));lp.setMargins(dp(6),dp(4),dp(6),dp(4));
b.setLayoutParams(lp);return b;}
void showPage(int pg){page=pg;mainV.setVisibility(pg==0?View.VISIBLE:View.GONE);
playerV.setVisibility(pg==1?View.VISIBLE:View.GONE);webV.setVisibility(pg==2?View.VISIBLE:View.GONE);
if(pg==1){TextView pn=playerV.findViewById(99);pn.setText(cur>=0&&cur<names.size()?names.get(cur):t(9));}}
public boolean dispatchTouchEvent(MotionEvent e){
if(e.getAction()==MotionEvent.ACTION_DOWN){tx=e.getX();ty=e.getY();tt=System.currentTimeMillis();}
if(e.getAction()==MotionEvent.ACTION_UP){float dx=e.getX()-tx,dy=e.getY()-ty;
if(Math.abs(dx)>dp(90)&&Math.abs(dy)<dp(60)&&System.currentTimeMillis()-tt<500){
int[]pages={0,1,2};int idx=page;idx=dx<0?(idx+1)%3:(idx+2)%3;showPage(pages[idx]);return true;}}
return super.dispatchTouchEvent(e);}
void showSource(){try{JSONArray a=new JSONArray(p.getString("folders","[]"));
String[]items=new String[a.length()+1];for(int i=0;i<a.length();i++)items[i]="📁 "+Uri.parse(a.getString(i)).getLastPathSegment();
items[a.length()]="➕ "+t(2);
new AlertDialog.Builder(this).setTitle(t(1)).setItems(items,(d,w)->{
if(w==a.length()){Intent in=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
in.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
startActivityForResult(in,1);}
else new AlertDialog.Builder(this).setMessage(items[w]).setPositiveButton(t(21),(d2,w2)->{
try{a.remove(w);p.edit().putString("folders",a.toString()).apply();loadSources();}catch(Exception ex){}})
.setNegativeButton(t(23),null).show();}).show();}catch(Exception e){}}
protected void onActivityResult(int rq,int rs,Intent d){super.onActivityResult(rq,rs,d);
if(rq==1&&rs==RESULT_OK&&d!=null){Uri u=d.getData();
getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);
try{JSONArray a=new JSONArray(p.getString("folders","[]"));a.put(u.toString());
p.edit().putString("folders",a.toString()).apply();}catch(Exception e){}loadSources();}}
void loadSources(){allU.clear();allN.clear();
try{JSONArray a=new JSONArray(p.getString("folders","[]"));
for(int i=0;i<a.length();i++)scan(Uri.parse(a.getString(i)));}catch(Exception e){}
Collections.sort(allN,(x,y)->0);filter("");}
void scan(Uri tree){try{String id=DocumentsContract.getTreeDocumentId(tree);
Uri kids=DocumentsContract.buildChildDocumentsUriUsingTree(tree,id);
Cursor c=getContentResolver().query(kids,new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID,
DocumentsContract.Document.COLUMN_DISPLAY_NAME,DocumentsContract.Document.COLUMN_MIME_TYPE},null,null,null);
while(c!=null&&c.moveToNext()){String mime=c.getString(2),name=c.getString(1);
if(mime!=null&&mime.startsWith("audio")){allU.add(DocumentsContract.buildDocumentUriUsingTree(tree,c.getString(0)));allN.add(name);}}
if(c!=null)c.close();}catch(Exception e){}}
void filter(String q){uris.clear();names.clear();
if(curList!=null){try{JSONObject o=new JSONObject(p.getString("lists","{}"));
JSONArray a=o.optJSONArray(curList);if(a!=null)for(int i=0;i<a.length();i++){
JSONObject it=a.getJSONObject(i);uris.add(Uri.parse(it.getString("u")));names.add(it.getString("n"));}}catch(Exception e){}}
else for(int i=0;i<allU.size();i++){if(favOnly&&!isFav(allU.get(i)))continue;
if(q.isEmpty()||allN.get(i).toLowerCase().contains(q.toLowerCase())){uris.add(allU.get(i));names.add(allN.get(i));}}
folder.setText((favOnly?t(3):curList!=null?curList:t(1))+" • "+names.size()+" "+t(10));
if(list!=null&&list.getAdapter()!=null)((ArrayAdapter)list.getAdapter()).notifyDataSetChanged();}
boolean isFav(Uri u){return p.getStringSet("favs",new HashSet<>()).contains(u.toString());}
void toggleFav(Uri u,String n){Set<String>s=new HashSet<>(p.getStringSet("favs",new HashSet<>()));
if(s.contains(u.toString()))s.remove(u.toString());else s.add(u.toString());
p.edit().putStringSet("favs",s).apply();if(favOnly)filter("");}
void showLists(){try{JSONObject o=new JSONObject(p.getString("lists","{}"));
ArrayList<String>ks=new ArrayList<>();Iterator<String>it=o.keys();while(it.hasNext())ks.add(it.next());
String[]items=new String[ks.size()+2];items[0]=t(7);for(int i=0;i<ks.size();i++)items[i+1]="☰ "+ks.get(i);
items[ks.size()+1]="➕ "+t(6);
new AlertDialog.Builder(this).setTitle(t(4)).setItems(items,(d,w)->{
if(w==0){curList=null;favOnly=false;filter("");}
else if(w==ks.size()+1)newList(null);
else{curList=ks.get(w-1);favOnly=false;filter("");}}).show();}catch(Exception e){}}
void newList(Integer idx){EditText e=new EditText(this);e.setHint(t(20));
new AlertDialog.Builder(this).setTitle(t(6)).setView(e).setPositiveButton("OK",(d,w)->{
String n=e.getText().toString().trim();if(n.isEmpty())return;
try{JSONObject o=new JSONObject(p.getString("lists","{}"));
if(!o.has(n))o.put(n,new JSONArray());p.edit().putString("lists",o.toString()).apply();
if(idx!=null)addTo(n,idx);}catch(Exception ex){}}).setNegativeButton(t(23),null).show();}
void addToList(int idx){try{JSONObject o=new JSONObject(p.getString("lists","{}"));
ArrayList<String>ks=new ArrayList<>();Iterator<String>it=o.keys();while(it.hasNext())ks.add(it.next());
String[]items=new String[ks.size()+1];for(int i=0;i<ks.size();i++)items[i]=ks.get(i);
items[ks.size()]="➕ "+t(6);
new AlertDialog.Builder(this).setTitle(t(5)).setItems(items,(d,w)->{
if(w==ks.size())newList(idx);else addTo(ks.get(w),idx);}).show();}catch(Exception e){}}
void addTo(String listName,int idx){try{JSONObject o=new JSONObject(p.getString("lists","{}"));
JSONArray a=o.optJSONArray(listName);if(a==null)a=new JSONArray();
JSONObject it=new JSONObject();it.put("u",uris.get(idx).toString());it.put("n",names.get(idx));
a.put(it);o.put(listName,a);p.edit().putString("lists",o.toString()).apply();
Toast.makeText(this,"✓ "+listName,Toast.LENGTH_SHORT).show();}catch(Exception e){}}
void play(int i){if(i<0||i>=uris.size())return;cur=i;
try{mp.reset();mp.setDataSource(this,uris.get(i));mp.prepare();
mp.setPlaybackParams(mp.getPlaybackParams().setSpeed(p.getFloat("speed",1f)));
mp.start();p.edit().putString("last",uris.get(i).toString()).apply();}catch(Exception e){}
if(list.getAdapter()!=null)((ArrayAdapter)list.getAdapter()).notifyDataSetChanged();upd();}
void toggle(){if(cur<0){if(!uris.isEmpty())play(0);return;}
if(mp.isPlaying())mp.pause();else mp.start();upd();}
void upd(){if(playBtn!=null)playBtn.setText(mp.isPlaying()?"⏸":"▶");
if(now!=null&&cur>=0&&cur<names.size())now.setText(names.get(cur));}
String fmt(int ms){int s=ms/1000;return(s/60)+":"+String.format("%02d",s%60);}
void tick(){h.postDelayed(()->{try{if(mp.getDuration()>0){seek.setMax(mp.getDuration());
seek.setProgress(mp.getCurrentPosition());
time.setText(fmt(mp.getCurrentPosition())+" / "+fmt(mp.getDuration()));}}catch(Exception e){}
upd();tick();},500);}
void showSettings(){String[]items={t(12)+": "+thN[th()],t(13),t(14)+": "+p.getFloat("speed",1f)+"x",
t(15)+": "+p.getInt("repeat",1),t(16),t(17),t(19)};
new AlertDialog.Builder(this).setTitle(t(11)).setItems(items,(d,w)->{
if(w==0)new AlertDialog.Builder(this).setTitle(t(12)).setItems(thN,(d2,w2)->{
p.edit().putInt("theme",w2).apply();build();filter("");}).show();
else if(w==1)new AlertDialog.Builder(this).setTitle(t(13))
.setItems(new String[]{"العربية","Français","English","Español","Tamazight"},(d2,w2)->{
p.edit().putInt("lang",w2).apply();build();filter("");}).show();
else if(w==2){float[]sp={0.5f,0.75f,1f,1.25f,1.5f,2f};String[]ss={"0.5x","0.75x","1x","1.25x","1.5x","2x"};
new AlertDialog.Builder(this).setTitle(t(14)).setItems(ss,(d2,w2)->{p.edit().putFloat("speed",sp[w2]).apply();
try{mp.setPlaybackParams(mp.getPlaybackParams().setSpeed(sp[w2]));}catch(Exception e){}}).show();}
else if(w==3)new AlertDialog.Builder(this).setTitle(t(15))
.setItems(new String[]{"✕","↻ "+t(7),"↻ 1"},(d2,w2)->p.edit().putInt("repeat",w2).apply()).show();
else if(w==4){int[]min={5,10,15,30,60};String[]ms={"5","10","15","30","60"};
new AlertDialog.Builder(this).setTitle(t(16)).setItems(ms,(d2,w2)->{
if(sleepR!=null)h.removeCallbacks(sleepR);
sleepR=()->{if(mp.isPlaying())mp.pause();upd();};
h.postDelayed(sleepR,min[w2]*60000L);}).show();}
else if(w==5)showEq();
else if(w==6){try{if(bass==null){bass=new BassBoost(0,mp.getAudioSessionId());bass.setEnabled(true);}
bass.setStrength((short)(bass.getRoundedStrength()>0?0:600));}catch(Exception e){}}}).show();}
void showEq(){try{if(eq==null){eq=new Equalizer(0,mp.getAudioSessionId());eq.setEnabled(true);}
String[]presets=new String[eq.getNumberOfPresets()];
for(short i=0;i<presets.length;i++)presets[i]=eq.getPresetName(i);
new AlertDialog.Builder(this).setTitle(t(17)).setItems(presets,(d,w)->eq.usePreset((short)w)).show();
}catch(Exception e){Toast.makeText(this,t(9),Toast.LENGTH_SHORT).show();}}
public void onBackPressed(){if(page!=0)showPage(0);else super.onBackPressed();}
protected void onDestroy(){super.onDestroy();try{mp.release();}catch(Exception e){}}
}
