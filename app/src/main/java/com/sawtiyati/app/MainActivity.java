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
    LinearLayout repeatBox, speedBox, sleepBox;
    WebView web;
    DiscView disc;
    SharedPreferences prefs;
    boolean seeking = false;
    int previewTheme = -1;
    Runnable sleepRunnable;
    boolean favOnly=false; String curList=null;
    boolean selectMode=false; java.util.HashSet<String> selected=new java.util.HashSet<>();
    float touchX=0,touchY=0; long touchTime=0;
    ArrayList<String> radioNames = new ArrayList<>(), radioUrls = new ArrayList<>();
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
         "لا نتائج","جارٍ التحميل للتشغيل...","بدأ التحميل","المكتبة الحرة: شغّل أو حمّل","إضافة مجلد","المفضلة","قوائم التشغيل","إضافة إلى قائمة","قائمة جديدة","حذف","اسم القائمة","الكل"},
        {"Mes Audios","Choisir le dossier audio","Rechercher dans le dossier","Son","Thème","Réglages","Langue",
         "Choisissez un audio","Retour","Vitesse","Répéter","Non","Tout","Un",
         "Lecture automatique","Activé","Désactivé","Avance / retour","secondes","Minuterie sommeil",
         "minutes","Tri de la liste","Croissant","Décroissant","Reprendre la position","Dernière écoute",
         "audios","Préréglages","Manuel","Renfort des basses","Réinitialiser","Lancez d'abord un audio",
         "Appliquer ce thème","Source","Bibliothèque libre","Rechercher dans la bibliothèque","Recherche...",
         "Aucun résultat","Chargement...","Téléchargement commencé","Bibliothèque libre : lire ou télécharger","Ajouter un dossier","Favoris","Playlists","Ajouter à une playlist","Nouvelle playlist","Supprimer","Nom de la playlist","Tout"},
        {"My Audios","Choose audio folder","Search in folder","Sound","Theme","Settings","Language",
         "Choose an audio","Back","Speed","Repeat","Off","All","One",
         "Autoplay next","On","Off","Skip duration","seconds","Sleep timer",
         "minutes","List order","Ascending","Descending","Resume last position","Last played",
         "audios","Presets","Manual","Bass boost","Reset","Play an audio first",
         "Apply this theme","Source","Free Library","Search the free library","Searching...",
         "No results","Loading...","Download started","Free library: play or download","Add folder","Favorites","Playlists","Add to playlist","New playlist","Delete","Playlist name","All"},
        {"Mis Audios","Elegir carpeta de audio","Buscar en la carpeta","Sonido","Tema","Ajustes","Idioma",
         "Elige un audio","Volver","Velocidad","Repetir","No","Todo","Uno",
         "Reproducción automática","Activado","Desactivado","Salto","segundos","Temporizador",
         "minutos","Orden de la lista","Ascendente","Descendente","Reanudar posición","Último audio",
         "audios","Preajustes","Manual","Refuerzo de graves","Restablecer","Reproduce un audio primero",
         "Aplicar este tema","Fuente","Biblioteca libre","Buscar en la biblioteca","Buscando...",
         "Sin resultados","Cargando...","Descarga iniciada","Biblioteca libre: reproducir o descargar","Añadir carpeta","Favoritos","Listas","Añadir a lista","Nueva lista","Eliminar","Nombre de la lista","Todo"},
        {"Imsliwen-iw","Fren aslag n yimsliwen","Nadi deg uslag","Imesli","Aneɣmis","Iɣewwaren","Tutlayt",
         "Fren imesli","Uɣal","Tazzla","Ales","Ala","Akk","Yiwen",
         "Aselkem awurman","Yermed","Yemdel","Tanzagt n usikel","tisinin","Asrag n yiḍes",
         "tidqiqin","Amizzwer n tebdart","S ufella","S wadda","Ales anida teḥbes","Anida tesliḍ aneggaru",
         "imsliwen","Iɣewwaren iḥeḍren","S ufus","Anerni n bass","Ales iɣewwaren","Selkem imesli d amezwaru",
         "Ssexdem aneɣmis-a","Aɣbalu","Taseddart tilellit","Nadi deg tseddart","La inadi...",
         "Ulac igemmaḍ","La isali...","Asider yebda","Taseddart tilellit: selkem neɣ sider","Rnu aslag","Iḥemmlen","Tibdartin","Rnu ɣer tebdart","Tabdart tamaynut","Kkes","Isem n tebdart","Akk"}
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
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5*u);
                    float[] xs = {cx - 22*u, cx, cx + 22*u};
                    float[] ys = {cy - 8*u, cy + 12*u, cy - 16*u};
                    for (int i = 0; i < 3; i++) {
                        c.drawLine(xs[i], cy - 26*u, xs[i], cy + 26*u, p);
                        p.setStyle(Paint.Style.FILL);
                        p.setColor(colorOverride != 0 ? Color.TRANSPARENT : bg());
                        c.drawCircle(xs[i], ys[i], 9*u, p);
                        p.setColor(col); p.setStyle(Paint.Style.STROKE);
                        c.drawCircle(xs[i], ys[i], 9*u, p);
                    }
                    break;
                case "palette":
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5*u);
                    c.drawCircle(cx, cy, 28*u, p);
                    p.setStyle(Paint.Style.FILL);
                    float[][] dots = {{-14,-12},{12,-16},{18,6},{-4,16}};
                    for (float[] d : dots) c.drawCircle(cx + d[0]*u, cy + d[1]*u, 6*u, p);
                    break;
                case "gear":
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(6*u);
                    for (int i = 0; i < 8; i++) {
                        double a = Math.toRadians(i * 45);
                        c.drawLine(cx + (float) Math.cos(a) * 20*u, cy + (float) Math.sin(a) * 20*u,
                                   cx + (float) Math.cos(a) * 30*u, cy + (float) Math.sin(a) * 30*u, p);
                    }
                    c.drawCircle(cx, cy, 17*u, p);
                    p.setStyle(Paint.Style.FILL);
                    c.drawCircle(cx, cy, 6*u, p);
                    break;
                case "back": {
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(6*u);
                    Path tr = new Path();
                    tr.moveTo(cx + 14*u, cy - 22*u);
                    tr.lineTo(cx - 12*u, cy);
                    tr.lineTo(cx + 14*u, cy + 22*u);
                    c.drawPath(tr, p);
                    break;
                }
                case "folder":
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5*u);
                    Path f = new Path();
                    f.moveTo(cx - 30*u, cy + 22*u);
                    f.lineTo(cx - 30*u, cy - 20*u);
                    f.lineTo(cx - 8*u, cy - 20*u);
                    f.lineTo(cx + 2*u, cy - 10*u);
                    f.lineTo(cx + 30*u, cy - 10*u);
                    f.lineTo(cx + 30*u, cy + 22*u);
                    f.close();
                    c.drawPath(f, p);
                    break;
                case "book":
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5*u);
                    Path bk = new Path();
                    bk.moveTo(cx, cy - 20*u);
                    bk.quadTo(cx - 16*u, cy - 30*u, cx - 30*u, cy - 24*u);
                    bk.lineTo(cx - 30*u, cy + 24*u);
                    bk.quadTo(cx - 16*u, cy + 18*u, cx, cy + 28*u);
                    bk.quadTo(cx + 16*u, cy + 18*u, cx + 30*u, cy + 24*u);
                    bk.lineTo(cx + 30*u, cy - 24*u);
                    bk.quadTo(cx + 16*u, cy - 30*u, cx, cy - 20*u);
                    bk.lineTo(cx, cy + 28*u);
                    c.drawPath(bk, p);
                    break;
                case "radio":
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5*u);
                    c.drawRoundRect(cx - 30*u, cy - 8*u, cx + 30*u, cy + 28*u, 8*u, 8*u, p);
                    c.drawLine(cx - 18*u, cy - 8*u, cx + 24*u, cy - 34*u, p);
                    p.setStyle(Paint.Style.FILL);
                    c.drawCircle(cx + 24*u, cy - 34*u, 5*u, p);
                    c.drawCircle(cx - 14*u, cy + 10*u, 9*u, p);
                    c.drawCircle(cx + 16*u, cy + 2*u, 4*u, p);
                    c.drawCircle(cx + 16*u, cy + 16*u, 4*u, p);
                    break;
                case "moon":
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5*u);
                    Path m = new Path();
                    m.addArc(cx - 26*u, cy - 28*u, cx + 30*u, cy + 28*u, 60, 240);
                    m.arcTo(cx - 6*u, cy - 24*u, cx + 34*u, cy + 24*u, 110, -220, false);
                    c.drawPath(m, p);
                    break;
                case "repeat":
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5*u);
                    c.drawArc(cx - 24*u, cy - 24*u, cx + 24*u, cy + 24*u, -40, 260, false, p);
                    p.setStyle(Paint.Style.FILL);
                    Path ah = new Path();
                    ah.moveTo(cx + 24*u, cy - 30*u);
                    ah.lineTo(cx + 34*u, cy - 12*u);
                    ah.lineTo(cx + 14*u, cy - 12*u);
                    ah.close();
                    c.drawPath(ah, p);
                    break;
                case "heart":
                    p.setStyle(Paint.Style.FILL);
                    Path ht = new Path();
                    ht.moveTo(cx, cy + 24*u);
                    ht.cubicTo(cx - 34*u, cy - 2*u, cx - 20*u, cy - 28*u, cx, cy - 12*u);
                    ht.cubicTo(cx + 20*u, cy - 28*u, cx + 34*u, cy - 2*u, cx, cy + 24*u);
                    c.drawPath(ht, p);
                    break;
                case "list":
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5*u);
                    for (int i = -1; i <= 1; i++) {
                        c.drawLine(cx - 8*u, cy + i * 16*u, cx + 28*u, cy + i * 16*u, p);
                        p.setStyle(Paint.Style.FILL);
                        c.drawCircle(cx - 22*u, cy + i * 16*u, 4*u, p);
                        p.setStyle(Paint.Style.STROKE);
                    }
                    break;
                case "gauge":
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5*u);
                    c.drawArc(cx - 28*u, cy - 24*u, cx + 28*u, cy + 32*u, 180, 180, false, p);
                    c.drawLine(cx, cy + 4*u, cx + 16*u, cy - 14*u, p);
                    p.setStyle(Paint.Style.FILL);
                    c.drawCircle(cx, cy + 4*u, 6*u, p);
                    break;
            }
        }
    }
    IconView icon(String type, int size) {
        IconView v = new IconView(type);
        v.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        return v;
    }
    LinearLayout toolItem(String type, String label, View.OnClickListener click) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
        box.setPadding(4, 6, 4, 6);
        IconView iv = icon(type, 76);
        iv.setBackground(rounded(card(), 28));
        box.addView(iv);
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(fg());
        tv.setTextSize(10);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        box.addView(tv);
        box.setOnClickListener(click);
        return box;
    }
    void setToolState(LinearLayout box, String text, boolean active) {
        if (box == null) return;
        TextView tv = (TextView) box.getChildAt(1);
        tv.setText(text);
        tv.setTextColor(active ? accent() : fg());
        tv.setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        IconView iv = (IconView) box.getChildAt(0);
        iv.colorOverride = active ? accent() : 0;
        iv.invalidate();
    }
    void updatePlayerTools() {
        int repeat = prefs.getInt("repeat", 0);
        setToolState(repeatBox, t(10) + ": " + t(11 + repeat), repeat != 0);
        float speed = prefs.getFloat("speed", 1f);
        setToolState(speedBox, t(9) + ": " + speed + "x", speed != 1f);
        int sleep = prefs.getInt("sleep", 0);
        setToolState(sleepBox, sleep == 0 ? t(19).split(" ")[0]
            : sleep + " " + t(20), sleep != 0);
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
                for (int i = 0; i < 18; i++) {
                    float x = rnd.nextFloat() * w, y = 0;
                    boolean gold = i % 7 == 0;
                    p.setStyle(Paint.Style.STROKE);
                    p.setColor(gold ? Color.parseColor("#66B45309")
                                    : Color.parseColor("#40808080"));
                    p.setStrokeWidth(gold ? 1.2f : 1 + rnd.nextFloat() * 2);
                    Path path = new Path();
                    path.moveTo(x, y);
                    while (y < h) {
                        x += (rnd.nextFloat() - 0.5f) * 80;
                        y += 50 + rnd.nextFloat() * 80;
                        path.lineTo(x, y);
                    }
                    c.drawPath(path, p);
                }
            } else if (type == 3) {
                p.setStyle(Paint.Style.FILL);
                for (int i = 0; i < 1800; i++) {
                    p.setColor(rnd.nextBoolean() ? Color.parseColor("#22000000")
                                                 : Color.parseColor("#14FFD9A0"));
                    c.drawCircle(rnd.nextFloat() * w, rnd.nextFloat() * h,
                        1 + rnd.nextFloat() * 2.5f, p);
                }
            } else if (type == 4) {
                p.setStyle(Paint.Style.FILL);
                for (int i = 0; i < 400; i++) {
                    float x = rnd.nextFloat() * w;
                    p.setColor(rnd.nextBoolean() ? Color.parseColor("#18FFFFFF")
                                                 : Color.parseColor("#18000000"));
                    c.drawRect(x, 0, x + 1.5f, h, p);
                }
            }
        }
        @Override public void setAlpha(int a) {}
        @Override public void setColorFilter(ColorFilter f) {}
        @Override public int getOpacity() { return PixelFormat.OPAQUE; }
    }
    Drawable themeBackground() { return new TextureDrawable(themeTexture[theme()], bg()); }
    GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius);
        return d;
    }
    Button pillBtn(String t) {
        Button b = new Button(this);
        b.setText(t); b.setAllCaps(false);
        b.setTextColor(fg()); b.setTextSize(textSize(15));
        GradientDrawable d = rounded(card(), 40);
        d.setStroke(2, Color.parseColor("#33888888"));
        b.setBackground(d);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 125);
        lp.setMargins(4, 7, 4, 7);
        b.setLayoutParams(lp);
        return b;
    }
    TextView label(String t, int size) {
        TextView v = new TextView(this);
        v.setText(t); v.setTextSize(textSize(size)); v.setTextColor(fg());
        v.setGravity(Gravity.CENTER); v.setPadding(0, 8, 0, 8);
        return v;
    }
    void marquee(TextView v) {
        v.setSingleLine(true);
        v.setEllipsize(TextUtils.TruncateAt.MARQUEE);
        v.setMarqueeRepeatLimit(-1);
        v.setSelected(true);
        v.setFocusable(false);
        v.setClickable(false);
    }
    String fmt(int ms) {
        if (ms < 0) ms = 0;
        int s = ms / 1000;
        return String.format(Locale.US, "%d:%02d", s / 60, s % 60);
    }
    void setPlaying(boolean playing) {
        if (playBtn != null) { playBtn.playing = playing; playBtn.invalidate(); }
        if (playBtn2 != null) { playBtn2.playing = playing; playBtn2.invalidate(); }
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("app", MODE_PRIVATE);
        previewTheme = theme();
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                   != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 5);
        }
        FrameLayout frame = new FrameLayout(this);
        mainView = buildMain();
        playerView = buildPlayer();
        settingsView = buildSettings();
        eqView = buildEq();
        themeView = buildThemes();
        langView = buildLanguages();
        youtubeView = buildYoutube();
        libraryView = buildLibrary();
        playerView.setVisibility(View.GONE);
        settingsView.setVisibility(View.GONE);
        eqView.setVisibility(View.GONE);
        themeView.setVisibility(View.GONE);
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
                idx = dx < 0 ? (idx + 1) % pages.length
                             : (idx + pages.length - 1) % pages.length;
                if (pages[idx] != playerView || current() >= 0) show(pages[idx]);
                return true;
            }
        }
        return super.dispatchTouchEvent(e);
    }
    boolean isFav(Uri u) {
        return prefs.getStringSet("favs", new HashSet<>()).contains(u.toString());
    }
    void toggleFav(Uri u) {
        Set<String> set = new HashSet<>(prefs.getStringSet("favs", new HashSet<>()));
        if (set.contains(u.toString())) set.remove(u.toString());
        else set.add(u.toString());
        prefs.edit().putStringSet("favs", set).apply();
        if (favOnly) filter(""); else adapter.notifyDataSetChanged();
    }
    void showSource() {
        try {
            JSONArray a = new JSONArray(prefs.getString("folders", "[]"));
            String[] items = new String[a.length() + 1];
            for (int i = 0; i < a.length(); i++) {
                String fn = Uri.decode(Uri.parse(a.getString(i)).getLastPathSegment());
                if (fn.contains(":")) fn = fn.substring(fn.indexOf(':') + 1);
                items[i] = fn;
            }
            items[a.length()] = "+ " + t(41);
            new AlertDialog.Builder(this).setTitle(t(33)).setItems(items, (d, w) -> {
                if (w == a.length()) startActivityForResult(
                    new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), 10);
                else new AlertDialog.Builder(this).setMessage(items[w])
                    .setPositiveButton(t(46), (d2, w2) -> {
                        a.remove(w);
                        prefs.edit().putString("folders", a.toString()).apply();
                        loadSources();
                    }).setNegativeButton(t(8), null).show();
            }).show();
        } catch (Exception ignored) {}
    }
    void loadSources() {
        allUris.clear(); allNames.clear();
        try {
            JSONArray a = new JSONArray(prefs.getString("folders", "[]"));
            if (a.length() == 0) {
                String old = prefs.getString("folder", null);
                if (old != null) { a.put(old);
                    prefs.edit().putString("folders", a.toString()).apply(); }
            }
            for (int i = 0; i < a.length(); i++)
                loadFolder(Uri.parse(a.getString(i)), false);
        } catch (Exception ignored) {}
        folderText.setText(t(33) + "  •  " + allNames.size() + " " + t(26));
        filter("");
    }
    void showLists() {
        try {
            JSONObject o = new JSONObject(prefs.getString("lists", "{}"));
            ArrayList<String> ks = new ArrayList<>();
            Iterator<String> it = o.keys();
            while (it.hasNext()) ks.add(it.next());
            String[] items = new String[ks.size() + 2];
            items[0] = t(48);
            for (int i = 0; i < ks.size(); i++) items[i + 1] = ks.get(i);
            items[ks.size() + 1] = "+ " + t(45);
            new AlertDialog.Builder(this).setTitle(t(43)).setItems(items, (d, w) -> {
                if (w == 0) { curList = null; favOnly = false; filter(""); }
                else if (w == ks.size() + 1) newList(-1);
                else { curList = ks.get(w - 1); favOnly = false; filter(""); }
            }).show();
        } catch (Exception ignored) {}
    }
    void newList(int idx) {
        EditText e = new EditText(this); e.setHint(t(47));
        new AlertDialog.Builder(this).setTitle(t(45)).setView(e)
            .setPositiveButton("OK", (d, w) -> {
                String n = e.getText().toString().trim();
                if (n.isEmpty()) return;
                try {
                    JSONObject o = new JSONObject(prefs.getString("lists", "{}"));
                    if (!o.has(n)) o.put(n, new JSONArray());
                    prefs.edit().putString("lists", o.toString()).apply();
                    if (idx >= 0) addTo(n, idx);
                } catch (Exception ignored) {}
            }).setNegativeButton(t(8), null).show();
    }
    void longMenu(final int idx) {
        String[] o = {"إضافة إلى قائمة", "إزالة من القائمة فقط", "حذف الملف نهائيًا"};
        new AlertDialog.Builder(this).setTitle(names.get(idx))
            .setItems(o, (d, w) -> {
                if (w == 0) addToList(idx);
                else confirmDelete(idx, w == 2);
            }).show();
    }
    void confirmDelete(final int idx, final boolean file) {
        new AlertDialog.Builder(this)
            .setTitle(file ? "حذف الملف نهائيًا؟" : "إزالة من القائمة؟")
            .setMessage(names.get(idx))
            .setPositiveButton("حذف", (d, w) -> doDelete(idx, file))
            .setNegativeButton("إلغاء", null).show();
    }
    void doDelete(int idx, boolean file) {
        Uri u = uris.get(idx);
        if (file) {
            try {
                if (!DocumentsContract.deleteDocument(getContentResolver(), u)) {
                    Toast.makeText(this, "تعذّر حذف الملف", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (Exception e) {
                Toast.makeText(this, "تعذّر حذف الملف", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        java.util.Set<String> h = new java.util.HashSet<>(
            prefs.getStringSet("hidden", new java.util.HashSet<>()));
        h.add(u.toString());
        prefs.edit().putStringSet("hidden", h).apply();
        for (int i = allUris.size() - 1; i >= 0; i--) {
            if (allUris.get(i).equals(u)) { allUris.remove(i); allNames.remove(i); }
        }
        filter("");
    }
    void addToList(int idx) {
        try {
            JSONObject o = new JSONObject(prefs.getString("lists", "{}"));
            ArrayList<String> ks = new ArrayList<>();
            Iterator<String> it = o.keys();
            while (it.hasNext()) ks.add(it.next());
            String[] items = new String[ks.size() + 1];
            for (int i = 0; i < ks.size(); i++) items[i] = ks.get(i);
            items[ks.size()] = "+ " + t(45);
            new AlertDialog.Builder(this).setTitle(t(44)).setItems(items, (d, w) -> {
                if (w == ks.size()) newList(idx); else addTo(ks.get(w), idx);
            }).show();
        } catch (Exception ignored) {}
    }
    void addTo(String listName, int idx) {
        try {
            JSONObject o = new JSONObject(prefs.getString("lists", "{}"));
            JSONArray a = o.optJSONArray(listName);
            if (a == null) a = new JSONArray();
            JSONObject it = new JSONObject();
            it.put("u", uris.get(idx).toString()); it.put("n", names.get(idx));
            a.put(it); o.put(listName, a);
            prefs.edit().putString("lists", o.toString()).apply();
            Toast.makeText(this, listName, Toast.LENGTH_SHORT).show();
        } catch (Exception ignored) {}
    }
    void show(LinearLayout v) {
        mainView.setVisibility(v == mainView ? View.VISIBLE : View.GONE);
        playerView.setVisibility(v == playerView ? View.VISIBLE : View.GONE);
        settingsView.setVisibility(v == settingsView ? View.VISIBLE : View.GONE);
        eqView.setVisibility(v == eqView ? View.VISIBLE : View.GONE);
        themeView.setVisibility(v == themeView ? View.VISIBLE : View.GONE);
        langView.setVisibility(v == langView ? View.VISIBLE : View.GONE);
        youtubeView.setVisibility(v == youtubeView ? View.VISIBLE : View.GONE);
        libraryView.setVisibility(v == libraryView ? View.VISIBLE : View.GONE);
        if (v == playerView) updatePlayerTools();
    }
    LinearLayout page() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(40, 40, 40, 40);
        root.setBackground(themeBackground());
        root.setLayoutParams(new LinearLayout.LayoutParams(-1, -1));
        return root;
    }
    LinearLayout scrollPage(LinearLayout root) {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackground(themeBackground());
        scroll.setLayoutParams(new LinearLayout.LayoutParams(-1, -1));
        root.setBackground(null);
        root.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        scroll.addView(root);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setLayoutParams(new LinearLayout.LayoutParams(-1, -1));
        wrap.addView(scroll);
        return wrap;
    }
    View spacer() {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1));
        return v;
    }

    String fetch(String url) throws Exception {
        HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
        con.setConnectTimeout(15000);
        con.setReadTimeout(15000);
        con.setRequestProperty("User-Agent", "Sawtiyati/1.0");
        BufferedReader br = new BufferedReader(
            new InputStreamReader(con.getInputStream(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        br.close();
        return sb.toString();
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
        Button go = new Button(this);
        go.setText("▶");
        go.setTextColor(Color.WHITE);
        go.setBackground(rounded(accent(), 40));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(150, 130);
        glp.setMargins(14, 0, 0, 0);
        go.setLayoutParams(glp);
        row.addView(go);
        root.addView(row);
        libStatus = label(t(40), 13);
        libStatus.setAlpha(0.7f);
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
                LinearLayout row = new LinearLayout(MainActivity.this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(10, 24, 10, 24);
                TextView tv = new TextView(MainActivity.this);
                tv.setText(libTitles.get(pos));
                tv.setTextColor(fg());
                tv.setTextSize(textSize(16));
                tv.setMaxLines(2);
                tv.setEllipsize(TextUtils.TruncateAt.END);
                tv.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
                row.addView(tv);
                IconView play = icon("play", 115);
                play.filled = true;
                play.setOnClickListener(v -> openLibraryItem(pos, false));
                row.addView(play);
                IconView dl = icon("download", 115);
                dl.setBackground(rounded(bg(), 36));
                LinearLayout.LayoutParams dlp =
                    new LinearLayout.LayoutParams(115, 115);
                dlp.setMargins(16, 0, 0, 0);
                dl.setLayoutParams(dlp);
                dl.setOnClickListener(v -> openLibraryItem(pos, true));
                row.addView(dl);
                return row;
            }
        };
        list.setAdapter(libAdapter);
        root.addView(list);
        go.setOnClickListener(v -> searchLibrary(query.getText().toString().trim()));
        return root;
    }
    void searchLibrary(String q) {
        if (q.isEmpty()) return;
        libStatus.setText(t(36));
        new Thread(() -> {
            try {
                String url = "https://archive.org/advancedsearch.php?q="
                    + URLEncoder.encode("(" + q + ") AND mediatype:audio", "UTF-8")
                    + "&fl[]=identifier&fl[]=title&rows=40&output=json";
                JSONObject json = new JSONObject(fetch(url));
                JSONArray docs = json.getJSONObject("response").getJSONArray("docs");
                ArrayList<String> titles = new ArrayList<>(), ids = new ArrayList<>();
                for (int i = 0; i < docs.length(); i++) {
                    JSONObject d = docs.getJSONObject(i);
                    ids.add(d.getString("identifier"));
                    titles.add(d.optString("title", d.getString("identifier")));
                }
                runOnUiThread(() -> {
                    libTitles.clear(); libTitles.addAll(titles);
                    libIds.clear(); libIds.addAll(ids);
                    libAdapter.notifyDataSetChanged();
                    libStatus.setText(titles.isEmpty() ? t(37) : t(40));
                });
            } catch (Exception e) {
                runOnUiThread(() -> libStatus.setText(t(37)));
            }
        }).start();
    }
    void openLibraryItem(int pos, boolean download) {
        libStatus.setText(t(38));
        String id = libIds.get(pos);
        String title = libTitles.get(pos);
        new Thread(() -> {
            try {
                JSONObject json = new JSONObject(
                    fetch("https://archive.org/metadata/" + id));
                JSONArray files = json.getJSONArray("files");
                String chosen = null;
                String[] exts = {".mp3", ".m4a", ".ogg", ".opus", ".wav", ".flac"};
                outer:
                for (String ext : exts) {
                    for (int i = 0; i < files.length(); i++) {
                        String name = files.getJSONObject(i).getString("name");
                        if (name.toLowerCase().endsWith(ext)) {
                            chosen = name;
                            break outer;
                        }
                    }
                }
                if (chosen == null) {
                    runOnUiThread(() -> libStatus.setText(t(37)));
                    return;
                }
                String fileUrl = "https://archive.org/download/" + id + "/"
                    + URLEncoder.encode(chosen, "UTF-8").replace("+", "%20");
                final String finalChosen = chosen;
                runOnUiThread(() -> {
                    libStatus.setText(t(40));
                    if (download) {
                        DownloadManager dm = (DownloadManager)
                            getSystemService(DOWNLOAD_SERVICE);
                        DownloadManager.Request req = new DownloadManager.Request(
                            Uri.parse(fileUrl));
                        req.setTitle(title);
                        req.setNotificationVisibility(
                            DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                        req.setDestinationInExternalPublicDir(
                            Environment.DIRECTORY_DOWNLOADS, finalChosen);
                        dm.enqueue(req);
                        Toast.makeText(this, t(39), Toast.LENGTH_SHORT).show();
                    } else {
                        PlaybackService.uris = new ArrayList<>(
                            Collections.singletonList(Uri.parse(fileUrl)));
                        PlaybackService.names = new ArrayList<>(
                            Collections.singletonList(title));
                        PlaybackService.play(this, 0, 0);
                        show(playerView);
                        handler.postDelayed(() -> {
                            initEq();
                            syncFromService();
                        }, 1500);
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> libStatus.setText(t(37)));
            }
        }).start();
    }

    LinearLayout buildYoutube() {
        LinearLayout root = page();
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        IconView backBtn = icon("back", 110);
        backBtn.setOnClickListener(v -> show(mainView));
        row.addView(backBtn);
        EditText query = new EditText(this);
        query.setHint("Radio");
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
            try {
                String url = cc.isEmpty()
                    ? "https://de1.api.radio-browser.info/json/stations/topvote/80"
                    : "https://de1.api.radio-browser.info/json/stations/"
                      + "bycountrycodeexact/" + cc
                      + "?order=votes&reverse=true&hidebroken=true&limit=80";
                JSONArray a = new JSONArray(fetch(url));
                ArrayList<String> n = new ArrayList<>(), u = new ArrayList<>();
                for (int i = 0; i < a.length(); i++) {
                    JSONObject s = a.getJSONObject(i);
                    String stream = s.optString("url_resolved", "");
                    String name = s.optString("name", "").trim();
                    if (!stream.isEmpty() && !name.isEmpty() && !n.contains(name)) {
                        n.add(name); u.add(stream);
                    }
                }
                runOnUiThread(() -> {
                    radioNames.clear(); radioNames.addAll(n);
                    radioUrls.clear(); radioUrls.addAll(u);
                    radioAdapter.notifyDataSetChanged();
                    radioStatus.setText(countryNames[ci] + "  •  " + n.size());
                });
            } catch (Exception e) {
                runOnUiThread(() -> radioStatus.setText(t(37)));
            }
        }).start();
    }
    void playRadio(int pos) {
        PlaybackService.uris = new ArrayList<>();
        PlaybackService.names = new ArrayList<>();
        for (int i = 0; i < radioUrls.size(); i++) {
            PlaybackService.uris.add(Uri.parse(radioUrls.get(i)));
            PlaybackService.names.add(radioNames.get(i));
        }
        PlaybackService.play(this, pos, 0);
        show(playerView);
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
        boolean feature = pm.hasSystemFeature("android.hardware.fm")
            || pm.hasSystemFeature("com.mediatek.fmradio");
        if (found != null) {
            Intent i = pm.getLaunchIntentForPackage(found);
            if (i != null) {
                Toast.makeText(this, "FM: " + found, Toast.LENGTH_LONG).show();
                startActivity(i);
                return;
            }
        }
        String msg = feature
            ? "الهاتف فيه قطعة FM ولكن الشركة ما عطاتش تطبيقا لتشغيلها، أو خاص سماعات سلكية كهوائي."
            : "هاد الهاتف ما فيهش راديو FM مفعّل من الشركة المصنعة، لذلك ما يمكنش التقاط الموجات. الراديو بالإنترنت هو البديل.";
        new AlertDialog.Builder(this)
            .setTitle("FM Tuner")
            .setMessage(msg)
            .setPositiveButton("OK", null)
            .show();
    }

    LinearLayout buildMain() {
        LinearLayout root = page();
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER);
        header.setPadding(30, 46, 30, 46);
        GradientDrawable hd = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{accent(), bg()});
        hd.setCornerRadius(48);
        header.setBackground(hd);
        TextView title = new TextView(this);
        title.setText(t(0));
        title.setTextSize(32);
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
        toolbar.addView(toolItem("radio", "Radio", v -> { show(youtubeView); loadRadio(); }));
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
        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, names) {
            @Override public View getView(int pos, View convert, ViewGroup parent) {
                LinearLayout row = new LinearLayout(MainActivity.this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(10, 32, 10, 32);
                row.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
                View bar = new View(MainActivity.this);
                boolean isCurrent = current() >= 0
                    && current() < PlaybackService.names.size()
                    && names.get(pos).equals(PlaybackService.names.get(current()));
                bar.setBackgroundColor(isCurrent ? accent() : Color.TRANSPARENT);
                bar.setLayoutParams(new LinearLayout.LayoutParams(8, 70));
                row.addView(bar);
                TextView num = new TextView(MainActivity.this);
                num.setText(String.valueOf(pos + 1));
                num.setTextColor(fg()); num.setAlpha(0.55f);
                num.setTextSize(14); num.setGravity(Gravity.CENTER);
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
        miniRow.addView(timeText);
        miniRow.addView(prevBtn); miniRow.addView(playBtn); miniRow.addView(nextBtn);
        mini.addView(miniRow);
        mini.setOnClickListener(v -> { if (current() >= 0) show(playerView); });
        root.addView(mini);

        list.setOnItemClickListener((p, v, pos, id) -> { play(pos, 0); show(playerView); });
        list.setOnItemLongClickListener((p, v, pos, id) -> { longMenu(pos); return true; });
        playBtn.setOnClickListener(v -> toggle());
        nextBtn.setOnClickListener(v -> { PlaybackService.next(this); afterTrackChange(); });
        prevBtn.setOnClickListener(v -> { PlaybackService.prev(this); afterTrackChange(); });
        search.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) { filter(s.toString()); }
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int c, int d) {}
        });
        return root;
    }
    void afterTrackChange() {
        handler.postDelayed(this::syncFromService, 300);
        adapter.notifyDataSetChanged();
    }
    void cycleRepeat() {
        int next = (prefs.getInt("repeat", 0) + 1) % 3;
        prefs.edit().putInt("repeat", next).apply();
        updatePlayerTools();
    }
    void cycleSpeed() {
        float[] speeds = {0.75f, 1f, 1.25f, 1.5f, 2f};
        float cur = prefs.getFloat("speed", 1f); int i = 0;
        for (int j = 0; j < speeds.length; j++) if (speeds[j] == cur) i = j;
        float next = speeds[(i + 1) % speeds.length];
        prefs.edit().putFloat("speed", next).apply();
        PlaybackService.applySpeed(this);
        updatePlayerTools();
    }
    void cycleSleep() {
        int[] sleeps = {0, 15, 30, 60};
        int cur = prefs.getInt("sleep", 0), i = 0;
        for (int j = 0; j < sleeps.length; j++) if (sleeps[j] == cur) i = j;
        int next = sleeps[(i + 1) % sleeps.length];
        prefs.edit().putInt("sleep", next).apply();
        setSleepTimer(next);
        updatePlayerTools();
    }

    SeekBar.OnSeekBarChangeListener seekListener() {
        return new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar sb, int p, boolean u) {
                if (u && player() != null) {
                    String s = fmt(p) + " / " + fmt(player().getDuration());
                    timeText.setText(s);
                    timeText2.setText(s);
                }
            }
            public void onStartTrackingTouch(SeekBar sb) { seeking = true; }
            public void onStopTrackingTouch(SeekBar sb) {
                seeking = false;
                if (player() != null) player().seekTo(sb.getProgress());
            }
        };
    }
    void showTimeInput() {
        if (player() == null || player().getDuration() <= 0) return;
        EditText e = new EditText(this);
        e.setHint("12:30");
        e.setInputType(InputType.TYPE_CLASS_TEXT);
        e.setText(fmt(player().getCurrentPosition()));
        e.setSelection(e.getText().length());
        new AlertDialog.Builder(this)
            .setTitle(fmt(player().getDuration()))
            .setView(e)
            .setPositiveButton("OK", (d, w) -> {
                try {
                    String[] p = e.getText().toString().trim().split(":");
                    int sec = 0;
                    for (String part : p)
                        sec = sec * 60 + Integer.parseInt(part.trim());
                    int ms = Math.max(0, Math.min(sec * 1000,
                        player().getDuration()));
                    player().seekTo(ms);
                } catch (Exception ignored) {}
            })
            .setNegativeButton(t(8), null)
            .show();
    }

    LinearLayout buildPlayer() {
        LinearLayout root = page();
        IconView backBtn = icon("back", 120);
        backBtn.setOnClickListener(v -> show(mainView));
        root.addView(backBtn);
        root.addView(spacer());
        disc = new DiscView();
        disc.setLayoutParams(new LinearLayout.LayoutParams(-1, 820));
        root.addView(disc);
        root.addView(spacer());
        nowText2 = label(t(7), 21);
        nowText2.setTypeface(Typeface.DEFAULT_BOLD);
        marquee(nowText2);
        root.addView(nowText2);
        seekBar2 = new SeekBar(this);
        seekBar2.setOnSeekBarChangeListener(seekListener());
        root.addView(seekBar2);
        timeText2 = label("0:00 / 0:00", 14);
        timeText2.setAlpha(0.7f);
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
        LinearLayout row2 = new LinearLayout(this);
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
        Button back = pillBtn(t(8));
        back.setOnClickListener(v -> show(mainView));
        root.addView(back);
        return scrollPage(root);
    }

    LinearLayout buildThemes() {
        LinearLayout root = page();
        TextView t = label(t(4), 24);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(t);
        int th = previewTheme;
        LinearLayout preview = new LinearLayout(this);
        preview.setOrientation(LinearLayout.VERTICAL);
        preview.setGravity(Gravity.CENTER);
        preview.setPadding(30, 30, 30, 30);
        preview.setBackground(new TextureDrawable(themeTexture[th],
            Color.parseColor(themeBg[th])));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-1, -2);
        plp.setMargins(0, 10, 0, 20);
        preview.setLayoutParams(plp);
        DiscView pd = new DiscView();
        pd.accentOverride = Color.parseColor(themeAccent[th]);
        pd.setLayoutParams(new LinearLayout.LayoutParams(-1, 430));
        preview.addView(pd);
        TextView pt = new TextView(this);
        pt.setText(current() >= 0 && current() < PlaybackService.names.size()
            ? PlaybackService.names.get(current()) : t(0));
        pt.setTextColor(Color.parseColor(themeFg[th]));
        pt.setTextSize(18);
        pt.setTypeface(Typeface.DEFAULT_BOLD);
        pt.setGravity(Gravity.CENTER);
        pt.setPadding(0, 16, 0, 10);
        marquee(pt);
        preview.addView(pt);
        LinearLayout prow = new LinearLayout(this);
        prow.setGravity(Gravity.CENTER);
        IconView pPrev = icon("prev", 110);
        pPrev.colorOverride = Color.parseColor(themeFg[th]);
        IconView pPlay = icon("play", 150);
        pPlay.filled = true;
        pPlay.accentOverride = Color.parseColor(themeAccent[th]);
        IconView pNext = icon("next", 110);
        pNext.colorOverride = Color.parseColor(themeFg[th]);
        prow.addView(pPrev); prow.addView(pPlay); prow.addView(pNext);
        preview.addView(prow);
        root.addView(preview);
        for (int i = 0; i < themeNames[0].length; i++) {
            final int cand = i;
            Button b = new Button(this);
            b.setText(themeName(i)
                + (theme() == i ? "   •" : "")
                + (previewTheme == i ? "   ◉" : ""));
            b.setAllCaps(false);
            b.setTextSize(textSize(17));
            b.setTextColor(Color.parseColor(themeFg[i]));
            b.setBackground(new TextureDrawable(themeTexture[i],
                Color.parseColor(themeBg[i])));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 140);
            lp.setMargins(0, 8, 0, 8);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                previewTheme = cand;
                refreshThemes();
            });
            root.addView(b);
        }
        Button apply = pillBtn(t(32) + ": " + themeName(previewTheme));
        apply.setOnClickListener(v -> {
            prefs.edit().putInt("theme", previewTheme).apply();
            recreate();
        });
        root.addView(apply);
        Button back = pillBtn(t(8));
        back.setOnClickListener(v -> {
            previewTheme = theme();
            show(mainView);
        });
        root.addView(back);
        return scrollPage(root);
    }
    void refreshThemes() {
        FrameLayout frame = (FrameLayout) themeView.getParent();
        if (frame == null) return;
        frame.removeView(themeView);
        themeView = buildThemes();
        frame.addView(themeView);
        show(themeView);
    }

    void initEq() {
        if (player() == null) return;
        try {
            if (eq != null) { eq.release(); eq = null; }
            if (bass != null) { bass.release(); bass = null; }
            int session = player().getAudioSessionId();
            eq = new Equalizer(0, session);
            bass = new BassBoost(0, session);
            boolean on = prefs.getBoolean("eqOn", true);
            eq.setEnabled(on); bass.setEnabled(on);
            bass.setStrength((short) prefs.getInt("bass", 0));
            String saved = prefs.getString("eqLevels", null);
            if (saved != null) {
                String[] parts = saved.split(",");
                for (short i = 0; i < eq.getNumberOfBands() && i < parts.length; i++)
                    eq.setBandLevel(i, Short.parseShort(parts[i]));
            }
        } catch (Exception ignored) {}
    }
    void saveEqLevels() {
        if (eq == null) return;
        StringBuilder sb = new StringBuilder();
        for (short i = 0; i < eq.getNumberOfBands(); i++) {
            if (i > 0) sb.append(",");
            sb.append(eq.getBandLevel(i));
        }
        prefs.edit().putString("eqLevels", sb.toString()).apply();
    }
    LinearLayout buildEq() {
        LinearLayout root = page();
        TextView t = label(t(3), 24);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(t);
        boolean on = prefs.getBoolean("eqOn", true);
        Button onBtn = pillBtn("Equalizer: " + (on ? t(15) : t(16)));
        onBtn.setOnClickListener(v -> {
            boolean n = !prefs.getBoolean("eqOn", true);
            prefs.edit().putBoolean("eqOn", n).apply();
            if (eq != null) eq.setEnabled(n);
            if (bass != null) bass.setEnabled(n);
            refreshEq();
        });
        root.addView(onBtn);
        if (eq == null) {
            root.addView(label(t(31), 16));
        } else {
            root.addView(label(t(27), 17));
            for (short i = 0; i < eq.getNumberOfPresets(); i++) {
                final short p = i;
                Button pb = pillBtn(eq.getPresetName(p));
                pb.setOnClickListener(v -> { eq.usePreset(p); saveEqLevels(); refreshEq(); });
                root.addView(pb);
            }
            root.addView(label(t(28), 17));
            short[] range = eq.getBandLevelRange();
            for (short i = 0; i < eq.getNumberOfBands(); i++) {
                final short band = i;
                int freq = eq.getCenterFreq(band) / 1000;
                String freqText = freq >= 1000 ? (freq / 1000) + "kHz" : freq + "Hz";
                final TextView tv = label(freqText + "   " + (eq.getBandLevel(band) / 100) + " dB", 14);
                root.addView(tv);
                SeekBar sb = new SeekBar(this);
                sb.setMax(range[1] - range[0]);
                sb.setProgress(eq.getBandLevel(band) - range[0]);
                sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                    public void onProgressChanged(SeekBar s, int p, boolean u) {
                        if (u) {
                            short level = (short) (p + range[0]);
                            eq.setBandLevel(band, level);
                            tv.setText(freqText + "   " + (level / 100) + " dB");
                            saveEqLevels();
                        }
                    }
                    public void onStartTrackingTouch(SeekBar s) {}
                    public void onStopTrackingTouch(SeekBar s) {}
                });
                root.addView(sb);
            }
            final TextView bassTv = label(t(29) + "   " + prefs.getInt("bass", 0) / 10 + "%", 15);
            root.addView(bassTv);
            SeekBar bassSb = new SeekBar(this);
            bassSb.setMax(1000);
            bassSb.setProgress(prefs.getInt("bass", 0));
            bassSb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar s, int p, boolean u) {
                    if (u) {
                        prefs.edit().putInt("bass", p).apply();
                        if (bass != null) bass.setStrength((short) p);
                        bassTv.setText(t(29) + "   " + p / 10 + "%");
                    }
                }
                public void onStartTrackingTouch(SeekBar s) {}
                public void onStopTrackingTouch(SeekBar s) {}
            });
            root.addView(bassSb);
            Button reset = pillBtn(t(30));
            reset.setOnClickListener(v -> {
                for (short i = 0; i < eq.getNumberOfBands(); i++) eq.setBandLevel(i, (short) 0);
                prefs.edit().putInt("bass", 0).apply();
                if (bass != null) bass.setStrength((short) 0);
                saveEqLevels(); refreshEq();
            });
            root.addView(reset);
        }
        Button back = pillBtn(t(8));
        back.setOnClickListener(v -> show(current() >= 0 ? playerView : mainView));
        root.addView(back);
        return scrollPage(root);
    }
    void refreshEq() {
        FrameLayout frame = (FrameLayout) eqView.getParent();
        if (frame == null) return;
        frame.removeView(eqView);
        eqView = buildEq();
        frame.addView(eqView);
        show(eqView);
    }

    void settingRow(LinearLayout parent, String title, String value, View.OnClickListener click) {
        Button b = pillBtn(title + ": " + value);
        b.setOnClickListener(click);
        parent.addView(b);
    }
    LinearLayout buildSettings() {
        LinearLayout root = page();
        TextView t = label(t(5), 24);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(t);
        settingRow(root, t(6), langNames[lang()], v -> show(langView));
        settingRow(root, t(4), themeName(theme()), v -> show(themeView));
        settingRow(root, t(9), prefs.getFloat("speed", 1f) + "x", v -> {
            cycleSpeed(); refreshSettings();
        });
        String[] repeats = {t(11), t(12), t(13)};
        settingRow(root, t(10), repeats[prefs.getInt("repeat", 0)], v -> {
            cycleRepeat(); refreshSettings();
        });
        settingRow(root, t(14),
            prefs.getBoolean("autoplay", true) ? t(15) : t(16), v -> {
            prefs.edit().putBoolean("autoplay", !prefs.getBoolean("autoplay", true)).apply();
            refreshSettings();
        });
        int[] skips = {10, 15, 30, 60};
        settingRow(root, t(17), prefs.getInt("skip", 15) + " " + t(18), v -> {
            int cur = prefs.getInt("skip", 15), i = 0;
            for (int j = 0; j < skips.length; j++) if (skips[j] == cur) i = j;
            prefs.edit().putInt("skip", skips[(i + 1) % skips.length]).apply();
            refreshSettings();
        });
        settingRow(root, t(19),
            prefs.getInt("sleep", 0) == 0 ? t(11) : prefs.getInt("sleep", 0) + " " + t(20), v -> {
            cycleSleep(); refreshSettings();
        });
        settingRow(root, t(21),
            prefs.getBoolean("sortAsc", true) ? t(22) : t(23), v -> {
            prefs.edit().putBoolean("sortAsc", !prefs.getBoolean("sortAsc", true)).apply();
            loadSources();
            refreshSettings();
        });
        settingRow(root, t(24),
            prefs.getBoolean("resume", true) ? t(15) : t(16), v -> {
            prefs.edit().putBoolean("resume", !prefs.getBoolean("resume", true)).apply();
            refreshSettings();
        });
        Button back = pillBtn(t(8));
        back.setOnClickListener(v -> show(mainView));
        root.addView(back);
        return scrollPage(root);
    }
    void refreshSettings() {
        FrameLayout frame = (FrameLayout) settingsView.getParent();
        if (frame == null) return;
        frame.removeView(settingsView);
        settingsView = buildSettings();
        frame.addView(settingsView);
        show(settingsView);
    }
    void setSleepTimer(int minutes) {
        if (sleepRunnable != null) handler.removeCallbacks(sleepRunnable);
        if (minutes > 0) {
            sleepRunnable = () -> {
                if (player() != null && player().isPlaying()) {
                    PlaybackService.pause(this);
                    setPlaying(false);
                }
            };
            handler.postDelayed(sleepRunnable, minutes * 60_000L);
        }
    }
    void skip(int dir) {
        if (player() == null || player().getDuration() <= 0) return;
        int target = player().getCurrentPosition() + dir * prefs.getInt("skip", 15) * 1000;
        player().seekTo(Math.max(0, Math.min(target, player().getDuration())));
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 10 && res == RESULT_OK && data != null) {
            Uri tree = data.getData();
            getContentResolver().takePersistableUriPermission(tree,
                Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try {
                JSONArray a = new JSONArray(prefs.getString("folders", "[]"));
                boolean exists = false;
                for (int i = 0; i < a.length(); i++)
                    if (a.getString(i).equals(tree.toString())) exists = true;
                if (!exists) a.put(tree.toString());
                prefs.edit().putString("folders", a.toString()).apply();
            } catch (Exception ignored) {}
            loadSources();
        }
    }
    boolean isAudio(String name, String mime) {
        if (mime != null && mime.startsWith("audio/")) return true;
        String n = name.toLowerCase();
        return n.endsWith(".mp3") || n.endsWith(".m4a") || n.endsWith(".wav")
            || n.endsWith(".ogg") || n.endsWith(".opus") || n.endsWith(".flac")
            || n.endsWith(".aac");
    }
    void loadFolder(Uri tree) { loadFolder(tree, true); }
    void loadFolder(Uri tree, boolean clear) {
        if (clear) { allUris.clear(); allNames.clear(); }
        try {
            ArrayDeque<String> stack = new ArrayDeque<>();
            stack.push(DocumentsContract.getTreeDocumentId(tree));
            while (!stack.isEmpty()) {
                Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, stack.pop());
                Cursor c = getContentResolver().query(children, new String[]{
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_MIME_TYPE}, null, null, null);
                if (c != null) {
                    while (c.moveToNext()) {
                        String docId = c.getString(0), name = c.getString(1), mime = c.getString(2);
                        if (DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) stack.push(docId);
                        else if (name != null && isAudio(name, mime)) {
                            allNames.add(name.replaceAll("\\.[^.]+$", ""));
                            allUris.add(DocumentsContract.buildDocumentUriUsingTree(tree, docId));
                        }
                    }
                    c.close();
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show();
        }
        ArrayList<Integer> idx = new ArrayList<>();
        for (int i = 0; i < allNames.size(); i++) idx.add(i);
        boolean asc = prefs.getBoolean("sortAsc", true);
        Collections.sort(idx, (a, b2) -> asc
            ? allNames.get(a).compareToIgnoreCase(allNames.get(b2))
            : allNames.get(b2).compareToIgnoreCase(allNames.get(a)));
        ArrayList<Uri> su = new ArrayList<>();
        ArrayList<String> sn = new ArrayList<>();
        for (int i : idx) { sn.add(allNames.get(i)); su.add(allUris.get(i)); }
        allNames = sn; allUris = su;
        String fn = Uri.decode(tree.getLastPathSegment());
        if (fn.contains(":")) fn = fn.substring(fn.indexOf(':') + 1);
        if (clear) folderText.setText(fn + "  •  " + allNames.size() + " " + t(26));
        filter("");
        if (current() < 0 && prefs.getBoolean("resume", true)) {
            String lastName = prefs.getString("lastName", null);
            if (lastName != null && names.contains(lastName))
                nowText.setText(t(25) + ": " + lastName);
        }
    }
    void filter(String q) {
        uris.clear(); names.clear();
        if (curList != null) {
            try {
                JSONObject o = new JSONObject(prefs.getString("lists", "{}"));
                JSONArray a = o.optJSONArray(curList);
                if (a != null) for (int i = 0; i < a.length(); i++) {
                    JSONObject it = a.getJSONObject(i);
                    if (it.getString("n").toLowerCase().contains(q.toLowerCase())) {
                        names.add(it.getString("n"));
                        uris.add(Uri.parse(it.getString("u")));
                    }
                }
            } catch (Exception ignored) {}
        } else {
            for (int i = 0; i < allNames.size(); i++)
                if ((!favOnly || isFav(allUris.get(i)))
                        && allNames.get(i).toLowerCase().contains(q.toLowerCase())) {
                    names.add(allNames.get(i));
                    uris.add(allUris.get(i));
                }
        }
        if (curList == null) {
            java.util.Set<String> hid = prefs.getStringSet("hidden", null);
            if (hid != null && !hid.isEmpty()) {
                for (int i = names.size() - 1; i >= 0; i--) {
                    if (hid.contains(uris.get(i).toString())) {
                        names.remove(i);
                        uris.remove(i);
                    }
                }
            }
        }
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    void play(int pos, int startAt) {
        PlaybackService.uris = new ArrayList<>(uris);
        PlaybackService.names = new ArrayList<>(names);
        PlaybackService.play(this, pos, startAt);
        handler.postDelayed(() -> {
            initEq();
            syncFromService();
            adapter.notifyDataSetChanged();
        }, 300);
    }
    void toggle() {
        if (player() == null) {
            if (prefs.getBoolean("resume", true)) {
                String lastName = prefs.getString("lastName", null);
                int pos = lastName == null ? -1 : names.indexOf(lastName);
                if (pos >= 0) { play(pos, prefs.getInt("lastPos", 0)); show(playerView); return; }
            }
            if (!uris.isEmpty()) { play(0, 0); show(playerView); }
            return;
        }
        PlaybackService.toggle(this);
        setPlaying(player().isPlaying());
    }
    void savePosition() {
        if (player() != null && current() >= 0) {
            try {
                prefs.edit().putInt("lastPos", player().getCurrentPosition()).apply();
            } catch (Exception ignored) {}
        }
    }
    void tick() {
        handler.postDelayed(() -> {
            if (player() != null) {
                try {
                    int dur = player().getDuration();
                    if (!seeking && dur > 0) {
                        seekBar.setMax(dur);
                        seekBar2.setMax(dur);
                        seekBar.setProgress(player().getCurrentPosition());
                        seekBar2.setProgress(player().getCurrentPosition());
                    }
                    if (!seeking) {
                        String tt = dur > 0
                            ? fmt(player().getCurrentPosition()) + " / " + fmt(dur)
                            : "Radio";
                        timeText.setText(tt);
                        timeText2.setText(tt);
                    }
                    setPlaying(player().isPlaying());
                    if (current() >= 0 && current() < PlaybackService.names.size()) {
                        String nm = PlaybackService.names.get(current());
                        if (!nm.equals(nowText2.getText().toString())) {
                            nowText.setText(nm);
                            nowText2.setText(nm);
                            adapter.notifyDataSetChanged();
                        }
                    }
                    savePosition();
                } catch (Exception ignored) {}
            }
            tick();
        }, 500);
    }
    @Override protected void onPause() {
        super.onPause();
        savePosition();
    }
    @Override public void onBackPressed() {
        if (playerView.getVisibility() == View.VISIBLE
                || youtubeView.getVisibility() == View.VISIBLE
                || libraryView.getVisibility() == View.VISIBLE
                || settingsView.getVisibility() == View.VISIBLE
                || eqView.getVisibility() == View.VISIBLE
                || themeView.getVisibility() == View.VISIBLE
                || langView.getVisibility() == View.VISIBLE) {
            show(mainView);
        } else {
            super.onBackPressed();
        }
    }
}
