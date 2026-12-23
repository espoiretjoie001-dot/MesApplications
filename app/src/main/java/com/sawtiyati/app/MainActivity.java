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
}
}
@Override public boolean dispatchTouchEvent(MotionEvent e) {
if (e.getAction() == MotionEvent.ACTION_DOWN) {
touchX = e.getX(); touchY = e.getY(); touchTime = System.currentTimeMillis();
}
if (e.getAction() == MotionEvent.ACTION_UP) {
float dx = e.getX() - touchX, dy = e.getY() - touchY;
if (Math.abs(dx) > 220 && Math.abs(dy) < 140
&& System.currentTimeMillis() - touchTime < 500
&& youtubeView.getVisibility() != View.VISIBLE) {
LinearLayout[] pages = {mainView, libraryView, playerView, settingsView};
int idx = 0;
for (int i = 0; i < pages.length; i++)
if (pages[i].getVisibility() == View.VISIBLE) idx = i;
int next = dx < 0 ? Math.min(idx + 1, pages.length - 1)
: Math.max(idx - 1, 0);
if (next != idx) {
show(pages[next]);
return true;
}
}
}
return super.dispatchTouchEvent(e);
}
LinearLayout toolItem(String iconType, String text, View.OnClickListener click) {
LinearLayout box = new LinearLayout(this);
box.setOrientation(LinearLayout.VERTICAL);
box.setGravity(Gravity.CENTER);
box.setPadding(10, 18, 10, 18);
box.setBackground(rounded(card(), 40));
LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
lp.setMargins(7, 0, 7, 0);
box.setLayoutParams(lp);
IconView ic = icon(iconType, 105);
box.addView(ic);
TextView tv = label(text, 12);
tv.setGravity(Gravity.CENTER);
marquee(tv);
box.addView(tv);
box.setOnClickListener(click);
return box;
}
void setToolState(LinearLayout box, String text, boolean active) {
if (box == null) return;
IconView ic = (IconView) box.getChildAt(0);
TextView tv = (TextView) box.getChildAt(1);
tv.setText(text);
ic.colorOverride = active ? accent() : 0;
tv.setTextColor(active ? accent() : fg());
ic.invalidate();
}
LinearLayout buildMain() {
LinearLayout root = page();
root.setPadding(36, 0, 36, 36);
LinearLayout header = new LinearLayout(this);
header.setOrientation(LinearLayout.VERTICAL);
header.setGravity(Gravity.CENTER);
header.setPadding(30, 120, 30, 44);
GradientDrawable hg = new GradientDrawable(
GradientDrawable.Orientation.TL_BR,
new int[]{accent(), bg()});
hg.setCornerRadii(new float[]{0,0,0,0,70,70,70,70});
header.setBackground(hg);
LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
hlp.setMargins(-36, 0, -36, 0);
header.setLayoutParams(hlp);
IconView logo = icon("music", 150);
logo.colorOverride = Color.WHITE;
header.addView(logo);
TextView title = new TextView(this);
title.setText(t(0));
title.setTextSize(textSize(32));
title.setTypeface(Typeface.DEFAULT_BOLD);
title.setTextColor(Color.WHITE);
title.setGravity(Gravity.CENTER);
header.addView(title);
folderText = new TextView(this);
folderText.setText(t(1));
folderText.setTextColor(Color.WHITE);
folderText.setAlpha(0.9f);
folderText.setTextSize(14);
folderText.setGravity(Gravity.CENTER);
marquee(folderText);
header.addView(folderText);
root.addView(header);
LinearLayout toolbar = new LinearLayout(this);
toolbar.setOrientation(LinearLayout.HORIZONTAL);
toolbar.setPadding(0, 18, 0, 10);
toolbar.addView(toolItem("folder", t(33), v -> showSource()));
toolbar.addView(toolItem("book", t(34), v -> show(libraryView)));
toolbar.addView(toolItem("radio", t(49), v -> { show(youtubeView); loadRadio(); }));
toolbar.addView(toolItem("palette", t(4), v -> show(themeView)));
toolbar.addView(toolItem("gear", t(5), v -> show(settingsView)));
root.addView(toolbar);
LinearLayout toolbar2 = new LinearLayout(this);
toolbar2.setOrientation(LinearLayout.HORIZONTAL);
toolbar2.addView(toolItem("heart", t(42), v -> {
favOnly = !favOnly; curList = null; filter("");
}));
toolbar2.addView(toolItem("list", t(43), v -> showLists()));
root.addView(toolbar2);
EditText search = new EditText(this);
search.setHint(t(2));
search.setTextColor(fg());
search.setHintTextColor((fg() & 0x00FFFFFF) | 0x99000000);
search.setTextSize(textSize(16));
search.setSingleLine(true);
search.setBackground(rounded(card(), 40));
search.setPadding(40, 32, 40, 32);
root.addView(search);
ListView list = new ListView(this);
list.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1));
list.setBackground(rounded(card(), 40));
list.setPadding(20, 10, 20, 10);
list.setDivider(new ColorDrawable(Color.parseColor("#22888888")));
list.setDividerHeight(2);
adapter = new ArrayAdapter<String>(this,
android.R.layout.simple_list_item_1, names) {
@Override public View getView(int pos, View convert, ViewGroup parent) {
boolean isCurrent = uris.get(pos).equals(
current() >= 0 && current() < PlaybackService.uris.size()
? PlaybackService.uris.get(current()) : null);
LinearLayout row = new LinearLayout(MainActivity.this);
row.setOrientation(LinearLayout.HORIZONTAL);
row.setGravity(Gravity.CENTER_VERTICAL);
row.setPadding(16, 26, 16, 26);
if (isCurrent) row.setBackground(rounded(
(accent() & 0x00FFFFFF) | 0x22000000, 30));
if (selected.contains(uris.get(pos).toString()))
row.setBackground(rounded((accent() & 0x00FFFFFF) | 0x33000000, 30));
TextView num = new TextView(MainActivity.this);
num.setText(String.valueOf(pos + 1));
num.setTextColor(isCurrent ? accent() : fg());
num.setAlpha(0.6f);
num.setGravity(Gravity.CENTER);
num.setLayoutParams(new LinearLayout.LayoutParams(90, -2));
row.addView(num);
TextView tv = new TextView(MainActivity.this);
tv.setText(names.get(pos));
tv.setTextColor(isCurrent ? accent() : fg());
tv.setTextSize(textSize(16));
tv.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
marquee(tv);
row.addView(tv);
TextView heart = new TextView(MainActivity.this);
boolean fav = isFav(uris.get(pos));
heart.setText(fav ? "♥" : "♡");
heart.setTextSize(20);
heart.setTextColor(fav ? Color.parseColor("#E91E63") : fg());
heart.setPadding(24, 0, 12, 0);
heart.setOnClickListener(v -> toggleFav(uris.get(pos)));
row.addView(heart);
return row;
}
};
list.setAdapter(adapter);
root.addView(list);
LinearLayout mini = new LinearLayout(this);
mini.setOrientation(LinearLayout.VERTICAL);
mini.setPadding(24, 16, 24, 16);
LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(-1, -2);
mlp.setMargins(0, 16, 0, 0);
mini.setLayoutParams(mlp);
mini.setBackground(rounded(card(), 40));
nowText = label(t(7), 15);
marquee(nowText);
mini.addView(nowText);
seekBar = new SeekBar(this);
seekBar.setOnSeekBarChangeListener(seekListener());
mini.addView(seekBar);
LinearLayout miniRow = new LinearLayout(this);
miniRow.setGravity(Gravity.CENTER);
timeText = label("0:00 / 0:00", 13);
timeText.setAlpha(0.7f);
timeText.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
IconView prevBtn = icon("prev", 130);
playBtn = icon("play", 170);
playBtn.filled = true;
IconView nextBtn = icon("next", 130);
IconView expand = icon("music", 110);
miniRow.addView(timeText);
miniRow.addView(prevBtn);
miniRow.addView(playBtn);
miniRow.addView(nextBtn);
miniRow.addView(expand);
mini.addView(miniRow);
root.addView(mini);
mini.setOnClickListener(v -> show(playerView));
nowText.setOnClickListener(v -> show(playerView));
playBtn.setOnClickListener(v -> toggle());
nextBtn.setOnClickListener(v -> { PlaybackService.next(this); afterTrackChange(); });
prevBtn.setOnClickListener(v -> { PlaybackService.prev(this); afterTrackChange(); });
expand.setOnClickListener(v -> show(playerView));
list.setOnItemClickListener((p, v, pos, id) -> {
if (selectMode) {
String key = uris.get(pos).toString();
if (selected.contains(key)) selected.remove(key);
else selected.add(key);
adapter.notifyDataSetChanged();
if (selected.isEmpty()) selectMode = false;
return;
}
playAt(pos);
});
list.setOnItemLongClickListener((p, v, pos, id) -> {
selectMode = true;
selected.add(uris.get(pos).toString());
adapter.notifyDataSetChanged();
new AlertDialog.Builder(this)
.setItems(new String[]{t(45), t(46)}, (d, w) -> {
if (w == 0) addSelectedToList();
else { selectMode = false; selected.clear();
adapter.notifyDataSetChanged(); }
}).show();
return true;
});
search.addTextChangedListener(new TextWatcher() {
public void afterTextChanged(Editable s) { filter(s.toString()); }
public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
public void onTextChanged(CharSequence s, int a, int c, int d) {}
});
return root;
}
LinearLayout buildLibrary() {
LinearLayout root = page();
LinearLayout row = new LinearLayout(this);
row.setGravity(Gravity.CENTER_VERTICAL);
IconView backBtn = icon("back", 110);
backBtn.setOnClickListener(v -> show(mainView));
row.addView(backBtn);
EditText query = new EditText(this);
query.setHint(t(35));
query.setTextColor(fg());
query.setHintTextColor((fg() & 0x00FFFFFF) | 0x99000000);
query.setSingleLine(true);
query.setBackground(rounded(card(), 40));
query.setPadding(36, 28, 36, 28);
query.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
row.addView(query);
IconView go = icon("book", 130);
go.filled = true;
LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(130, 130);
glp.setMargins(16, 0, 0, 0);
go.setLayoutParams(glp);
row.addView(go);
root.addView(row);
libStatus = label(t(40), 13);
libStatus.setAlpha(0.7f);
libStatus.setPadding(10, 16, 10, 10);
root.addView(libStatus);
ListView list = new ListView(this);
list.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1));
list.setBackground(rounded(card(), 40));
list.setPadding(20, 10, 20, 10);
list.setDivider(new ColorDrawable(Color.parseColor("#22888888")));
list.setDividerHeight(2);
libAdapter = new ArrayAdapter<String>(this,
android.R.layout.simple_list_item_1, libTitles) {
@Override public View getView(int pos, View convert, ViewGroup parent) {
LinearLayout r = new LinearLayout(MainActivity.this);
r.setOrientation(LinearLayout.HORIZONTAL);
r.setGravity(Gravity.CENTER_VERTICAL);
r.setPadding(10, 24, 10, 24);
TextView tv = new TextView(MainActivity.this);
tv.setText(libTitles.get(pos));
tv.setTextColor(fg());
tv.setTextSize(textSize(16));
tv.setMaxLines(2);
tv.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
r.addView(tv);
IconView play = icon("play", 115);
play.filled = true;
play.setOnClickListener(v -> openLibraryItem(pos, false));
r.addView(play);
IconView dl = icon("download", 115);
dl.setOnClickListener(v -> openLibraryItem(pos, true));
r.addView(dl);
return r;
}
};
list.setAdapter(libAdapter);
root.addView(list);
go.setOnClickListener(v -> searchLibrary(query.getText().toString().trim()));
query.setOnEditorActionListener((v, action, event) -> {
searchLibrary(query.getText().toString().trim());
return true;
});
return root;
}
void searchLibrary(String q) {
if (q.isEmpty()) return;
libStatus.setText(t(36));
new Thread(() -> {
java.util.List<Sources.Item> items = Sources.freeLibrary(q);
runOnUiThread(() -> {
libTitles.clear(); libIds.clear(); libUrls.clear();
for (Sources.Item it : items) {
String line = it.title;
if (!it.sub.isEmpty()) line += "\n" + it.sub;
line += "  •  " + it.source;
libTitles.add(line);
libIds.add(it.title);
libUrls.add(it.url);
}
libAdapter.notifyDataSetChanged();
libStatus.setText(items.isEmpty() ? t(37) : t(40));
});
}).start();
}
void openLibraryItem(int pos, boolean download) {
String fileUrl = libUrls.get(pos);
String title = libIds.get(pos);
if (download) {
String name = Uri.parse(fileUrl).getLastPathSegment();
if (name == null || !name.contains(".")) name = title + ".mp3";
DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
DownloadManager.Request req = new DownloadManager.Request(Uri.parse(fileUrl));
req.setTitle(title);
req.setNotificationVisibility(
DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name);
dm.enqueue(req);
Toast.makeText(this, t(39), Toast.LENGTH_SHORT).show();
} else {
radioMode=false; playerFrom = libraryView;
PlaybackService.uris = new ArrayList<>(
Collections.singletonList(Uri.parse(fileUrl)));
PlaybackService.names = new ArrayList<>(
Collections.singletonList(title));
PlaybackService.logos = new ArrayList<>(Collections.singletonList(""));
PlaybackService.play(this, 0, 0);
show(playerView);
handler.postDelayed(() -> { initEq(); syncFromService(); }, 1500);
}
}
LinearLayout buildYoutube() {
LinearLayout root = page();
LinearLayout row = new LinearLayout(this);
row.setGravity(Gravity.CENTER_VERTICAL);
IconView backBtn = icon("back", 110);
backBtn.setOnClickListener(v -> show(mainView));
row.addView(backBtn);
EditText query = new EditText(this);
query.setHint(t(50));
query.setTextColor(fg());
query.setHintTextColor((fg() & 0x00FFFFFF) | 0x99000000);
query.setSingleLine(true);
query.setBackground(rounded(card(), 40));
query.setPadding(36, 28, 36, 28);
query.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
row.addView(query);
countryBtn = new Button(this);
countryBtn.setText(countryNames[prefs.getInt("radioCountry", 1)]);
countryBtn.setAllCaps(false);
countryBtn.setTextColor(Color.WHITE);
countryBtn.setBackground(rounded(accent(), 40));
LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-2, 130);
clp.setMargins(14, 0, 0, 0);
countryBtn.setLayoutParams(clp);
countryBtn.setOnClickListener(v ->
new AlertDialog.Builder(this)
.setItems(countryNames, (d, w) -> {
prefs.edit().putInt("radioCountry", w).apply();
countryBtn.setText(countryNames[w]);
loadRadio();
}).show());
row.addView(countryBtn);
Button fmBtn = new Button(this);
fmBtn.setText("FM");
fmBtn.setAllCaps(false);
fmBtn.setTextColor(fg());
fmBtn.setBackground(rounded(card(), 40));
LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(-2, 130);
flp.setMargins(14, 0, 0, 0);
fmBtn.setLayoutParams(flp);
fmBtn.setOnClickListener(v -> checkFm());
row.addView(fmBtn);
root.addView(row);
radioStatus = label("...", 13);
radioStatus.setAlpha(0.7f);
root.addView(radioStatus);
ListView list = new ListView(this);
list.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1));
list.setBackground(rounded(card(), 40));
list.setPadding(20, 10, 20, 10);
list.setDivider(new ColorDrawable(Color.parseColor("#22888888")));
list.setDividerHeight(2);
radioAdapter = new ArrayAdapter<String>(this,
android.R.layout.simple_list_item_1, radioNames) {
@Override public View getView(int pos, View convert, ViewGroup parent) {
LinearLayout r = new LinearLayout(MainActivity.this);
r.setOrientation(LinearLayout.HORIZONTAL);
r.setGravity(Gravity.CENTER_VERTICAL);
r.setPadding(10, 24, 10, 24);
ImageView logo=new ImageView(MainActivity.this);
logo.setLayoutParams(new LinearLayout.LayoutParams(120,120));
logo.setScaleType(ImageView.ScaleType.CENTER_CROP);
logo.setBackground(rounded(card(),24));
String lg=pos<radioLogos.size()?radioLogos.get(pos):"";
if(lg!=null&&logoCache.containsKey(lg))logo.setImageBitmap(logoCache.get(lg));
else if(lg!=null&&lg.startsWith("http"))new Thread(()->{try{
Bitmap b=BitmapFactory.decodeStream(new URL(lg).openStream());
if(b!=null){logoCache.put(lg,b);runOnUiThread(()->logo.setImageBitmap(b));}
}catch(Exception ignored){}}).start();
r.addView(logo);
TextView tv = new TextView(MainActivity.this);
tv.setText(radioNames.get(pos));
tv.setTextColor(fg());
tv.setTextSize(textSize(16));
tv.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
marquee(tv);
r.addView(tv);
IconView play = icon("play", 115);
play.filled = true;
play.setOnClickListener(v -> playRadio(pos));
r.addView(play);
return r;
}
};
list.setAdapter(radioAdapter);
list.setOnItemClickListener((p, v, pos, id) -> playRadio(pos));
root.addView(list);
query.addTextChangedListener(new TextWatcher() {
public void afterTextChanged(Editable s) {
String q = s.toString().toLowerCase();
for (int i = 0; i < radioNames.size(); i++) {
View child = list.getChildAt(i - list.getFirstVisiblePosition());
if (child != null) child.setVisibility(
radioNames.get(i).toLowerCase().contains(q)
? View.VISIBLE : View.GONE);
}
}
public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
public void onTextChanged(CharSequence s, int a, int c, int d) {}
});
return root;
}
void loadRadio() {
int ci = prefs.getInt("radioCountry", 1);
String cc = countryCodes[ci];
radioStatus.setText(t(36));
new Thread(() -> {
java.util.List<Sources.Item> items = Sources.radio(cc);
runOnUiThread(() -> {
radioNames.clear(); radioUrls.clear(); radioLogos.clear();
for (Sources.Item it : items) {
if(it.url==null||it.url.trim().isEmpty()
||it.title==null||it.title.trim().isEmpty())continue;
radioNames.add(it.title);
radioUrls.add(it.url);
radioLogos.add(it.logo);
}
radioAdapter.notifyDataSetChanged();
radioStatus.setText(items.isEmpty() ? t(37)
: countryNames[ci] + "  •  " + radioNames.size() + "  •  " + t(52));
});
}).start();
}
void playRadio(int pos) {
radioMode=true; playerFrom = youtubeView;
PlaybackService.uris = new ArrayList<>();
PlaybackService.names = new ArrayList<>();
PlaybackService.logos = new ArrayList<>(radioLogos);
for (int i = 0; i < radioUrls.size(); i++) {
PlaybackService.uris.add(Uri.parse(radioUrls.get(i)));
PlaybackService.names.add(radioNames.get(i));
}
PlaybackService.fails=0;
PlaybackService.play(this, pos, 0);
show(playerView);
updatePlayerTools();
handler.postDelayed(() -> { initEq(); syncFromService(); }, 1500);
}
void checkFm() {
PackageManager pm = getPackageManager();
String found = null;
for (android.content.pm.PackageInfo pi : pm.getInstalledPackages(0)) {
String p = pi.packageName.toLowerCase();
if (p.contains("fmradio") || p.endsWith(".fm")
|| p.contains("radio.fm")) {
found = pi.packageName;
break;
}
}
if (found != null) {
Intent launch = pm.getLaunchIntentForPackage(found);
if (launch != null) startActivity(launch);
} else {
Toast.makeText(this, "FM: " + t(51),
Toast.LENGTH_LONG).show();
}
}
LinearLayout buildPlayer() {
LinearLayout root = page();
root.setGravity(Gravity.CENTER_HORIZONTAL);
LinearLayout top = new LinearLayout(this);
top.setGravity(Gravity.CENTER_VERTICAL);
IconView backBtn = icon("back", 120);
backBtn.setOnClickListener(v -> show(playerFrom != null ? playerFrom : mainView));
top.addView(backBtn);
TextView title = label(t(0), 20);
title.setTypeface(Typeface.DEFAULT_BOLD);
title.setGravity(Gravity.CENTER);
title.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
top.addView(title);
IconView listBtn = icon("list", 120);
listBtn.setOnClickListener(v -> show(mainView));
top.addView(listBtn);
root.addView(top);
root.addView(spacer());
disc = new DiscView();
int discSize = (int) (getResources().getDisplayMetrics().widthPixels * 0.72);
LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(discSize, discSize);
dlp.gravity = Gravity.CENTER_HORIZONTAL;
disc.setLayoutParams(dlp);
root.addView(disc);
nowText2 = label(t(7), 20);
nowText2.setTypeface(Typeface.DEFAULT_BOLD);
nowText2.setGravity(Gravity.CENTER);
marquee(nowText2);
LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(-1, -2);
nlp.setMargins(0, 50, 0, 10);
nowText2.setLayoutParams(nlp);
root.addView(nowText2);
seekBar2 = new SeekBar(this);
seekBar2.setOnSeekBarChangeListener(seekListener());
root.addView(seekBar2);
timeText2 = label("0:00 / 0:00", 14);
timeText2.setAlpha(0.7f);
timeText2.setGravity(Gravity.CENTER);
root.addView(timeText2);
root.addView(spacer());
LinearLayout row = new LinearLayout(this);
row.setGravity(Gravity.CENTER);
IconView prevBtn = icon("prev", 150);
IconView backSkip = icon("rew", 150);
playBtn2 = icon("play", 230);
playBtn2.filled = true;
IconView fwdSkip = icon("ff", 150);
IconView nextBtn = icon("next", 150);
row.addView(prevBtn); row.addView(backSkip); row.addView(playBtn2);
row.addView(fwdSkip); row.addView(nextBtn);
root.addView(row);
root.addView(spacer());
toolsRow = new LinearLayout(this);
LinearLayout row2 = toolsRow;
row2.setGravity(Gravity.CENTER);
row2.addView(toolItem("sliders", t(3), v -> { initEq(); refreshEq(); show(eqView); }));
speedBox = toolItem("gauge", t(9), v -> cycleSpeed());
row2.addView(speedBox);
repeatBox = toolItem("repeat", t(10), v -> cycleRepeat());
row2.addView(repeatBox);
sleepBox = toolItem("moon", t(19).split(" ")[0], v -> cycleSleep());
row2.addView(sleepBox);
root.addView(row2);
updatePlayerTools();
playBtn2.setOnClickListener(v -> toggle());
nextBtn.setOnClickListener(v -> { PlaybackService.next(this); afterTrackChange(); });
prevBtn.setOnClickListener(v -> { PlaybackService.prev(this); afterTrackChange(); });
backSkip.setOnClickListener(v -> skip(-1));
fwdSkip.setOnClickListener(v -> skip(1));
return root;
}
LinearLayout buildLanguages() {
LinearLayout root = page();
TextView t = label(t(6), 24);
t.setTypeface(Typeface.DEFAULT_BOLD);
root.addView(t);
for (int i = 0; i < langNames.length; i++) {
final int l = i;
Button b = pillBtn(langNames[i] + (lang() == i ? "   •" : ""));
b.setTextSize(19);
b.setOnClickListener(v -> {
prefs.edit().putInt("lang", l).apply();
PlaybackService.refreshNotification();
recreate();
});
root.addView(b);
}
root.addView(spacer());
Button back = pillBtn(t(8));
back.setOnClickListener(v -> show(settingsView));
root.addView(back);
return root;
}
LinearLayout buildThemes() {
LinearLayout root = page();
LinearLayout top = new LinearLayout(this);
top.setGravity(Gravity.CENTER_VERTICAL);
IconView backBtn = icon("back", 110);
backBtn.setOnClickListener(v -> show(mainView));
top.addView(backBtn);
TextView title = label(t(4), 24);
title.setTypeface(Typeface.DEFAULT_BOLD);
top.addView(title);
root.addView(top);
ScrollView scroll = new ScrollView(this);
scroll.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1));
LinearLayout col = new LinearLayout(this);
col.setOrientation(LinearLayout.VERTICAL);
col.setPadding(6, 20, 6, 20);
for (int i = 0; i < themeBg.length; i++) {
final int th = i;
LinearLayout cardRow = new LinearLayout(this);
cardRow.setOrientation(LinearLayout.HORIZONTAL);
cardRow.setGravity(Gravity.CENTER_VERTICAL);
cardRow.setPadding(24, 18, 24, 18);
int tex = themeTexture[i];
Drawable d = tex == 0
? rounded(Color.parseColor(themeBg[i]), 44)
: new TextureDrawable(tex, Color.parseColor(themeBg[i]));
if (d instanceof TextureDrawable) {
GradientDrawable border = new GradientDrawable();
border.setCornerRadius(44);
border.setStroke(3, Color.parseColor("#33000000"));
cardRow.setBackground(new LayerDrawable(new Drawable[]{d, border}));
} else cardRow.setBackground(d);
LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
clp.setMargins(0, 10, 0, 10);
cardRow.setLayoutParams(clp);
DiscView miniDisc = new DiscView();
miniDisc.accentOverride = Color.parseColor(themeAccent[i]);
miniDisc.setLayoutParams(new LinearLayout.LayoutParams(190, 190));
cardRow.addView(miniDisc);
LinearLayout info = new LinearLayout(this);
info.setOrientation(LinearLayout.VERTICAL);
LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(0, -2, 1);
ilp.setMargins(26, 0, 10, 0);
info.setLayoutParams(ilp);
TextView name = new TextView(this);
name.setText(themeName(i));
name.setTextColor(Color.parseColor(themeFg[i]));
name.setTextSize(textSize(19));
name.setTypeface(Typeface.DEFAULT_BOLD);
info.addView(name);
TextView sample = new TextView(this);
sample.setText(t(0) + "  •  " + t(26));
sample.setTextColor(Color.parseColor(themeFg[i]));
sample.setAlpha(0.75f);
sample.setTextSize(textSize(14));
info.addView(sample);
LinearLayout dots = new LinearLayout(this);
dots.setOrientation(LinearLayout.HORIZONTAL);
dots.setPadding(0, 12, 0, 0);
String[] cols = {themeBg[i], themeCard[i], themeAccent[i], themeFg[i]};
for (String colr : cols) {
View dot = new View(this);
GradientDrawable gd = new GradientDrawable();
gd.setShape(GradientDrawable.OVAL);
try { gd.setColor(Color.parseColor(colr)); }
catch (Exception e) { gd.setColor(Color.GRAY); }
gd.setStroke(2, Color.parseColor("#33000000"));
dot.setBackground(gd);
LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(46, 46);
dlp.setMargins(0, 0, 14, 0);
dot.setLayoutParams(dlp);
dots.addView(dot);
}
info.addView(dots);
cardRow.addView(info);
IconView play = new IconView("play");
play.filled = true;
play.accentOverride = Color.parseColor(themeAccent[i]);
play.setLayoutParams(new LinearLayout.LayoutParams(130, 130));
cardRow.addView(play);
if (theme() == i) {
IconView check = new IconView("check");
check.colorOverride = Color.parseColor(themeAccent[i]);
check.setLayoutParams(new LinearLayout.LayoutParams(90, 90));
cardRow.addView(check);
}
cardRow.setOnClickListener(v -> previewTheme(th));
col.addView(cardRow);
}
scroll.addView(col);
root.addView(scroll);
Button apply = new Button(this);
apply.setText(t(32));
apply.setAllCaps(false);
apply.setTextColor(Color.WHITE);
apply.setTextSize(textSize(17));
apply.setBackground(rounded(accent(), 60));
apply.setPadding(40, 38, 40, 38);
apply.setOnClickListener(v -> {
if (previewTheme >= 0)
prefs.edit().putInt("theme", previewTheme).apply();
recreate();
});
root.addView(apply);
return root;
}
void previewTheme(int th) {
previewTheme = th;
int old = prefs.getInt("theme", 0);
prefs.edit().putInt("theme", th).apply();
LinearLayout fresh = buildThemes();
prefs.edit().putInt("theme", old).apply();
FrameLayout parent = (FrameLayout) themeView.getParent();
int index = parent.indexOfChild(themeView);
parent.removeView(themeView);
themeView = fresh;
parent.addView(themeView, index);
show(themeView);
}
LinearLayout buildSettings() {
LinearLayout root = page();
LinearLayout top = new LinearLayout(this);
top.setGravity(Gravity.CENTER_VERTICAL);
IconView backBtn = icon("back", 110);
backBtn.setOnClickListener(v -> show(mainView));
top.addView(backBtn);
TextView title = label(t(5), 24);
title.setTypeface(Typeface.DEFAULT_BOLD);
top.addView(title);
root.addView(top);
ScrollView scroll = new ScrollView(this);
scroll.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1));
LinearLayout col = new LinearLayout(this);
col.setOrientation(LinearLayout.VERTICAL);
col.setPadding(6, 20, 6, 20);
col.addView(settingRow("globe", t(6), langNames[lang()],
v -> show(langView)));
col.addView(settingRow("palette", t(4), themeName(theme()),
v -> show(themeView)));
col.addView(settingRow("sliders", t(3), "",
v -> { initEq(); refreshEq(); show(eqView); }));
col.addView(settingRow("gauge", t(9),
prefs.getFloat("speed", 1f) + "x", v -> cycleSpeed()));
col.addView(settingRow("repeat", t(10),
new String[]{t(11), t(12), t(13)}[prefs.getInt("repeat", 1)],
v -> cycleRepeat()));
col.addView(settingRow("ff", t(17),
prefs.getInt("skip", 10) + " " + t(18), v -> cycleSkip()));
col.addView(settingRow("moon", t(19),
prefs.getInt("sleep", 0) == 0 ? t(11)
: prefs.getInt("sleep", 0) + " " + t(20), v -> cycleSleep()));
col.addView(settingRow("next", t(14),
prefs.getBoolean("autoplay", true) ? t(15) : t(16),
v -> {
boolean cur = prefs.getBoolean("autoplay", true);
prefs.edit().putBoolean("autoplay", !cur).apply();
recreate();
}));
col.addView(settingRow("list", t(21),
prefs.getBoolean("sortAsc", true) ? t(22) : t(23),
v -> {
boolean cur = prefs.getBoolean("sortAsc", true);
prefs.edit().putBoolean("sortAsc", !cur).apply();
sortAll();
filter("");
recreate();
}));
col.addView(settingRow("play", t(24),
prefs.getBoolean("resume", true) ? t(15) : t(16),
v -> {
boolean cur = prefs.getBoolean("resume", true);
prefs.edit().putBoolean("resume", !cur).apply();
recreate();
}));
scroll.addView(col);
root.addView(scroll);
return root;
}
LinearLayout settingRow(String iconType, String name, String value,
View.OnClickListener click) {
LinearLayout row = new LinearLayout(this);
row.setOrientation(LinearLayout.HORIZONTAL);
row.setGravity(Gravity.CENTER_VERTICAL);
row.setPadding(26, 22, 26, 22);
row.setBackground(rounded(card(), 40));
LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
lp.setMargins(0, 9, 0, 9);
row.setLayoutParams(lp);
IconView ic = icon(iconType, 100);
row.addView(ic);
TextView tv = label(name, 17);
LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1);
tlp.setMargins(22, 0, 10, 0);
tv.setLayoutParams(tlp);
row.addView(tv);
TextView val = label(value, 15);
val.setTag(name);
val.setAlpha(0.7f);
row.addView(val);
row.setOnClickListener(click);
return row;
}
LinearLayout buildEq() {
LinearLayout root = page();
LinearLayout top = new LinearLayout(this);
top.setGravity(Gravity.CENTER_VERTICAL);
IconView backBtn = icon("back", 110);
backBtn.setOnClickListener(v -> show(playerView));
top.addView(backBtn);
TextView title = label(t(3), 24);
title.setTypeface(Typeface.DEFAULT_BOLD);
top.addView(title);
root.addView(top);
TextView presetLabel = label(t(27), 16);
presetLabel.setTypeface(Typeface.DEFAULT_BOLD);
presetLabel.setPadding(10, 30, 10, 10);
root.addView(presetLabel);
LinearLayout presets = new LinearLayout(this);
presets.setOrientation(LinearLayout.HORIZONTAL);
String[] presetNames = {"Normal", "Bass", "Treble", "Vocal", "Dance"};
for (int i = 0; i < presetNames.length; i++) {
final int pr = i;
Button b = new Button(this);
b.setText(presetNames[i]);
b.setAllCaps(false);
b.setTextSize(13);
b.setTextColor(fg());
b.setBackground(rounded(card(), 50));
LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
lp.setMargins(6, 6, 6, 6);
b.setLayoutParams(lp);
b.setOnClickListener(v -> applyPreset(pr));
presets.addView(b);
}
root.addView(presets);
TextView manualLabel = label(t(28), 16);
manualLabel.setTypeface(Typeface.DEFAULT_BOLD);
manualLabel.setPadding(10, 30, 10, 10);
root.addView(manualLabel);
for (int i = 0; i < 5; i++) {
LinearLayout row = new LinearLayout(this);
row.setGravity(Gravity.CENTER_VERTICAL);
TextView band = label((i + 1) + "", 14);
band.setLayoutParams(new LinearLayout.LayoutParams(70, -2));
row.addView(band);
SeekBar sb = new SeekBar(this);
sb.setMax(30);
sb.setProgress(prefs.getInt("band" + i, 15));
sb.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
final int bandIndex = i;
sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
public void onProgressChanged(SeekBar s, int prog, boolean user) {
if (!user) return;
prefs.edit().putInt("band" + bandIndex, prog).apply();
applyBand(bandIndex, prog);
}
public void onStartTrackingTouch(SeekBar s) {}
public void onStopTrackingTouch(SeekBar s) {}
});
row.addView(sb);
root.addView(row);
}
TextView bassLabel = label(t(29), 16);
bassLabel.setTypeface(Typeface.DEFAULT_BOLD);
bassLabel.setPadding(10, 30, 10, 10);
root.addView(bassLabel);
SeekBar bassBar = new SeekBar(this);
bassBar.setMax(1000);
bassBar.setProgress(prefs.getInt("bass", 0));
bassBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
public void onProgressChanged(SeekBar s, int prog, boolean user) {
if (!user) return;
prefs.edit().putInt("bass", prog).apply();
try { if (bass != null) bass.setStrength((short) prog); }
catch (Exception ignored) {}
}
public void onStartTrackingTouch(SeekBar s) {}
public void onStopTrackingTouch(SeekBar s) {}
});
root.addView(bassBar);
root.addView(spacer());
Button reset = pillBtn(t(30));
reset.setOnClickListener(v -> {
for (int i = 0; i < 5; i++) {
prefs.edit().putInt("band" + i, 15).apply();
applyBand(i, 15);
}
prefs.edit().putInt("bass", 0).apply();
try { if (bass != null) bass.setStrength((short) 0); }
catch (Exception ignored) {}
recreate();
});
root.addView(reset);
return root;
}
void refreshEq() {}
void initEq() {
try {
if (player() == null) return;
int session = player().getAudioSessionId();
if (eq == null) {
eq = new Equalizer(0, session);
eq.setEnabled(true);
for (int i = 0; i < 5 && i < eq.getNumberOfBands(); i++)
applyBand(i, prefs.getInt("band" + i, 15));
}
if (bass == null) {
bass = new BassBoost(0, session);
bass.setEnabled(true);
bass.setStrength((short) prefs.getInt("bass", 0));
}
} catch (Exception ignored) {}
}
void applyBand(int band, int prog) {
try {
if (eq == null || band >= eq.getNumberOfBands()) return;
short[] range = eq.getBandLevelRange();
short level = (short) (range[0] + (range[1] - range[0]) * prog / 30);
eq.setBandLevel((short) band, level);
} catch (Exception ignored) {}
}
void applyPreset(int pr) {
int[][] presets = {
{15,15,15,15,15},
{24,21,15,13,12},
{12,13,15,21,24},
{12,16,22,20,14},
{22,19,14,18,21}
};
initEq();
for (int i = 0; i < 5; i++) {
prefs.edit().putInt("band" + i, presets[pr][i]).apply();
applyBand(i, presets[pr][i]);
}
recreate();
}
void setPlaying(boolean playing) {
playBtn.playing = playing;
playBtn2.playing = playing;
playBtn.invalidate();
playBtn2.invalidate();
}
void toggle() {
if (player() == null) {
if (!uris.isEmpty()) playAt(0);
return;
}
if (player().isPlaying()) {
player().pause();
setPlaying(false);
} else {
player().start();
setPlaying(true);
}
PlaybackService.refreshNotification();
}
void playAt(int pos) {
radioMode=false; playerFrom = mainView;
PlaybackService.uris = new ArrayList<>(uris);
PlaybackService.names = new ArrayList<>(names);
PlaybackService.logos = new ArrayList<>();
for (int i = 0; i < names.size(); i++) PlaybackService.logos.add("");
int resumePos = 0;
if (prefs.getBoolean("resume", true)
&& uris.get(pos).toString().equals(prefs.getString("lastUri", "")))
resumePos = prefs.getInt("lastPos", 0);
PlaybackService.play(this, pos, resumePos);
prefs.edit().putString("lastUri", uris.get(pos).toString()).apply();
show(playerView);
updatePlayerTools();
handler.postDelayed(() -> { initEq(); syncFromService(); }, 1200);
}
void afterTrackChange() {
handler.postDelayed(() -> { initEq(); syncFromService(); }, 800);
}
void skip(int dir) {
try {
if (player() == null) return;
int amount = prefs.getInt("skip", 10) * 1000 * dir;
int target = player().getCurrentPosition() + amount;
if (target < 0) target = 0;
if (player().getDuration() > 0 && target > player().getDuration())
target = player().getDuration();
player().seekTo(target);
} catch (Exception ignored) {}
}
SeekBar.OnSeekBarChangeListener seekListener() {
return new SeekBar.OnSeekBarChangeListener() {
public void onProgressChanged(SeekBar s, int prog, boolean user) {
if (user && player() != null) {
try { player().seekTo(prog); } catch (Exception ignored) {}
}
}
public void onStartTrackingTouch(SeekBar s) { seeking = true; }
public void onStopTrackingTouch(SeekBar s) { seeking = false; }
};
}
String fmt(int ms) {
int sec = ms / 1000;
return (sec / 60) + ":" + String.format("%02d", sec % 60);
}
void tick() {
handler.postDelayed(() -> {
try {
if (player() != null && !seeking) {
int dur = player().getDuration();
int pos = player().getCurrentPosition();
if (dur > 0) {
seekBar.setMax(dur);
seekBar2.setMax(dur);
seekBar.setProgress(pos);
seekBar2.setProgress(pos);
String txt = fmt(pos) + " / " + fmt(dur);
timeText.setText(txt);
timeText2.setText(radioMode ? t(52) : txt);
}
setPlaying(player().isPlaying());
if (current() >= 0 && current() < PlaybackService.names.size()) {
nowText.setText(PlaybackService.names.get(current()));
nowText2.setText(PlaybackService.names.get(current()));
}
if (!radioMode && player().isPlaying() && current() >= 0
&& current() < PlaybackService.uris.size()) {
prefs.edit()
.putString("lastUri", PlaybackService.uris.get(current()).toString())
.putInt("lastPos", pos)
.apply();
}
}
} catch (Exception ignored) {}
tick();
}, 500);
}
void showTimeInput() {
try {
if (radioMode || player() == null || player().getDuration() <= 0) return;
EditText input = new EditText(this);
input.setHint("1:30");
input.setInputType(InputType.TYPE_CLASS_TEXT);
new AlertDialog.Builder(this)
.setTitle(fmt(player().getCurrentPosition()) + " / "
+ fmt(player().getDuration()))
.setView(input)
.setPositiveButton("OK", (d, w) -> {
try {
String s = input.getText().toString().trim();
int target;
if (s.contains(":")) {
String[] parts = s.split(":");
target = (Integer.parseInt(parts[0]) * 60
+ Integer.parseInt(parts[1])) * 1000;
} else target = Integer.parseInt(s) * 1000;
if (target < 0) target = 0;
if (target > player().getDuration())
target = player().getDuration();
player().seekTo(target);
} catch (Exception ignored) {}
})
.setNegativeButton(t(8), null)
.show();
} catch (Exception ignored) {}
}
void cycleSpeed() {
float[] speeds = {0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f};
float cur = prefs.getFloat("speed", 1f);
int idx = 2;
for (int i = 0; i < speeds.length; i++)
if (speeds[i] == cur) idx = i;
float next = speeds[(idx + 1) % speeds.length];
prefs.edit().putFloat("speed", next).apply();
try {
if (player() != null && Build.VERSION.SDK_INT >= 23)
player().setPlaybackParams(player().getPlaybackParams().setSpeed(next));
} catch (Exception ignored) {}
updatePlayerTools();
if (settingsView.getVisibility() == View.VISIBLE) recreate();
}
void cycleRepeat() {
int next = (prefs.getInt("repeat", 1) + 1) % 3;
prefs.edit().putInt("repeat", next).apply();
updatePlayerTools();
if (settingsView.getVisibility() == View.VISIBLE) recreate();
}
void cycleSkip() {
int[] values = {5, 10, 15, 30, 60};
int cur = prefs.getInt("skip", 10);
int idx = 1;
for (int i = 0; i < values.length; i++)
if (values[i] == cur) idx = i;
prefs.edit().putInt("skip", values[(idx + 1) % values.length]).apply();
recreate();
}
void cycleSleep() {
int[] values = {0, 5, 10, 15, 30, 45, 60, 90};
int cur = prefs.getInt("sleep", 0);
int idx = 0;
for (int i = 0; i < values.length; i++)
if (values[i] == cur) idx = i;
int next = values[(idx + 1) % values.length];
prefs.edit().putInt("sleep", next).apply();
if (sleepRunnable != null) handler.removeCallbacks(sleepRunnable);
if (next > 0) {
sleepRunnable = () -> {
try {
if (player() != null && player().isPlaying()) {
player().pause();
setPlaying(false);
}
} catch (Exception ignored) {}
prefs.edit().putInt("sleep", 0).apply();
updatePlayerTools();
};
handler.postDelayed(sleepRunnable, next * 60L * 1000L);
}
updatePlayerTools();
if (settingsView.getVisibility() == View.VISIBLE) recreate();
}
void updatePlayerTools() {
if(toolsRow!=null)toolsRow.setVisibility(radioMode?View.GONE:View.VISIBLE);
if(seekBar2!=null)seekBar2.setVisibility(radioMode?View.GONE:View.VISIBLE);
if(timeText2!=null&&radioMode)timeText2.setText(t(52));
float speed = prefs.getFloat("speed", 1f);
setToolState(speedBox, t(9) + ": " + speed + "x", speed != 1f);
int repeat = prefs.getInt("repeat", 1);
setToolState(repeatBox, t(10) + ": "
+ new String[]{t(11), t(12), t(13)}[repeat], repeat != 1);
int sleep = prefs.getInt("sleep", 0);
setToolState(sleepBox, sleep == 0 ? t(19).split(" ")[0]
: sleep + " " + t(20), sleep != 0);
}
boolean isFav(Uri uri) {
return prefs.getStringSet("favs", new HashSet<>())
.contains(uri.toString());
}
void toggleFav(Uri uri) {
HashSet<String> favs = new HashSet<>(
prefs.getStringSet("favs", new HashSet<>()));
if (favs.contains(uri.toString())) favs.remove(uri.toString());
else favs.add(uri.toString());
prefs.edit().putStringSet("favs", favs).apply();
filter("");
}
ArrayList<String> listNames() {
ArrayList<String> out = new ArrayList<>(
prefs.getStringSet("listNames", new HashSet<>()));
Collections.sort(out);
return out;
}
void showLists() {
ArrayList<String> lists = listNames();
String[] items = new String[lists.size() + 2];
items[0] = t(48);
items[1] = t(44);
for (int i = 0; i < lists.size(); i++) items[i + 2] = lists.get(i);
new AlertDialog.Builder(this)
.setTitle(t(43))
.setItems(items, (d, w) -> {
if (w == 0) {
curList = null; favOnly = false; filter("");
} else if (w == 1) {
EditText input = new EditText(this);
input.setHint(t(47));
new AlertDialog.Builder(this)
.setTitle(t(44))
.setView(input)
.setPositiveButton("OK", (d2, w2) -> {
String name = input.getText().toString().trim();
if (!name.isEmpty()) {
HashSet<String> set = new HashSet<>(
prefs.getStringSet("listNames", new HashSet<>()));
set.add(name);
prefs.edit().putStringSet("listNames", set).apply();
}
})
.setNegativeButton(t(8), null)
.show();
} else {
curList = lists.get(w - 2);
favOnly = false;
filter("");
}
}).show();
}
void addSelectedToList() {
ArrayList<String> lists = listNames();
if (lists.isEmpty()) {
Toast.makeText(this, t(44), Toast.LENGTH_SHORT).show();
return;
}
new AlertDialog.Builder(this)
.setTitle(t(45))
.setItems(lists.toArray(new String[0]), (d, w) -> {
String name = lists.get(w);
HashSet<String> set = new HashSet<>(
prefs.getStringSet("list_" + name, new HashSet<>()));
set.addAll(selected);
prefs.edit().putStringSet("list_" + name, set).apply();
selected.clear();
selectMode = false;
adapter.notifyDataSetChanged();
}).show();
}
void filter(String q) {
uris.clear();
names.clear();
Set<String> favs = prefs.getStringSet("favs", new HashSet<>());
Set<String> inList = curList == null ? null
: prefs.getStringSet("list_" + curList, new HashSet<>());
String query = q.toLowerCase();
for (int i = 0; i < allUris.size(); i++) {
String key = allUris.get(i).toString();
if (favOnly && !favs.contains(key)) continue;
if (inList != null && !inList.contains(key)) continue;
if (!query.isEmpty()
&& !allNames.get(i).toLowerCase().contains(query)) continue;
uris.add(allUris.get(i));
names.add(allNames.get(i));
}
if (adapter != null) adapter.notifyDataSetChanged();
if (folderText != null && !allNames.isEmpty())
folderText.setText(names.size() + " " + t(26));
}
void sortAll() {
ArrayList<Integer> order = new ArrayList<>();
for (int i = 0; i < allNames.size(); i++) order.add(i);
boolean asc = prefs.getBoolean("sortAsc", true);
Collections.sort(order, (a, b) -> asc
? allNames.get(a).compareToIgnoreCase(allNames.get(b))
: allNames.get(b).compareToIgnoreCase(allNames.get(a)));
ArrayList<Uri> sortedUris = new ArrayList<>();
ArrayList<String> sortedNames = new ArrayList<>();
for (int i : order) {
sortedUris.add(allUris.get(i));
sortedNames.add(allNames.get(i));
}
allUris = sortedUris;
allNames = sortedNames;
}
void showSource() {
ArrayList<String> sources = new ArrayList<>(
prefs.getStringSet("sources", new HashSet<>()));
String[] items = new String[sources.size() + 1];
items[0] = t(41);
for (int i = 0; i < sources.size(); i++) {
Uri u = Uri.parse(sources.get(i));
String name = u.getLastPathSegment();
items[i + 1] = name == null ? sources.get(i) : name;
}
new AlertDialog.Builder(this)
.setTitle(t(33))
.setItems(items, (d, w) -> {
if (w == 0) pickFolder();
else loadFolder(Uri.parse(sources.get(w - 1)));
}).show();
}
void pickFolder() {
Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
| Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
startActivityForResult(intent, 1);
}
void loadSources() {
ArrayList<String> sources = new ArrayList<>(
prefs.getStringSet("sources", new HashSet<>()));
if (!sources.isEmpty()) loadFolder(Uri.parse(sources.get(0)));
}
void loadFolder(Uri treeUri) {
new Thread(() -> {
ArrayList<Uri> foundUris = new ArrayList<>();
ArrayList<String> foundNames = new ArrayList<>();
try {
String docId = DocumentsContract.getTreeDocumentId(treeUri);
scanFolder(treeUri, docId, foundUris, foundNames);
} catch (Exception ignored) {}
runOnUiThread(() -> {
allUris = foundUris;
allNames = foundNames;
sortAll();
filter("");
if (folderText != null)
folderText.setText(allNames.size() + " " + t(26));
});
}).start();
}
void scanFolder(Uri treeUri, String parentId,
ArrayList<Uri> foundUris, ArrayList<String> foundNames) {
Uri childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(
treeUri, parentId);
Cursor cursor = null;
try {
cursor = getContentResolver().query(childrenUri,
new String[]{
DocumentsContract.Document.COLUMN_DOCUMENT_ID,
DocumentsContract.Document.COLUMN_DISPLAY_NAME,
DocumentsContract.Document.COLUMN_MIME_TYPE
}, null, null, null);
if (cursor == null) return;
while (cursor.moveToNext()) {
String docId = cursor.getString(0);
String name = cursor.getString(1);
String mime = cursor.getString(2);
if (DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) {
scanFolder(treeUri, docId, foundUris, foundNames);
} else if (mime != null && mime.startsWith("audio/")
|| isAudioName(name)) {
Uri docUri = DocumentsContract.buildDocumentUriUsingTree(
treeUri, docId);
foundUris.add(docUri);
foundNames.add(name == null ? "Audio" : stripExt(name));
}
}
} catch (Exception ignored) {
} finally {
if (cursor != null) cursor.close();
}
}
boolean isAudioName(String name) {
if (name == null) return false;
String n = name.toLowerCase();
return n.endsWith(".mp3") || n.endsWith(".m4a") || n.endsWith(".aac")
|| n.endsWith(".ogg") || n.endsWith(".opus") || n.endsWith(".wav")
|| n.endsWith(".flac") || n.endsWith(".amr") || n.endsWith(".3gp");
}
String stripExt(String name) {
int dot = name.lastIndexOf('.');
return dot > 0 ? name.substring(0, dot) : name;
}
String fetch(String url) throws Exception {
HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
con.setConnectTimeout(12000);
con.setReadTimeout(12000);
con.setRequestProperty("User-Agent", "Sawtiyati/1.0");
BufferedReader br = new BufferedReader(
new InputStreamReader(con.getInputStream(), "UTF-8"));
StringBuilder sb = new StringBuilder();
String line;
while ((line = br.readLine()) != null) sb.append(line);
br.close();
return sb.toString();
}
@Override protected void onActivityResult(int request, int result, Intent data) {
super.onActivityResult(request, result, data);
if (request == 1 && result == RESULT_OK && data != null
&& data.getData() != null) {
Uri treeUri = data.getData();
try {
getContentResolver().takePersistableUriPermission(treeUri,
Intent.FLAG_GRANT_READ_URI_PERMISSION);
} catch (Exception ignored) {}
HashSet<String> sources = new HashSet<>(
prefs.getStringSet("sources", new HashSet<>()));
sources.add(treeUri.toString());
prefs.edit().putStringSet("sources", sources).apply();
loadFolder(treeUri);
}
}
@Override public void onBackPressed() {
if (playerView.getVisibility() == View.VISIBLE) {
show(playerFrom != null ? playerFrom : mainView);
} else if (libraryView.getVisibility() == View.VISIBLE
|| youtubeView.getVisibility() == View.VISIBLE
|| settingsView.getVisibility() == View.VISIBLE
|| themeView.getVisibility() == View.VISIBLE
|| langView.getVisibility() == View.VISIBLE) {
show(mainView);
} else if (eqView.getVisibility() == View.VISIBLE) {
show(playerView);
} else {
super.onBackPressed();
}
}
}
