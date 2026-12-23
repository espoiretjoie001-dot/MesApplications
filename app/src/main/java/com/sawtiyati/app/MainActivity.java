package com.sawtiyati.app;
import android.*;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.*;
import android.media.audiofx.*;
import android.net.Uri;
import android.os.*;
import android.provider.DocumentsContract;
import android.text.*;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.util.*;
import org.json.*;
public class MainActivity extends Activity {
ArrayList<Uri> allUris = new ArrayList<>(), uris = new ArrayList<>();
ArrayList<String> allNames = new ArrayList<>(), names = new ArrayList<>();
ArrayList<String> libTitles = new ArrayList<>(), libIds = new ArrayList<>();
ArrayAdapter<String> adapter, libAdapter;
Equalizer eq;
BassBoost bass;
Handler handler = new Handler();
TextView nowText, timeText, folderText, nowText2, timeText2, libStatus;
SeekBar seekBar, seekBar2;
IconView playBtn, playBtn2;
LinearLayout mainView, settingsView, eqView, themeView, playerView,
langView, youtubeView, libraryView;
LinearLayout repeatBox, speedBox, sleepBox, toolsRow;
boolean radioMode=false; java.util.HashMap<String,Bitmap> logoCache=new java.util.HashMap<>();
WebView web;
DiscView disc;
SharedPreferences prefs;
boolean seeking = false;
int previewTheme = -1;
Runnable sleepRunnable;
boolean favOnly=false; String curList=null;
boolean selectMode=false; java.util.HashSet<String> selected=new java.util.HashSet<>();
float touchX=0,touchY=0; long touchTime=0;
ArrayList<String> radioNames = new ArrayList<>(), radioUrls = new ArrayList<>(), radioLogos = new ArrayList<>();
ArrayList<String> libUrls = new ArrayList<>();
LinearLayout playerFrom;
ArrayAdapter<String> radioAdapter;
TextView radioStatus;
Button countryBtn;
String[] countryNames = {"الكل","المغرب","الجزائر","تونس","مصر","السعودية",
"الإمارات","قطر","الكويت","الأردن","لبنان","العراق","سوريا","اليمن",
"ليبيا","السودان","فلسطين","موريتانيا","فرنسا","إسبانيا","إيطاليا",
"ألمانيا","بريطانيا","أمريكا","كندا","تركيا"};
String[] countryCodes = {"","MA","DZ","TN","EG","SA","AE","QA","KW","JO",
"LB","IQ","SY","YE","LY","SD","PS","MR","FR","ES","IT","DE","GB",
"US","CA","TR"};
String[] langNames = {"العربية", "Français", "English", "Español", "Tamazight"};
String[][] L = {
{"صوتياتي","اختيار مجلد الصوتيات","بحث داخل المجلد","الصوت","الواجهة","الإعدادات","اللغة",
"اختر صوتية للتشغيل","رجوع","السرعة","التكرار","إيقاف","الكل","واحدة",
"تشغيل التالية تلقائيًا","مفعّل","معطّل","مدة التقديم والترجيع","ثانية","مؤقّت النوم",
"دقيقة","ترتيب القائمة","تصاعدي","تنازلي","استئناف آخر موضع","آخر استماع",
"صوتية","إعدادات جاهزة","ضبط يدوي","تعزيز الباس","إعادة تعيين","شغّل صوتية أولًا",
"تطبيق هذه الواجهة","المصدر","المكتبة الحرة","ابحث في المكتبة الحرة","جارٍ البحث...",
"لا نتائج","جارٍ التحميل للتشغيل...","بدأ التحميل","المكتبة الحرة: شغّل أو حمّل","إضافة مجلد","المفضلة","قوائم التشغيل","إضافة إلى قائمة","قائمة جديدة","حذف","اسم القائمة","الكل","الراديو","ابحث عن محطة","لا يوجد تطبيق راديو FM في الهاتف","مباشر","الدولة"},
{"Mes Audios","Choisir le dossier audio","Rechercher dans le dossier","Son","Thème","Réglages","Langue",
"Choisissez un audio","Retour","Vitesse","Répéter","Non","Tout","Un",
"Lecture automatique","Activé","Désactivé","Avance / retour","secondes","Minuterie sommeil",
"minutes","Tri de la liste","Croissant","Décroissant","Reprendre la position","Dernière écoute",
"audios","Préréglages","Manuel","Renfort des basses","Réinitialiser","Lancez d'abord un audio",
"Appliquer ce thème","Source","Bibliothèque libre","Rechercher dans la bibliothèque","Recherche...",
"Aucun résultat","Chargement...","Téléchargement commencé","Bibliothèque libre : lire ou télécharger","Ajouter un dossier","Favoris","Playlists","Ajouter à une playlist","Nouvelle playlist","Supprimer","Nom de la playlist","Tout","Radio","Rechercher une station","Aucune application radio FM","En direct","Pays"},
{"My Audios","Choose audio folder","Search in folder","Sound","Theme","Settings","Language",
"Choose an audio","Back","Speed","Repeat","Off","All","One",
"Autoplay next","On","Off","Skip duration","seconds","Sleep timer",
"minutes","List order","Ascending","Descending","Resume last position","Last played",
"audios","Presets","Manual","Bass boost","Reset","Play an audio first",
"Apply this theme","Source","Free Library","Search the free library","Searching...",
"No results","Loading...","Download started","Free library: play or download","Add folder","Favorites","Playlists","Add to playlist","New playlist","Delete","Playlist name","All","Radio","Search a station","No FM radio app","Live","Country"},
{"Mis Audios","Elegir carpeta de audio","Buscar en la carpeta","Sonido","Tema","Ajustes","Idioma",
"Elige un audio","Volver","Velocidad","Repetir","No","Todo","Uno",
"Reproducción automática","Activado","Desactivado","Salto","segundos","Temporizador",
"minutos","Orden de la lista","Ascendente","Descendente","Reanudar posición","Último audio",
"audios","Preajustes","Manual","Refuerzo de graves","Restablecer","Reproduce un audio primero",
"Aplicar este tema","Fuente","Biblioteca libre","Buscar en la biblioteca","Buscando...",
"Sin resultados","Cargando...","Descarga iniciada","Biblioteca libre: reproducir o descargar","Añadir carpeta","Favoritos","Listas","Añadir a lista","Nueva lista","Eliminar","Nombre de la lista","Todo","Radio","Buscar una emisora","Sin aplicación de radio FM","En vivo","País"},
{"Imsliwen-iw","Fren aslag n yimsliwen","Nadi deg uslag","Imesli","Aneɣmis","Iɣewwaren","Tutlayt",
"Fren imesli","Uɣal","Tazzla","Ales","Ala","Akk","Yiwen",
"Aselkem awurman","Yermed","Yemdel","Tanzagt n usikel","tisinin","Asrag n yiḍes",
"tidqiqin","Amizzwer n tebdart","S ufella","S wadda","Ales anida teḥbes","Anida tesliḍ aneggaru",
"imsliwen","Iɣewwaren iḥeḍren","S ufus","Anerni n bass","Ales iɣewwaren","Selkem imesli d amezwaru",
"Ssexdem aneɣmis-a","Aɣbalu","Taseddart tilellit","Nadi deg tseddart","La inadi...",
"Ulac igemmaḍ","La isali...","Asider yebda","Taseddart tilellit: selkem neɣ sider","Rnu aslag","Iḥemmlen","Tibdartin","Rnu ɣer tebdart","Tabdart tamaynut","Kkes","Isem n tebdart","Akk","Radio","Nadi ɣef umata","Ulac asnas n radio FM","Srid","Tamurt"}
};
int lang() { return prefs.getInt("lang", 0); }
String t(int i) { return L[lang()][i]; }
String[][] themeNames = {
{"داكن","وردي","أطفال","كلاسيكي","طبيعة","ليلي","خشبي","رخامي","جلدي","معدني","زجاجي"},
{"Sombre","Rose","Enfants","Classique","Nature","Nuit","Bois","Marbre","Cuir","Métal","Verre"},
{"Dark","Pink","Kids","Classic","Nature","Night","Wood","Marble","Leather","Metal","Glass"},
{"Oscuro","Rosa","Niños","Clásico","Naturaleza","Noche","Madera","Mármol","Cuero","Metal","Cristal"},
{"Ameslus","Aweṛdi","Igerdan","Aklasiki","Tagama","Iḍ","Asɣar","Amarbre","Aglim","Uzzal","Zzǧaj"}
};
String themeName(int i) { return themeNames[lang()][i]; }
String[] themeBg    = {"#0B1220","#FFF5F8","#FFFBEB","#FAF6EE","#F0F7F0",
"#150E24","#6B421C","#F4F4F5","#33200F","#5B616B","#0A3D42"};
String[] themeCard  = {"#141E33","#FFFFFF","#FFFFFF","#FFFFFF","#FFFFFF",
"#20153D","#B33A2410","#E6FFFFFF","#B31F1208","#40262B33","#334D7C82"};
String[] themeFg    = {"#F1F5F9","#831843","#292524","#44403C","#14532D",
"#EDE9FE","#FFF7ED","#27272A","#FDE68A","#FFFFFF","#FFFFFF"};
String[] themeAccent= {"#3B82F6","#EC4899","#F97316","#A16207","#16A34A",
"#8B5CF6","#E8A33D","#57534E","#D97706","#F59E0B","#2DD4BF"};
int[] themeTexture  = {0,0,0,0,0,0,1,2,3,4,5};
int theme() { return prefs.getInt("theme", 0); }
int bg() { return Color.parseColor(themeBg[theme()]); }
int card() { return Color.parseColor(themeCard[theme()]); }
int fg() { return Color.parseColor(themeFg[theme()]); }
int accent() { return Color.parseColor(themeAccent[theme()]); }
boolean child() { return theme() == 2; }
int textSize(int b) { return child() ? b + 3 : b; }
MediaPlayer player() { return PlaybackService.player; }
int current() { return PlaybackService.current; }
class IconView extends View {
String type;
boolean playing = false, filled = false;
int colorOverride = 0, accentOverride = 0;
Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
IconView(String type) { super(MainActivity.this); this.type = type; }
@Override protected void onDraw(Canvas c) {
super.onDraw(c);
float w = getWidth(), h = getHeight(), cx = w / 2, cy = h / 2;
float u = Math.min(w, h) / 100f;
if (filled) {
p.setStyle(Paint.Style.FILL);
p.setColor(accentOverride != 0 ? accentOverride : accent());
c.drawCircle(cx, cy, Math.min(w, h) / 2 - 4, p);
}
int col = filled ? Color.WHITE
: (colorOverride != 0 ? colorOverride : fg());
p.setColor(col);
p.setStrokeCap(Paint.Cap.ROUND);
p.setStrokeJoin(Paint.Join.ROUND);
switch (type) {
case "play":
p.setStyle(Paint.Style.FILL);
if (playing) {
c.drawRoundRect(cx - 16*u, cy - 20*u, cx - 5*u, cy + 20*u, 4*u, 4*u, p);
c.drawRoundRect(cx + 5*u, cy - 20*u, cx + 16*u, cy + 20*u, 4*u, 4*u, p);
} else {
Path tr = new Path();
tr.moveTo(cx - 13*u, cy - 21*u);
tr.lineTo(cx - 13*u, cy + 21*u);
tr.lineTo(cx + 22*u, cy);
tr.close();
c.drawPath(tr, p);
}
break;
case "download":
p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(6*u);
c.drawLine(cx, cy - 30*u, cx, cy + 12*u, p);
Path dl = new Path();
dl.moveTo(cx - 18*u, cy - 4*u);
dl.lineTo(cx, cy + 16*u);
dl.lineTo(cx + 18*u, cy - 4*u);
c.drawPath(dl, p);
Path tray = new Path();
tray.moveTo(cx - 28*u, cy + 14*u);
tray.lineTo(cx - 28*u, cy + 30*u);
tray.lineTo(cx + 28*u, cy + 30*u);
tray.lineTo(cx + 28*u, cy + 14*u);
c.drawPath(tray, p);
break;
case "next": case "prev": {
float dir = type.equals("next") ? 1 : -1;
p.setStyle(Paint.Style.FILL);
Path tr = new Path();
tr.moveTo(cx - dir * 18*u, cy - 18*u);
tr.lineTo(cx - dir * 18*u, cy + 18*u);
tr.lineTo(cx + dir * 10*u, cy);
tr.close();
c.drawPath(tr, p);
c.drawRoundRect(cx + dir * 14*u - 3*u, cy - 18*u,
cx + dir * 14*u + 3*u, cy + 18*u, 3*u, 3*u, p);
break;
}
case "ff": case "rew": {
float dir = type.equals("ff") ? 1 : -1;
p.setStyle(Paint.Style.FILL);
for (int i = 0; i < 2; i++) {
float ox = cx + dir * (i * 22 - 22) * u;
Path tr = new Path();
tr.moveTo(ox - dir * 12*u, cy - 17*u);
tr.lineTo(ox - dir * 12*u, cy + 17*u);
tr.lineTo(ox + dir * 14*u, cy);
tr.close();
c.drawPath(tr, p);
}
break;
}
case "sliders":
p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(6*u);
float[] ys = {cy - 22*u, cy, cy + 22*u};
float[] xs = {cx + 10*u, cx - 14*u, cx + 16*u};
for (int i = 0; i < 3; i++) {
c.drawLine(cx - 30*u, ys[i], cx + 30*u, ys[i], p);
p.setStyle(Paint.Style.FILL);
c.drawCircle(xs[i], ys[i], 9*u, p);
p.setStyle(Paint.Style.STROKE);
}
break;
case "folder":
p.setStyle(Paint.Style.FILL);
Path f = new Path();
f.moveTo(cx - 34*u, cy + 26*u);
f.lineTo(cx - 34*u, cy - 24*u);
f.lineTo(cx - 12*u, cy - 24*u);
f.lineTo(cx - 2*u, cy - 12*u);
f.lineTo(cx + 34*u, cy - 12*u);
f.lineTo(cx + 34*u, cy + 26*u);
f.close();
c.drawPath(f, p);
break;
case "book":
p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(6*u);
c.drawRoundRect(cx - 26*u, cy - 32*u, cx + 26*u, cy + 32*u, 8*u, 8*u, p);
c.drawLine(cx, cy - 32*u, cx, cy + 32*u, p);
c.drawLine(cx - 18*u, cy - 14*u, cx - 7*u, cy - 14*u, p);
c.drawLine(cx - 18*u, cy, cx - 7*u, cy, p);
c.drawLine(cx + 7*u, cy - 14*u, cx + 18*u, cy - 14*u, p);
c.drawLine(cx + 7*u, cy, cx + 18*u, cy, p);
break;
case "radio":
p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(6*u);
c.drawRoundRect(cx - 34*u, cy - 12*u, cx + 34*u, cy + 30*u, 10*u, 10*u, p);
c.drawLine(cx - 28*u, cy - 12*u, cx + 18*u, cy - 38*u, p);
p.setStyle(Paint.Style.FILL);
c.drawCircle(cx + 20*u, cy - 39*u, 6*u, p);
c.drawCircle(cx - 17*u, cy + 9*u, 11*u, p);
p.setColor(filled ? accent() : bg());
c.drawCircle(cx - 17*u, cy + 9*u, 5*u, p);
p.setColor(col);
c.drawCircle(cx + 14*u, cy + 2*u, 4*u, p);
c.drawCircle(cx + 25*u, cy + 2*u, 4*u, p);
c.drawRoundRect(cx + 8*u, cy + 14*u, cx + 28*u, cy + 20*u, 3*u, 3*u, p);
break;
case "palette":
p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(6*u);
c.drawCircle(cx, cy, 32*u, p);
p.setStyle(Paint.Style.FILL);
c.drawCircle(cx - 16*u, cy - 12*u, 7*u, p);
c.drawCircle(cx + 4*u, cy - 20*u, 7*u, p);
c.drawCircle(cx + 19*u, cy - 4*u, 7*u, p);
c.drawCircle(cx - 18*u, cy + 12*u, 7*u, p);
break;
case "gear":
p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(7*u);
for (int i = 0; i < 8; i++) {
double a = Math.toRadians(i * 45);
c.drawLine(cx + (float) Math.cos(a) * 20*u, cy + (float) Math.sin(a) * 20*u,
cx + (float) Math.cos(a) * 33*u, cy + (float) Math.sin(a) * 33*u, p);
}
c.drawCircle(cx, cy, 19*u, p);
p.setStyle(Paint.Style.FILL);
c.drawCircle(cx, cy, 7*u, p);
break;
case "heart": {
p.setStyle(filled ? Paint.Style.FILL : Paint.Style.STROKE);
p.setStrokeWidth(6*u);
Path heart = new Path();
heart.moveTo(cx, cy + 28*u);
heart.cubicTo(cx - 38*u, cy + 2*u, cx - 30*u, cy - 30*u, cx - 13*u, cy - 30*u);
heart.cubicTo(cx - 4*u, cy - 30*u, cx, cy - 22*u, cx, cy - 15*u);
heart.cubicTo(cx, cy - 22*u, cx + 4*u, cy - 30*u, cx + 13*u, cy - 30*u);
heart.cubicTo(cx + 30*u, cy - 30*u, cx + 38*u, cy + 2*u, cx, cy + 28*u);
c.drawPath(heart, p);
break;
}
case "list":
p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(6*u);
for (int i = 0; i < 3; i++) {
float y = cy - 22*u + i * 22*u;
p.setStyle(Paint.Style.FILL);
c.drawCircle(cx - 28*u, y, 5*u, p);
p.setStyle(Paint.Style.STROKE);
c.drawLine(cx - 14*u, y, cx + 30*u, y, p);
}
break;
case "back":
p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(7*u);
c.drawLine(cx + 26*u, cy, cx - 24*u, cy, p);
Path bk = new Path();
bk.moveTo(cx - 4*u, cy - 20*u);
bk.lineTo(cx - 26*u, cy);
bk.lineTo(cx - 4*u, cy + 20*u);
c.drawPath(bk, p);
break;
case "gauge":
p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(6*u);
c.drawArc(cx - 32*u, cy - 26*u, cx + 32*u, cy + 38*u, 180, 180, false, p);
c.drawLine(cx, cy + 6*u, cx + 18*u, cy - 16*u, p);
p.setStyle(Paint.Style.FILL);
c.drawCircle(cx, cy + 6*u, 7*u, p);
break;
case "repeat":
p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(6*u);
c.drawArc(cx - 28*u, cy - 28*u, cx + 28*u, cy + 28*u, -40, 250, false, p);
c.drawArc(cx - 28*u, cy - 28*u, cx + 28*u, cy + 28*u, 140, 250, false, p);
p.setStyle(Paint.Style.FILL);
Path a1 = new Path();
a1.moveTo(cx + 30*u, cy - 24*u);
a1.lineTo(cx + 12*u, cy - 30*u);
a1.lineTo(cx + 24*u, cy - 8*u);
a1.close(); c.drawPath(a1, p);
Path a2 = new Path();
a2.moveTo(cx - 30*u, cy + 24*u);
a2.lineTo(cx - 12*u, cy + 30*u);
a2.lineTo(cx - 24*u, cy + 8*u);
a2.close(); c.drawPath(a2, p);
break;
case "moon":
p.setStyle(Paint.Style.FILL);
Path moon = new Path();
moon.addCircle(cx, cy, 30*u, Path.Direction.CW);
Path cut = new Path();
cut.addCircle(cx + 16*u, cy - 14*u, 25*u, Path.Direction.CW);
moon.op(cut, Path.Op.DIFFERENCE);
c.drawPath(moon, p);
break;
case "check":
p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(8*u);
Path ck = new Path();
ck.moveTo(cx - 26*u, cy + 2*u);
ck.lineTo(cx - 8*u, cy + 20*u);
ck.lineTo(cx + 28*u, cy - 22*u);
c.drawPath(ck, p);
break;
case "globe":
p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(6*u);
c.drawCircle(cx, cy, 32*u, p);
c.drawOval(cx - 15*u, cy - 32*u, cx + 15*u, cy + 32*u, p);
c.drawLine(cx - 32*u, cy, cx + 32*u, cy, p);
c.drawLine(cx - 27*u, cy - 18*u, cx + 27*u, cy - 18*u, p);
c.drawLine(cx - 27*u, cy + 18*u, cx + 27*u, cy + 18*u, p);
break;
case "plus":
p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(8*u);
c.drawLine(cx, cy - 28*u, cx, cy + 28*u, p);
c.drawLine(cx - 28*u, cy, cx + 28*u, cy, p);
break;
case "music":
p.setStyle(Paint.Style.FILL);
c.drawCircle(cx - 14*u, cy + 22*u, 11*u, p);
c.drawCircle(cx + 20*u, cy + 16*u, 11*u, p);
p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(6*u);
c.drawLine(cx - 4*u, cy + 22*u, cx - 4*u, cy - 26*u, p);
c.drawLine(cx + 30*u, cy + 16*u, cx + 30*u, cy - 32*u, p);
c.drawLine(cx - 4*u, cy - 26*u, cx + 30*u, cy - 32*u, p);
break;
}
}
}
class DiscView extends View {
float angle = 0;
int accentOverride = 0;
Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
DiscView() { super(MainActivity.this); }
@Override protected void onDraw(Canvas c) {
super.onDraw(c);
float cx = getWidth() / 2f, cy = getHeight() / 2f;
float r = Math.min(cx, cy) - 10;
p.setStyle(Paint.Style.FILL);
p.setColor(Color.parseColor("#111111"));
c.drawCircle(cx, cy, r, p);
p.setStyle(Paint.Style.STROKE);
for (float rr = r * 0.45f; rr < r * 0.97f; rr += r * 0.045f) {
p.setColor(Color.parseColor("#2A2A2A"));
p.setStrokeWidth(2);
c.drawCircle(cx, cy, rr, p);
}
p.setColor(Color.parseColor("#33FFFFFF"));
p.setStrokeWidth(r * 0.16f);
c.drawArc(cx - r * 0.78f, cy - r * 0.78f, cx + r * 0.78f, cy + r * 0.78f,
angle, 55, false, p);
c.drawArc(cx - r * 0.78f, cy - r * 0.78f, cx + r * 0.78f, cy + r * 0.78f,
angle + 180, 55, false, p);
p.setStyle(Paint.Style.FILL);
p.setColor(accentOverride != 0 ? accentOverride : accent());
c.drawCircle(cx, cy, r * 0.34f, p);
p.setColor(Color.WHITE);
c.drawCircle(cx, cy, r * 0.05f, p);
}
}
void animateDisc() {
handler.postDelayed(() -> {
if (disc != null && playerView.getVisibility() == View.VISIBLE
&& player() != null && player().isPlaying()) {
disc.angle += 2.5f;
disc.invalidate();
}
animateDisc();
}, 40);
}
class TextureDrawable extends Drawable {
int type, base;
Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
TextureDrawable(int type, int base) { this.type = type; this.base = base; }
@Override public void draw(Canvas c) {
Rect r = getBounds();
float w = r.width(), h = r.height();
p.setStyle(Paint.Style.FILL);
if (type == 4) p.setShader(new LinearGradient(0, 0, w, h,
Color.parseColor("#7D838D"), Color.parseColor("#494F58"), Shader.TileMode.CLAMP));
else if (type == 1) p.setShader(new LinearGradient(0, 0, 0, h,
Color.parseColor("#7A4E24"), Color.parseColor("#4E2F10"), Shader.TileMode.CLAMP));
else if (type == 5) p.setShader(new LinearGradient(0, 0, w, h,
Color.parseColor("#0E5A63"), Color.parseColor("#062A30"), Shader.TileMode.CLAMP));
else { p.setShader(null); p.setColor(base); }
c.drawRect(r, p);
p.setShader(null);
Random rnd = new Random(42);
if (type == 1) {
for (int i = 0; i < 70; i++) {
float y = rnd.nextFloat() * h;
p.setColor(rnd.nextBoolean() ? Color.parseColor("#2E000000")
: Color.parseColor("#1AFFE0B2"));
p.setStyle(Paint.Style.STROKE);
p.setStrokeWidth(1 + rnd.nextFloat() * 2);
Path path = new Path();
path.moveTo(0, y);
for (float x = 0; x <= w; x += 50)
path.lineTo(x, y + (float) Math.sin(x / 110f + i) * 5);
c.drawPath(path, p);
}
} else if (type == 2) {
for (int i = 0; i < 26; i++) {
p.setColor(Color.parseColor(i % 2 == 0 ? "#14FFFFFF" : "#0D000000"));
p.setStyle(Paint.Style.STROKE);
p.setStrokeWidth(1 + rnd.nextFloat() * 3);
Path path = new Path();
float x = rnd.nextFloat() * w, y = 0;
path.moveTo(x, y);
while (y < h) {
x += (rnd.nextFloat() - 0.5f) * 180;
y += 60 + rnd.nextFloat() * 120;
path.lineTo(x, y);
}
c.drawPath(path, p);
}
} else if (type == 3) {
for (int i = 0; i < 9000; i++) {
p.setColor(rnd.nextBoolean() ? Color.parseColor("#14000000")
: Color.parseColor("#10FFE0B2"));
p.setStyle(Paint.Style.FILL);
c.drawCircle(rnd.nextFloat() * w, rnd.nextFloat() * h, 1.4f, p);
}
} else if (type == 4) {
for (int i = 0; i < 260; i++) {
float y = rnd.nextFloat() * h;
p.setColor(rnd.nextBoolean() ? Color.parseColor("#12FFFFFF")
: Color.parseColor("#12000000"));
p.setStyle(Paint.Style.STROKE);
p.setStrokeWidth(1);
c.drawLine(0, y, w, y, p);
}
} else if (type == 5) {
for (int i = 0; i < 8; i++) {
p.setColor(Color.parseColor("#26FFFFFF"));
p.setStyle(Paint.Style.FILL);
Path path = new Path();
float y = rnd.nextFloat() * h;
path.moveTo(0, y);
path.lineTo(w, y - 260);
path.lineTo(w, y - 120);
path.lineTo(0, y + 140);
path.close();
c.drawPath(path, p);
}
}
}
@Override public void setAlpha(int a) {}
@Override public void setColorFilter(ColorFilter cf) {}
@Override public int getOpacity() { return PixelFormat.OPAQUE; }
}
Drawable bgDrawable() {
int tex = themeTexture[theme()];
return tex == 0 ? new ColorDrawable(bg()) : new TextureDrawable(tex, bg());
}
IconView icon(String type, int size) {
IconView v = new IconView(type);
v.setLayoutParams(new LinearLayout.LayoutParams(size, size));
return v;
}
TextView label(String s, int size) {
TextView tv = new TextView(this);
tv.setText(s);
tv.setTextColor(fg());
tv.setTextSize(textSize(size));
return tv;
}
void marquee(TextView tv) {
tv.setSingleLine(true);
tv.setEllipsize(TextUtils.TruncateAt.MARQUEE);
tv.setMarqueeRepeatLimit(-1);
tv.setSelected(true);
}
GradientDrawable rounded(int color, int radius) {
GradientDrawable g = new GradientDrawable();
g.setColor(color);
g.setCornerRadius(radius);
return g;
}
Button pillBtn(String s) {
Button b = new Button(this);
b.setText(s);
b.setAllCaps(false);
b.setTextColor(fg());
b.setTextSize(textSize(16));
b.setBackground(rounded(card(), 60));
LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
lp.setMargins(0, 10, 0, 10);
b.setLayoutParams(lp);
b.setPadding(40, 34, 40, 34);
return b;
}
LinearLayout page() {
LinearLayout root = new LinearLayout(this);
root.setOrientation(LinearLayout.VERTICAL);
root.setPadding(36, 90, 36, 36);
root.setBackground(bgDrawable());
root.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
return root;
}
View spacer() {
View v = new View(this);
v.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1));
return v;
}
void show(LinearLayout v) {
mainView.setVisibility(View.GONE);
settingsView.setVisibility(View.GONE);
eqView.setVisibility(View.GONE);
themeView.setVisibility(View.GONE);
playerView.setVisibility(View.GONE);
langView.setVisibility(View.GONE);
youtubeView.setVisibility(View.GONE);
libraryView.setVisibility(View.GONE);
v.setVisibility(View.VISIBLE);
}
@Override protected void onCreate(Bundle b) {
super.onCreate(b);
prefs = getSharedPreferences("sawtiyati", MODE_PRIVATE);
if (Build.VERSION.SDK_INT >= 33)
requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 2);
mainView = buildMain();
settingsView = buildSettings();
eqView = buildEq();
themeView = buildThemes();
playerView = buildPlayer();
langView = buildLanguages();
youtubeView = buildYoutube();
libraryView = buildLibrary();
FrameLayout frame = new FrameLayout(this);
frame.setBackground(bgDrawable());
settingsView.setVisibility(View.GONE);
eqView.setVisibility(View.GONE);
themeView.setVisibility(View.GONE);
playerView.setVisibility(View.GONE);
langView.setVisibility(View.GONE);
youtubeView.setVisibility(View.GONE);
libraryView.setVisibility(View.GONE);
frame.addView(mainView); frame.addView(playerView);
frame.addView(settingsView); frame.addView(eqView);
frame.addView(themeView); frame.addView(langView);
frame.addView(youtubeView); frame.addView(libraryView);
setContentView(frame);
animateDisc();
tick();
loadSources();
syncFromService();
timeText.setOnClickListener(v -> showTimeInput());
timeText2.setOnClickListener(v -> showTimeInput());
}
void syncFromService() {
if (current() >= 0 && current() < PlaybackService.names.size()) {
nowText.setText(PlaybackService.names.get(current()));
nowText2.setText(PlaybackService.names.get(current()));
updatePlayerTools();
if (player() != null) {
try {
if (player().getDuration() > 0) {
seekBar.setMax(player().getDuration());
seekBar2.setMax(player().getDuration());
}
setPlaying(player().isPlaying());
} catch (Exception ignored) {}
  }
  }}
void loadSources(){
String saved=prefs.getString("folders","");
if(!saved.isEmpty()){
for(String s:saved.split("\n")){
if(s.isEmpty())continue;
try{scanFolder(Uri.parse(s));}catch(Exception ignored){}
}
}
applyFilter("");
if(!allNames.isEmpty())folderText.setText(allNames.size()+" "+t(25));
String lastUri=prefs.getString("lastUri","");
if(prefs.getBoolean("resume",true)&&!lastUri.isEmpty()){
for(int i=0;i<allUris.size();i++){
if(allUris.get(i).toString().equals(lastUri)){
nowText.setText(allNames.get(i));
nowText2.setText(allNames.get(i));
break;
}
}
}
}
void scanFolder(Uri tree){
String docId=DocumentsContract.getTreeDocumentId(tree);
Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(tree,docId);
Cursor c=getContentResolver().query(children,
new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID,
DocumentsContract.Document.COLUMN_DISPLAY_NAME,
DocumentsContract.Document.COLUMN_MIME_TYPE},null,null,null);
if(c==null)return;
while(c.moveToNext()){
String id=c.getString(0),name=c.getString(1),mime=c.getString(2);
Uri doc=DocumentsContract.buildDocumentUriUsingTree(tree,id);
if(DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)){
scanFolder(doc);
}else if(mime!=null&&mime.startsWith("audio/")){
if(!allUris.contains(doc)){allUris.add(doc);allNames.add(cleanName(name));}
}
}
c.close();
}
String cleanName(String n){
if(n==null)return"";
int d=n.lastIndexOf('.');
return d>0?n.substring(0,d):n;
}
void applyFilter(String q){
uris.clear();names.clear();
ArrayList<Integer> idx=new ArrayList<>();
for(int i=0;i<allNames.size();i++){
String n=allNames.get(i);
if(!q.isEmpty()&&!n.toLowerCase().contains(q.toLowerCase()))continue;
if(favOnly&&!isFav(allUris.get(i).toString()))continue;
if(curList!=null&&!inList(curList,allUris.get(i).toString()))continue;
idx.add(i);
}
Collections.sort(idx,(a,b)->prefs.getBoolean("sortAsc",true)
?allNames.get(a).compareToIgnoreCase(allNames.get(b))
:allNames.get(b).compareToIgnoreCase(allNames.get(a)));
for(int i:idx){uris.add(allUris.get(i));names.add(allNames.get(i));}
if(adapter!=null)adapter.notifyDataSetChanged();
}
boolean isFav(String uri){
return prefs.getStringSet("favs",new HashSet<>()).contains(uri);
}
void toggleFav(String uri){
HashSet<String>s=new HashSet<>(prefs.getStringSet("favs",new HashSet<>()));
if(s.contains(uri))s.remove(uri);else s.add(uri);
prefs.edit().putStringSet("favs",s).apply();
}
boolean inList(String list,String uri){
return prefs.getStringSet("list_"+list,new HashSet<>()).contains(uri);
}
LinearLayout buildMain(){
LinearLayout root=page();
TextView title=label(t(0),28);
title.setTypeface(null,Typeface.BOLD);
root.addView(title);
folderText=label(t(7),15);
root.addView(folderText);
LinearLayout row=new LinearLayout(this);
row.setOrientation(LinearLayout.HORIZONTAL);
String[][] tools={{"folder",t(1)},{"book",t(34)},{"radio",t(48)},
{"sliders",t(3)},{"palette",t(4)},{"gear",t(5)},{"globe",t(6)}};
for(String[] tool:tools){
LinearLayout box=new LinearLayout(this);
box.setOrientation(LinearLayout.VERTICAL);
box.setGravity(Gravity.CENTER);
box.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
box.addView(icon(tool[0],86));
TextView tv=label(tool[1],12);
tv.setGravity(Gravity.CENTER);
box.addView(tv);
box.setOnClickListener(v->{
switch(tool[0]){
case"folder":pickFolder();break;
case"book":show(libraryView);break;
case"radio":show(youtubeView);loadRadio();break;
case"sliders":show(eqView);initEq();break;
case"palette":show(themeView);break;
case"gear":show(settingsView);refreshSettings();break;
case"globe":show(langView);break;
}
});
row.addView(box);
}
root.addView(row);
EditText search=new EditText(this);
search.setHint(t(2));
search.setTextColor(fg());
search.setHintTextColor(fg());
search.setBackground(rounded(card(),40));
search.setPadding(36,26,36,26);
search.addTextChangedListener(new TextWatcher(){
public void beforeTextChanged(CharSequence s,int a,int b,int c){}
public void onTextChanged(CharSequence s,int a,int b,int c){
applyFilter(s.toString().trim());
}
public void afterTextChanged(Editable s){}
});
root.addView(search);
LinearLayout chips=new LinearLayout(this);
chips.setOrientation(LinearLayout.HORIZONTAL);
String[] chipNames={t(47),t(42),t(43)};
for(int i=0;i<chipNames.length;i++){
Button chip=new Button(this);
chip.setText(chipNames[i]);
chip.setAllCaps(false);
chip.setTextColor(fg());
chip.setBackground(rounded(card(),50));
chip.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
final int ci=i;
chip.setOnClickListener(v->{
if(ci==0){favOnly=false;curList=null;applyFilter("");}
else if(ci==1){favOnly=true;curList=null;applyFilter("");}
else showPlaylists();
});
chips.addView(chip);
}
root.addView(chips);
adapter=new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,names){
@Override public View getView(int pos,View cv,ViewGroup parent){
TextView tv=(TextView)super.getView(pos,cv,parent);
tv.setTextColor(fg());
tv.setTextSize(textSize(17));
tv.setPadding(30,34,30,34);
tv.setSingleLine(true);
tv.setEllipsize(TextUtils.TruncateAt.END);
if(selected.contains(uris.get(pos).toString()))
tv.setBackgroundColor(Color.parseColor("#334D7C82"));
else tv.setBackgroundColor(Color.TRANSPARENT);
return tv;
}
};
ListView list=new ListView(this);
list.setAdapter(adapter);
list.setDividerHeight(1);
list.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1));
list.setOnItemClickListener((p,v,pos,id)->{
if(selectMode){
String u=uris.get(pos).toString();
if(selected.contains(u))selected.remove(u);else selected.add(u);
adapter.notifyDataSetChanged();
}else playAt(pos);
});
list.setOnItemLongClickListener((p,v,pos,id)->{
showItemMenu(pos);
return true;
});
root.addView(list);
root.addView(buildMiniPlayer());
return root;
}
LinearLayout buildMiniPlayer(){
LinearLayout mini=new LinearLayout(this);
mini.setOrientation(LinearLayout.VERTICAL);
mini.setBackground(rounded(card(),44));
mini.setPadding(34,26,34,26);
nowText=label(t(7),17);
marquee(nowText);
mini.addView(nowText);
seekBar=new SeekBar(this);
seekBar.setOnSeekBarChangeListener(seekListener());
mini.addView(seekBar);
LinearLayout row=new LinearLayout(this);
row.setGravity(Gravity.CENTER);
timeText=label("0:00 / 0:00",14);
row.addView(timeText);
IconView prev=icon("prev",92);
prev.setOnClickListener(v->step(-1));
row.addView(prev);
playBtn=icon("play",118);
playBtn.filled=true;
playBtn.setOnClickListener(v->togglePlay());
row.addView(playBtn);
IconView next=icon("next",92);
next.setOnClickListener(v->step(1));
row.addView(next);
mini.addView(row);
mini.setOnClickListener(v->{playerFrom=mainView;show(playerView);});
return mini;
}
SeekBar.OnSeekBarChangeListener seekListener(){
return new SeekBar.OnSeekBarChangeListener(){
public void onProgressChanged(SeekBar sb,int progress,boolean user){
if(user&&player()!=null){
try{player().seekTo(progress);}catch(Exception ignored){}
}
}
public void onStartTrackingTouch(SeekBar sb){seeking=true;}
public void onStopTrackingTouch(SeekBar sb){seeking=false;}
};
}
void playAt(int pos){
radioMode=false;playerFrom=mainView;
if(pos<0||pos>=uris.size())return;
PlaybackService.uris=new ArrayList<>(uris);
PlaybackService.names=new ArrayList<>(names);
PlaybackService.logos=new ArrayList<>();
int seek=0;
String uri=uris.get(pos).toString();
if(prefs.getBoolean("resume",true)
&&uri.equals(prefs.getString("lastUri","")))
seek=prefs.getInt("lastPos",0);
nowText.setText(names.get(pos));
nowText2.setText(names.get(pos));
updatePlayerTools();
PlaybackService.play(this,pos,seek);
show(playerView);
handler.postDelayed(this::initEq,1200);
}
void step(int dir){
if(PlaybackService.uris.isEmpty())return;
if(dir>0)PlaybackService.next(this);
else PlaybackService.prev(this);
handler.postDelayed(this::afterTrackChange,700);
}
void afterTrackChange(){
if(current()>=0&&current()<PlaybackService.names.size()){
nowText.setText(PlaybackService.names.get(current()));
nowText2.setText(PlaybackService.names.get(current()));
updatePlayerTools();
}
handler.postDelayed(this::initEq,800);
}
void togglePlay(){
if(player()==null){
if(!uris.isEmpty())playAt(0);
return;
}
if(PlaybackService.instance!=null)PlaybackService.instance.toggle();
handler.postDelayed(()->setPlaying(PlaybackService.playing),150);
}
void setPlaying(boolean playing){
if(playBtn!=null){playBtn.playing=playing;playBtn.invalidate();}
if(playBtn2!=null){playBtn2.playing=playing;playBtn2.invalidate();}
}
void tick(){
handler.postDelayed(()->{
try{
if(player()!=null&&!seeking){
int dur=player().getDuration();
int pos=player().getCurrentPosition();
if(dur>0){
seekBar.setMax(dur);seekBar2.setMax(dur);
seekBar.setProgress(pos);seekBar2.setProgress(pos);
String s=fmt(pos)+" / "+fmt(dur);
timeText.setText(s);timeText2.setText(s);
if(!radioMode&&current()>=0&&current()<PlaybackService.uris.size()){
prefs.edit()
.putString("lastUri",PlaybackService.uris.get(current()).toString())
.putInt("lastPos",pos).apply();
}
}
setPlaying(player().isPlaying());
if(PlaybackService.currentTitle!=null
&&!PlaybackService.currentTitle.isEmpty()
&&!PlaybackService.currentTitle.equals(nowText.getText().toString())){
nowText.setText(PlaybackService.currentTitle);
nowText2.setText(PlaybackService.currentTitle);
updatePlayerTools();
}
}
}catch(Exception ignored){}
tick();
},500);
}
String fmt(int ms){
int s=ms/1000;
return String.format(Locale.US,"%d:%02d",s/60,s%60);
}
void showTimeInput(){
if(player()==null)return;
EditText input=new EditText(this);
input.setHint("1:30");
new AlertDialog.Builder(this)
.setTitle(t(17))
.setView(input)
.setPositiveButton("OK",(d,w)->{
try{
String[] p=input.getText().toString().trim().split(":");
int sec=p.length==2
?Integer.parseInt(p[0])*60+Integer.parseInt(p[1])
:Integer.parseInt(p[0]);
player().seekTo(sec*1000);
}catch(Exception ignored){}
})
.setNegativeButton(t(8),null)
.show();
}
void pickFolder(){
Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
startActivityForResult(i,1);
}
@Override protected void onActivityResult(int req,int res,Intent data){
super.onActivityResult(req,res,data);
if(req==1&&res==RESULT_OK&&data!=null&&data.getData()!=null){
Uri tree=data.getData();
try{
getContentResolver().takePersistableUriPermission(tree,
Intent.FLAG_GRANT_READ_URI_PERMISSION);
}catch(Exception ignored){}
String saved=prefs.getString("folders","");
if(!saved.contains(tree.toString()))
prefs.edit().putString("folders",saved+"\n"+tree).apply();
scanFolder(tree);
applyFilter("");
folderText.setText(allNames.size()+" "+t(25));
}
}
void showItemMenu(int pos){
String uri=uris.get(pos).toString();
String[] items={isFav(uri)?t(42)+" ✓":t(42),t(44),t(45)};
new AlertDialog.Builder(this)
.setTitle(names.get(pos))
.setItems(items,(d,w)->{
if(w==0){toggleFav(uri);applyFilter("");}
else if(w==1)addToPlaylist(uri);
else{selectMode=true;selected.add(uri);adapter.notifyDataSetChanged();}
})
.show();
}
void showPlaylists(){
String saved=prefs.getString("playlists","");
ArrayList<String> lists=new ArrayList<>();
for(String s:saved.split("\n"))if(!s.isEmpty())lists.add(s);
lists.add(t(45));
new AlertDialog.Builder(this)
.setTitle(t(43))
.setItems(lists.toArray(new String[0]),(d,w)->{
if(w==lists.size()-1)createPlaylist(null);
else{favOnly=false;curList=lists.get(w);applyFilter("");}
})
.show();
}
void createPlaylist(String uriToAdd){
EditText input=new EditText(this);
input.setHint(t(46));
new AlertDialog.Builder(this)
.setTitle(t(45))
.setView(input)
.setPositiveButton("OK",(d,w)->{
String name=input.getText().toString().trim();
if(name.isEmpty())return;
String saved=prefs.getString("playlists","");
if(!saved.contains(name))
prefs.edit().putString("playlists",saved+"\n"+name).apply();
if(uriToAdd!=null)addUriToList(name,uriToAdd);
})
.setNegativeButton(t(8),null)
.show();
}
void addToPlaylist(String uri){
String saved=prefs.getString("playlists","");
ArrayList<String> lists=new ArrayList<>();
for(String s:saved.split("\n"))if(!s.isEmpty())lists.add(s);
lists.add(t(45));
new AlertDialog.Builder(this)
.setTitle(t(44))
.setItems(lists.toArray(new String[0]),(d,w)->{
if(w==lists.size()-1)createPlaylist(uri);
else addUriToList(lists.get(w),uri);
})
.show();
}
void addUriToList(String list,String uri){
HashSet<String>s=new HashSet<>(
prefs.getStringSet("list_"+list,new HashSet<>()));
s.add(uri);
prefs.edit().putStringSet("list_"+list,s).apply();
Toast.makeText(this,list+" ✓",Toast.LENGTH_SHORT).show();
}
  LinearLayout buildPlayer(){
LinearLayout root=page();
LinearLayout top=new LinearLayout(this);
IconView back=icon("back",92);
back.setOnClickListener(v->show(playerFrom==null?mainView:playerFrom));
top.addView(back);
root.addView(top);
disc=new DiscView();
LinearLayout.LayoutParams dlp=new LinearLayout.LayoutParams(620,620);
dlp.gravity=Gravity.CENTER;
disc.setLayoutParams(dlp);
root.addView(disc);
nowText2=label(t(7),21);
nowText2.setGravity(Gravity.CENTER);
marquee(nowText2);
root.addView(nowText2);
seekBar2=new SeekBar(this);
seekBar2.setOnSeekBarChangeListener(seekListener());
root.addView(seekBar2);
timeText2=label("0:00 / 0:00",15);
timeText2.setGravity(Gravity.CENTER);
root.addView(timeText2);
LinearLayout row=new LinearLayout(this);
row.setGravity(Gravity.CENTER);
IconView rew=icon("rew",92);
rew.setOnClickListener(v->skipBy(-1));
row.addView(rew);
IconView prev=icon("prev",96);
prev.setOnClickListener(v->step(-1));
row.addView(prev);
playBtn2=icon("play",140);
playBtn2.filled=true;
playBtn2.setOnClickListener(v->togglePlay());
row.addView(playBtn2);
IconView next=icon("next",96);
next.setOnClickListener(v->step(1));
row.addView(next);
IconView ff=icon("ff",92);
ff.setOnClickListener(v->skipBy(1));
row.addView(ff);
root.addView(row);
toolsRow=new LinearLayout(this);
toolsRow.setGravity(Gravity.CENTER);
root.addView(toolsRow);
updatePlayerTools();
return root;
}
void skipBy(int dir){
if(player()==null)return;
try{
int pos=player().getCurrentPosition()
+dir*prefs.getInt("skip",10)*1000;
player().seekTo(Math.max(0,pos));
}catch(Exception ignored){}
}
LinearLayout toolBox(String iconType,String text,Runnable action){
LinearLayout box=new LinearLayout(this);
box.setOrientation(LinearLayout.VERTICAL);
box.setGravity(Gravity.CENTER);
box.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
box.addView(icon(iconType,82));
TextView tv=label(text,13);
tv.setGravity(Gravity.CENTER);
box.addView(tv);
box.setOnClickListener(v->action.run());
return box;
}
void updatePlayerTools(){
if(toolsRow==null)return;
toolsRow.removeAllViews();
toolsRow.addView(toolBox("gauge",
prefs.getFloat("speed",1f)+"x",this::cycleSpeed));
toolsRow.addView(toolBox("repeat",
new String[]{t(11),t(12),t(13)}[prefs.getInt("repeat",1)],
this::cycleRepeat));
toolsRow.addView(toolBox("moon",
prefs.getInt("sleep",0)==0?t(11)
:prefs.getInt("sleep",0)+" "+t(20),this::cycleSleep));
String uri=current()>=0&&current()<PlaybackService.uris.size()
?PlaybackService.uris.get(current()).toString():"";
IconView heart=icon("heart",82);
heart.filled=isFav(uri);
LinearLayout favBox=new LinearLayout(this);
favBox.setOrientation(LinearLayout.VERTICAL);
favBox.setGravity(Gravity.CENTER);
favBox.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
favBox.addView(heart);
TextView ft=label(t(42),13);
ft.setGravity(Gravity.CENTER);
favBox.addView(ft);
favBox.setOnClickListener(v->{
if(!uri.isEmpty()){toggleFav(uri);updatePlayerTools();}
});
toolsRow.addView(favBox);
}
void cycleSpeed(){
float[] speeds={0.75f,1f,1.25f,1.5f,1.75f,2f};
float cur=prefs.getFloat("speed",1f);
float next=speeds[0];
for(int i=0;i<speeds.length;i++)
if(speeds[i]==cur)next=speeds[(i+1)%speeds.length];
prefs.edit().putFloat("speed",next).apply();
try{
if(player()!=null&&Build.VERSION.SDK_INT>=23)
player().setPlaybackParams(
player().getPlaybackParams().setSpeed(next));
}catch(Exception ignored){}
updatePlayerTools();
refreshSettings();
}
void cycleRepeat(){
prefs.edit().putInt("repeat",
(prefs.getInt("repeat",1)+1)%3).apply();
updatePlayerTools();
refreshSettings();
}
void cycleSkip(){
int[] vals={5,10,15,30,60};
int cur=prefs.getInt("skip",10),next=vals[0];
for(int i=0;i<vals.length;i++)
if(vals[i]==cur)next=vals[(i+1)%vals.length];
prefs.edit().putInt("skip",next).apply();
refreshSettings();
}
void cycleSleep(){
int[] vals={0,5,10,15,30,45,60};
int cur=prefs.getInt("sleep",0),next=vals[0];
for(int i=0;i<vals.length;i++)
if(vals[i]==cur)next=vals[(i+1)%vals.length];
prefs.edit().putInt("sleep",next).apply();
if(sleepRunnable!=null)handler.removeCallbacks(sleepRunnable);
if(next>0){
sleepRunnable=()->{
if(PlaybackService.playing&&PlaybackService.instance!=null)
PlaybackService.instance.toggle();
prefs.edit().putInt("sleep",0).apply();
updatePlayerTools();
refreshSettings();
};
handler.postDelayed(sleepRunnable,next*60*1000L);
}
updatePlayerTools();
refreshSettings();
}
LinearLayout settingRow(String name,String value,Runnable action){
LinearLayout row=new LinearLayout(this);
row.setOrientation(LinearLayout.HORIZONTAL);
row.setGravity(Gravity.CENTER_VERTICAL);
row.setBackground(rounded(card(),40));
row.setPadding(36,32,36,32);
LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
lp.setMargins(0,8,0,8);
row.setLayoutParams(lp);
TextView nameTv=label(name,17);
nameTv.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
row.addView(nameTv);
TextView val=label(value,15);
val.setTag(name);
row.addView(val);
row.setOnClickListener(v->action.run());
return row;
}
void setSettingValue(View root,String name,String value){
if(root instanceof TextView&&name.equals(root.getTag()))
((TextView)root).setText(value);
if(root instanceof ViewGroup){
ViewGroup g=(ViewGroup)root;
for(int i=0;i<g.getChildCount();i++)
setSettingValue(g.getChildAt(i),name,value);
}
}
void refreshSettings(){
if(settingsView==null)return;
setSettingValue(settingsView,t(9),prefs.getFloat("speed",1f)+"x");
setSettingValue(settingsView,t(10),
new String[]{t(11),t(12),t(13)}[prefs.getInt("repeat",1)]);
setSettingValue(settingsView,t(17),
prefs.getInt("skip",10)+" "+t(18));
setSettingValue(settingsView,t(19),
prefs.getInt("sleep",0)==0?t(11)
:prefs.getInt("sleep",0)+" "+t(20));
setSettingValue(settingsView,t(14),
prefs.getBoolean("autoplay",true)?t(15):t(16));
setSettingValue(settingsView,t(21),
prefs.getBoolean("sortAsc",true)?t(22):t(23));
setSettingValue(settingsView,t(24),
prefs.getBoolean("resume",true)?t(15):t(16));
}
LinearLayout header(String title,LinearLayout backTo){
LinearLayout row=new LinearLayout(this);
row.setGravity(Gravity.CENTER_VERTICAL);
IconView back=icon("back",92);
back.setOnClickListener(v->show(backTo));
row.addView(back);
TextView tv=label(title,24);
tv.setTypeface(null,Typeface.BOLD);
row.addView(tv);
return row;
}
LinearLayout buildSettings(){
LinearLayout root=page();
root.addView(header(t(5),mainView));
ScrollView scroll=new ScrollView(this);
LinearLayout col=new LinearLayout(this);
col.setOrientation(LinearLayout.VERTICAL);
col.addView(settingRow(t(9),prefs.getFloat("speed",1f)+"x",
this::cycleSpeed));
col.addView(settingRow(t(10),
new String[]{t(11),t(12),t(13)}[prefs.getInt("repeat",1)],
this::cycleRepeat));
col.addView(settingRow(t(17),
prefs.getInt("skip",10)+" "+t(18),this::cycleSkip));
col.addView(settingRow(t(19),
prefs.getInt("sleep",0)==0?t(11)
:prefs.getInt("sleep",0)+" "+t(20),this::cycleSleep));
col.addView(settingRow(t(14),
prefs.getBoolean("autoplay",true)?t(15):t(16),()->{
prefs.edit().putBoolean("autoplay",
!prefs.getBoolean("autoplay",true)).apply();
refreshSettings();
}));
col.addView(settingRow(t(21),
prefs.getBoolean("sortAsc",true)?t(22):t(23),()->{
prefs.edit().putBoolean("sortAsc",
!prefs.getBoolean("sortAsc",true)).apply();
applyFilter("");
refreshSettings();
}));
col.addView(settingRow(t(24),
prefs.getBoolean("resume",true)?t(15):t(16),()->{
prefs.edit().putBoolean("resume",
!prefs.getBoolean("resume",true)).apply();
refreshSettings();
}));
scroll.addView(col);
root.addView(scroll);
return root;
}
void initEq(){
try{
if(player()==null)return;
int session=player().getAudioSessionId();
if(eq!=null&&eq.getId()!=session){eq.release();eq=null;}
if(eq==null){
eq=new Equalizer(0,session);
eq.setEnabled(true);
}
if(bass!=null)bass.release();
bass=new BassBoost(0,session);
bass.setEnabled(true);
bass.setStrength((short)prefs.getInt("bass",0));
for(int i=0;i<eq.getNumberOfBands();i++){
int level=prefs.getInt("band"+i,Integer.MIN_VALUE);
if(level!=Integer.MIN_VALUE)
eq.setBandLevel((short)i,(short)level);
}
}catch(Exception ignored){}
}
LinearLayout buildEq(){
LinearLayout root=page();
root.addView(header(t(3),mainView));
ScrollView scroll=new ScrollView(this);
LinearLayout col=new LinearLayout(this);
col.setOrientation(LinearLayout.VERTICAL);
String[] presets={"Flat","Bass","Treble","Vocal","Rock","Pop"};
TextView pt=label(t(27),18);
col.addView(pt);
LinearLayout prow=new LinearLayout(this);
prow.setOrientation(LinearLayout.HORIZONTAL);
for(String preset:presets){
Button b=new Button(this);
b.setText(preset);
b.setAllCaps(false);
b.setTextColor(fg());
b.setBackground(rounded(card(),40));
b.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
b.setOnClickListener(v->applyPreset(preset));
prow.addView(b);
}
col.addView(prow);
TextView mt=label(t(28),18);
col.addView(mt);
for(int i=0;i<5;i++){
final int band=i;
SeekBar sb=new SeekBar(this);
sb.setMax(3000);
sb.setProgress(prefs.getInt("band"+i,0)+1500);
sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
public void onProgressChanged(SeekBar s,int p,boolean user){
if(!user)return;
int level=p-1500;
prefs.edit().putInt("band"+band,level).apply();
try{
if(eq!=null&&band<eq.getNumberOfBands())
eq.setBandLevel((short)band,(short)level);
}catch(Exception ignored){}
}
public void onStartTrackingTouch(SeekBar s){}
public void onStopTrackingTouch(SeekBar s){}
});
col.addView(sb);
}
TextView bt=label(t(29),18);
col.addView(bt);
SeekBar bassBar=new SeekBar(this);
bassBar.setMax(1000);
bassBar.setProgress(prefs.getInt("bass",0));
bassBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
public void onProgressChanged(SeekBar s,int p,boolean user){
if(!user)return;
prefs.edit().putInt("bass",p).apply();
try{if(bass!=null)bass.setStrength((short)p);}
catch(Exception ignored){}
}
public void onStartTrackingTouch(SeekBar s){}
public void onStopTrackingTouch(SeekBar s){}
});
col.addView(bassBar);
Button reset=pillBtn(t(30));
reset.setOnClickListener(v->{
SharedPreferences.Editor e=prefs.edit();
for(int i=0;i<5;i++)e.remove("band"+i);
e.putInt("bass",0).apply();
initEq();
show(mainView);
});
col.addView(reset);
scroll.addView(col);
root.addView(scroll);
return root;
}
void applyPreset(String preset){
initEq();
if(eq==null){
Toast.makeText(this,t(31),Toast.LENGTH_SHORT).show();
return;
}
int[][] vals={
{0,0,0,0,0},{800,500,0,-200,-300},{-300,-100,0,500,800},
{-200,200,600,400,0},{600,300,-200,300,600},{400,200,0,200,400}};
String[] names={"Flat","Bass","Treble","Vocal","Rock","Pop"};
for(int i=0;i<names.length;i++){
if(names[i].equals(preset)){
for(int b=0;b<5&&b<eq.getNumberOfBands();b++){
try{eq.setBandLevel((short)b,(short)vals[i][b]);}
catch(Exception ignored){}
prefs.edit().putInt("band"+b,vals[i][b]).apply();
}
}
}
}
LinearLayout buildThemes(){
LinearLayout root=page();
root.addView(header(t(4),mainView));
ScrollView scroll=new ScrollView(this);
LinearLayout col=new LinearLayout(this);
col.setOrientation(LinearLayout.VERTICAL);
for(int i=0;i<themeBg.length;i++){
final int ti=i;
LinearLayout row=new LinearLayout(this);
row.setGravity(Gravity.CENTER_VERTICAL);
row.setBackground(rounded(
Color.parseColor(themeCard[i]),40));
row.setPadding(36,32,36,32);
LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
lp.setMargins(0,8,0,8);
row.setLayoutParams(lp);
View dot=new View(this);
dot.setLayoutParams(new LinearLayout.LayoutParams(70,70));
GradientDrawable gd=new GradientDrawable();
gd.setShape(GradientDrawable.OVAL);
gd.setColor(Color.parseColor(themeAccent[i]));
dot.setBackground(gd);
row.addView(dot);
TextView tv=new TextView(this);
tv.setText(themeName(i)+(theme()==i?" ✓":""));
tv.setTextColor(Color.parseColor(themeFg[i]));
tv.setTextSize(textSize(18));
tv.setPadding(30,0,0,0);
row.addView(tv);
row.setOnClickListener(v->{
prefs.edit().putInt("theme",ti).apply();
recreate();
});
col.addView(row);
}
scroll.addView(col);
root.addView(scroll);
return root;
}
LinearLayout buildLanguages(){
LinearLayout root=page();
root.addView(header(t(6),mainView));
for(int i=0;i<langNames.length;i++){
final int li=i;
Button b=pillBtn(langNames[i]+(lang()==i?" ✓":""));
b.setOnClickListener(v->{
prefs.edit().putInt("lang",li).apply();
recreate();
});
root.addView(b);
}
return root;
}
LinearLayout buildYoutube(){
LinearLayout root=page();
root.addView(header(t(48),mainView));
countryBtn=pillBtn(t(52)+": "+countryNames[
prefs.getInt("radioCountry",1)]);
countryBtn.setOnClickListener(v->{
new AlertDialog.Builder(this)
.setTitle(t(52))
.setItems(countryNames,(d,w)->{
prefs.edit().putInt("radioCountry",w).apply();
countryBtn.setText(t(52)+": "+countryNames[w]);
loadRadio();
})
.show();
});
root.addView(countryBtn);
EditText search=new EditText(this);
search.setHint(t(49));
search.setTextColor(fg());
search.setHintTextColor(fg());
search.setBackground(rounded(card(),40));
search.setPadding(36,26,36,26);
search.setOnEditorActionListener((v,a,e)->{
loadRadioSearch(search.getText().toString().trim());
return true;
});
root.addView(search);
radioStatus=label("",15);
root.addView(radioStatus);
radioAdapter=new ArrayAdapter<String>(this,
android.R.layout.simple_list_item_1,radioNames){
@Override public View getView(int pos,View cv,ViewGroup parent){
TextView tv=(TextView)super.getView(pos,cv,parent);
tv.setTextColor(fg());
tv.setTextSize(textSize(17));
tv.setPadding(30,34,30,34);
tv.setSingleLine(true);
tv.setEllipsize(TextUtils.TruncateAt.END);
return tv;
}
};
ListView list=new ListView(this);
list.setAdapter(radioAdapter);
list.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1));
list.setOnItemClickListener((p,v,pos,id)->playRadio(pos));
root.addView(list);
return root;
}
void loadRadio(){
int ci=prefs.getInt("radioCountry",1);
String code=countryCodes[ci];
String url=code.isEmpty()
?"https://de1.api.radio-browser.info/json/stations/topvote/100"
:"https://de1.api.radio-browser.info/json/stations/bycountrycodeexact/"
+code+"?order=clickcount&reverse=true&limit=100";
fetchRadio(url);
}
void loadRadioSearch(String q){
if(q.isEmpty()){loadRadio();return;}
try{
fetchRadio("https://de1.api.radio-browser.info/json/stations/search?name="
+URLEncoder.encode(q,"UTF-8")+"&limit=100&order=clickcount&reverse=true");
}catch(Exception ignored){}
}
void fetchRadio(String url){
radioStatus.setText(t(36));
new Thread(()->{
try{
HttpURLConnection con=(HttpURLConnection)new URL(url).openConnection();
con.setRequestProperty("User-Agent","Sawtiyati/1.0");
con.setConnectTimeout(10000);
con.setReadTimeout(10000);
BufferedReader br=new BufferedReader(
new InputStreamReader(con.getInputStream()));
StringBuilder sb=new StringBuilder();
String line;
while((line=br.readLine())!=null)sb.append(line);
JSONArray arr=new JSONArray(sb.toString());
ArrayList<String> n=new ArrayList<>(),u=new ArrayList<>(),l=new ArrayList<>();
for(int i=0;i<arr.length();i++){
JSONObject o=arr.getJSONObject(i);
String stream=o.optString("url_resolved","");
if(stream.isEmpty())stream=o.optString("url","");
if(stream.isEmpty())continue;
n.add(o.optString("name","Radio").trim());
u.add(stream);
l.add(o.optString("favicon",""));
}
handler.post(()->{
radioNames.clear();radioNames.addAll(n);
radioUrls.clear();radioUrls.addAll(u);
radioLogos.clear();radioLogos.addAll(l);
radioAdapter.notifyDataSetChanged();
radioStatus.setText(n.isEmpty()?t(37):n.size()+" • "+t(51));
});
}catch(Exception e){
handler.post(()->radioStatus.setText(t(37)));
}
}).start();
}
void playRadio(int pos){
radioMode=true;
playerFrom=youtubeView;
ArrayList<Uri> ru=new ArrayList<>();
for(String s:radioUrls)ru.add(Uri.parse(s));
PlaybackService.uris=ru;
PlaybackService.names=new ArrayList<>(radioNames);
PlaybackService.logos=new ArrayList<>(radioLogos);
nowText.setText(radioNames.get(pos));
nowText2.setText(radioNames.get(pos));
updatePlayerTools();
PlaybackService.play(this,pos,0);
show(playerView);
}
LinearLayout buildLibrary(){
LinearLayout root=page();
root.addView(header(t(34),mainView));
EditText search=new EditText(this);
search.setHint(t(35));
search.setTextColor(fg());
search.setHintTextColor(fg());
search.setBackground(rounded(card(),40));
search.setPadding(36,26,36,26);
search.setOnEditorActionListener((v,a,e)->{
searchLibrary(search.getText().toString().trim());
return true;
});
root.addView(search);
libStatus=label(t(40),15);
root.addView(libStatus);
libAdapter=new ArrayAdapter<String>(this,
android.R.layout.simple_list_item_1,libTitles){
@Override public View getView(int pos,View cv,ViewGroup parent){
TextView tv=(TextView)super.getView(pos,cv,parent);
tv.setTextColor(fg());
tv.setTextSize(textSize(16));
tv.setPadding(30,32,30,32);
return tv;
}
};
ListView list=new ListView(this);
list.setAdapter(libAdapter);
list.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1));
list.setOnItemClickListener((p,v,pos,id)->playLibrary(pos));
list.setOnItemLongClickListener((p,v,pos,id)->{
downloadLibrary(pos);
return true;
});
root.addView(list);
return root;
}
void searchLibrary(String q){
if(q.isEmpty())return;
libStatus.setText(t(36));
new Thread(()->{
try{
String url="https://archive.org/advancedsearch.php?q="
+URLEncoder.encode(q+" AND mediatype:audio","UTF-8")
+"&fl[]=identifier&fl[]=title&rows=50&output=json";
HttpURLConnection con=(HttpURLConnection)new URL(url).openConnection();
con.setRequestProperty("User-Agent","Sawtiyati/1.0");
BufferedReader br=new BufferedReader(
new InputStreamReader(con.getInputStream()));
StringBuilder sb=new StringBuilder();
String line;
while((line=br.readLine())!=null)sb.append(line);
JSONArray docs=new JSONObject(sb.toString())
.getJSONObject("response").getJSONArray("docs");
ArrayList<String> titles=new ArrayList<>(),ids=new ArrayList<>();
for(int i=0;i<docs.length();i++){
JSONObject o=docs.getJSONObject(i);
titles.add(o.optString("title",""));
ids.add(o.optString("identifier",""));
}
handler.post(()->{
libTitles.clear();libTitles.addAll(titles);
libIds.clear();libIds.addAll(ids);
libAdapter.notifyDataSetChanged();
libStatus.setText(titles.isEmpty()?t(37):t(40));
});
}catch(Exception e){
handler.post(()->libStatus.setText(t(37)));
}
}).start();
}
void resolveLibrary(int pos,java.util.function.Consumer<String> done){
libStatus.setText(t(38));
new Thread(()->{
try{
String id=libIds.get(pos);
HttpURLConnection con=(HttpURLConnection)
new URL("https://archive.org/metadata/"+id).openConnection();
con.setRequestProperty("User-Agent","Sawtiyati/1.0");
BufferedReader br=new BufferedReader(
new InputStreamReader(con.getInputStream()));
StringBuilder sb=new StringBuilder();
String line;
while((line=br.readLine())!=null)sb.append(line);
JSONArray files=new JSONObject(sb.toString()).getJSONArray("files");
String best="";
for(int i=0;i<files.length();i++){
String name=files.getJSONObject(i).optString("name","");
String low=name.toLowerCase();
if(low.endsWith(".mp3")||low.endsWith(".ogg")
||low.endsWith(".m4a")){
best="https://archive.org/download/"+id+"/"
+URLEncoder.encode(name,"UTF-8").replace("+","%20");
if(low.endsWith(".mp3"))break;
}
}
final String result=best;
handler.post(()->done.accept(result));
}catch(Exception e){
handler.post(()->done.accept(""));
}
}).start();
}
void playLibrary(int pos){
resolveLibrary(pos,url->{
if(url.isEmpty()){libStatus.setText(t(37));return;}
radioMode=false;
playerFrom=libraryView;
PlaybackService.uris=new ArrayList<>(
Collections.singletonList(Uri.parse(url)));
PlaybackService.names=new ArrayList<>(
Collections.singletonList(libTitles.get(pos)));
PlaybackService.logos=new ArrayList<>();
nowText.setText(libTitles.get(pos));
nowText2.setText(libTitles.get(pos));
updatePlayerTools();
PlaybackService.play(this,0,0);
show(playerView);
});
}
void downloadLibrary(int pos){
resolveLibrary(pos,url->{
if(url.isEmpty()){libStatus.setText(t(37));return;}
try{
DownloadManager.Request req=new DownloadManager.Request(Uri.parse(url));
req.setTitle(libTitles.get(pos));
req.setNotificationVisibility(
DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
req.setDestinationInExternalPublicDir(
Environment.DIRECTORY_DOWNLOADS,libTitles.get(pos)+".mp3");
((DownloadManager)getSystemService(DOWNLOAD_SERVICE)).enqueue(req);
libStatus.setText(t(39));
}catch(Exception ignored){}
});
}
@Override public void onBackPressed(){
if(playerView.getVisibility()==View.VISIBLE)
show(playerFrom==null?mainView:playerFrom);
else if(settingsView.getVisibility()==View.VISIBLE
||eqView.getVisibility()==View.VISIBLE
||themeView.getVisibility()==View.VISIBLE
||langView.getVisibility()==View.VISIBLE
||youtubeView.getVisibility()==View.VISIBLE
||libraryView.getVisibility()==View.VISIBLE)
show(mainView);
else if(selectMode){
selectMode=false;
selected.clear();
adapter.notifyDataSetChanged();
}
else super.onBackPressed();
}
}
