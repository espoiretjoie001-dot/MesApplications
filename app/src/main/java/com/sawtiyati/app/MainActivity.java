package com.sawtiyati.app;
import android.app.Activity;
import android.content.*;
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
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    ArrayList<Uri> allUris = new ArrayList<>(), uris = new ArrayList<>();
    ArrayList<String> allNames = new ArrayList<>(), names = new ArrayList<>();
    ArrayAdapter<String> adapter;
    MediaPlayer player;
    Equalizer eq;
    BassBoost bass;
    Handler handler = new Handler();
    TextView nowText, timeText, folderText, nowText2, timeText2;
    SeekBar seekBar, seekBar2;
    Button playBtn, playBtn2;
    LinearLayout mainView, settingsView, eqView, themeView, playerView;
    CassetteView cassette;
    SharedPreferences prefs;
    int current = -1, playGen = 0;
    boolean seeking = false;
    Runnable sleepRunnable;

    // الخامة: 0 لون، 1 خشب، 2 رخام، 3 جلد، 4 معدن
    String[] themeNames = {"رجالي 🧔","نسائي 🌸","أطفال 🧸","كلاسيكي 📻","طبيعة 🌿",
                           "ليلي 🌙","خشبي 🪵","رخامي 🏛️","جلدي 👜","معدني 🔩"};
    String[] themeBg    = {"#0B1220","#FFF5F8","#FFFBEB","#FAF6EE","#F0F7F0",
                           "#150E24","#8B5A2B","#F4F4F5","#4A2C1A","#9CA3AF"};
    String[] themeCard  = {"#16213A","#FFFFFF","#FFFFFF","#FFFFFF","#FFFFFF",
                           "#241743","#CC5D3A1A","#CCFFFFFF","#CC2E1B0F","#CCD1D5DB"};
    String[] themeFg    = {"#F1F5F9","#831843","#292524","#44403C","#14532D",
                           "#EDE9FE","#FFF7ED","#27272A","#FDE68A","#111827"};
    String[] themeAccent= {"#3B82F6","#EC4899","#F97316","#A16207","#16A34A",
                           "#8B5CF6","#D97706","#78716C","#B45309","#374151"};
    String[] themeIcon  = {"🎧","🌸","🧸","📻","🌿","🌙","🪵","🏛️","👜","🔩"};
    int[] themeTexture  = {0,0,0,0,0,0,1,2,3,4};

    int theme() { return prefs.getInt("theme", 0); }
    int bg() { return Color.parseColor(themeBg[theme()]); }
    int card() { return Color.parseColor(themeCard[theme()]); }
    int fg() { return Color.parseColor(themeFg[theme()]); }
    int accent() { return Color.parseColor(themeAccent[theme()]); }
    boolean child() { return theme() == 2; }
    int textSize(int b) { return child() ? b + 3 : b; }

    // ---------- رسم الخامات ----------
    class TextureDrawable extends Drawable {
        int type, base;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        TextureDrawable(int type, int base) { this.type = type; this.base = base; }
        @Override public void draw(Canvas c) {
            Rect r = getBounds();
            float w = r.width(), h = r.height();
            p.setStyle(Paint.Style.FILL);
            if (type == 4) { // معدن: تدرج
                p.setShader(new LinearGradient(0, 0, w, h,
                    Color.parseColor("#E5E7EB"), Color.parseColor("#6B7280"),
                    Shader.TileMode.CLAMP));
            } else if (type == 1) {
                p.setShader(new LinearGradient(0, 0, 0, h,
                    Color.parseColor("#A06A35"), Color.parseColor("#6F4518"),
                    Shader.TileMode.CLAMP));
            } else {
                p.setShader(null);
                p.setColor(base);
            }
            c.drawRect(r, p);
            p.setShader(null);
            Random rnd = new Random(42);

            if (type == 1) { // خشب: عروق متموجة وألواح
                for (int i = 0; i < 90; i++) {
                    float y = rnd.nextFloat() * h;
                    p.setColor(rnd.nextBoolean()
                        ? Color.parseColor("#55000000") : Color.parseColor("#33FFE0B2"));
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(1 + rnd.nextFloat() * 3);
                    Path path = new Path();
                    path.moveTo(0, y);
                    for (float x = 0; x <= w; x += 40)
                        path.lineTo(x, y + (float) Math.sin(x / 90f + i) * 6);
                    c.drawPath(path, p);
                }
                p.setStyle(Paint.Style.FILL);
                p.setColor(Color.parseColor("#66000000"));
                for (float x = w / 4; x < w; x += w / 4) c.drawRect(x, 0, x + 4, h, p);
                for (int i = 0; i < 7; i++) { // عقد الخشب
                    float x = rnd.nextFloat() * w, y = rnd.nextFloat() * h;
                    for (int k = 4; k > 0; k--) {
                        p.setStyle(Paint.Style.STROKE);
                        p.setColor(Color.parseColor("#66000000"));
                        p.setStrokeWidth(2);
                        c.drawOval(x - k * 9, y - k * 6, x + k * 9, y + k * 6, p);
                    }
                }
            } else if (type == 2) { // رخام: عروق رمادية وذهبية
                for (int i = 0; i < 26; i++) {
                    float x = rnd.nextFloat() * w, y = 0;
                    boolean gold = i % 6 == 0;
                    p.setStyle(Paint.Style.STROKE);
                    p.setColor(gold ? Color.parseColor("#99B45309")
                                    : Color.parseColor("#66808080"));
                    p.setStrokeWidth(gold ? 1.5f : 1 + rnd.nextFloat() * 3);
                    Path path = new Path();
                    path.moveTo(x, y);
                    while (y < h) {
                        x += (rnd.nextFloat() - 0.5f) * 90;
                        y += 40 + rnd.nextFloat() * 70;
                        path.lineTo(x, y);
                    }
                    c.drawPath(path, p);
                }
            } else if (type == 3) { // جلد: حبيبات وخياطة
                p.setStyle(Paint.Style.FILL);
                for (int i = 0; i < 2600; i++) {
                    p.setColor(rnd.nextBoolean()
                        ? Color.parseColor("#33000000") : Color.parseColor("#22FFD9A0"));
                    c.drawCircle(rnd.nextFloat() * w, rnd.nextFloat() * h,
                        1 + rnd.nextFloat() * 3, p);
                }
                p.setStyle(Paint.Style.STROKE);
                p.setColor(Color.parseColor("#CCFDE68A"));
                p.setStrokeWidth(4);
                p.setPathEffect(new DashPathEffect(new float[]{18, 14}, 0));
                c.drawRoundRect(26, 26, w - 26, h - 26, 40, 40, p);
                p.setPathEffect(null);
            } else if (type == 4) { // معدن: خطوط مصقولة وبراغي
                p.setStyle(Paint.Style.FILL);
                for (int i = 0; i < 500; i++) {
                    float x = rnd.nextFloat() * w;
                    p.setColor(rnd.nextBoolean()
                        ? Color.parseColor("#22FFFFFF") : Color.parseColor("#22000000"));
                    c.drawRect(x, 0, x + 1.5f, h, p);
                }
                float[][] screws = {{50,50},{w-50,50},{50,h-50},{w-50,h-50}};
                for (float[] s : screws) {
                    p.setColor(Color.parseColor("#4B5563"));
                    c.drawCircle(s[0], s[1], 20, p);
                    p.setColor(Color.parseColor("#D1D5DB"));
                    c.drawCircle(s[0], s[1], 15, p);
                    p.setColor(Color.parseColor("#374151"));
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(4);
                    c.drawLine(s[0] - 10, s[1], s[0] + 10, s[1], p);
                    p.setStyle(Paint.Style.FILL);
                }
            }
        }
        @Override public void setAlpha(int a) {}
        @Override public void setColorFilter(ColorFilter f) {}
        @Override public int getOpacity() { return PixelFormat.OPAQUE; }
    }
    Drawable themeBackground() {
        return new TextureDrawable(themeTexture[theme()], bg());
    }

    GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius);
        return d;
    }
    Button pillBtn(String t) {
        Button b = new Button(this);
        b.setText(t); b.setAllCaps(false);
        b.setTextColor(Color.WHITE); b.setTextSize(textSize(15));
        b.setBackground(rounded(accent(), 60));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 130);
        lp.setMargins(6, 8, 6, 8);
        b.setLayoutParams(lp);
        return b;
    }
    Button rowBtn(String t) {
        Button b = pillBtn(t);
        b.setLayoutParams(new LinearLayout.LayoutParams(0, 130, 1));
        return b;
    }
    Button iconBtn(String t) {
        Button b = new Button(this);
        b.setText(t); b.setAllCaps(false);
        b.setTextColor(fg()); b.setTextSize(24);
        b.setBackground(rounded(card(), 50));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 150, 1);
        lp.setMargins(6, 6, 6, 6);
        b.setLayoutParams(lp);
        return b;
    }
    Button circleBtn(String t) {
        Button b = new Button(this);
        b.setText(t); b.setAllCaps(false);
        b.setTextColor(Color.WHITE); b.setTextSize(20);
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL); d.setColor(accent());
        b.setBackground(d);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(190, 190);
        lp.setMargins(10, 0, 10, 0);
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
        v.setFocusable(true);
        v.setFocusableInTouchMode(true);
    }
    String fmt(int ms) {
        int s = ms / 1000;
        return String.format(Locale.US, "%d:%02d", s / 60, s % 60);
    }
    void setPlayText(String t) {
        if (playBtn != null) playBtn.setText(t);
        if (playBtn2 != null) playBtn2.setText(t);
    }

    class CassetteView extends View {
        float angle = 0;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        CassetteView() { super(MainActivity.this); }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w = getWidth(), h = getHeight();
            p.setShader(new LinearGradient(0, 0, w, h, accent(),
                Color.parseColor("#111111"), Shader.TileMode.CLAMP));
            c.drawRoundRect(6, 6, w - 6, h - 6, 56, 56, p);
            p.setShader(null);
            p.setColor(Color.parseColor("#F8FAFC"));
            c.drawRoundRect(46, 46, w - 46, h - 150, 40, 40, p);
            p.setColor(accent());
            c.drawRoundRect(46, 46, w - 46, 110, 40, 40, p);
            p.setColor(Color.parseColor("#111827"));
            float wy = h * 0.34f;
            c.drawRoundRect(w * 0.13f, wy, w * 0.87f, wy + h * 0.26f, 70, 70, p);
            drawReel(c, w * 0.32f, wy + h * 0.13f, h * 0.105f);
            drawReel(c, w * 0.68f, wy + h * 0.13f, h * 0.105f);
            p.setColor(Color.parseColor("#78350F"));
            p.setStrokeWidth(12);
            c.drawLine(w * 0.32f, wy + h * 0.13f, w * 0.68f, wy + h * 0.13f, p);
            p.setColor(Color.parseColor("#FFFFFF33"));
            Path path = new Path();
            path.moveTo(w * 0.18f, h - 16);
            path.lineTo(w * 0.30f, h - 140);
            path.lineTo(w * 0.70f, h - 140);
            path.lineTo(w * 0.82f, h - 16);
            path.close();
            c.drawPath(path, p);
            p.setColor(Color.WHITE);
            float[][] screws = {{42,42},{w-42,42},{42,h-42},{w-42,h-42}};
            for (float[] s : screws) c.drawCircle(s[0], s[1], 13, p);
        }
        void drawReel(Canvas c, float cx, float cy, float r) {
            p.setColor(Color.parseColor("#E5E7EB"));
            c.drawCircle(cx, cy, r, p);
            p.setColor(Color.parseColor("#1F2937"));
            for (int i = 0; i < 6; i++) {
                double a = Math.toRadians(angle + i * 60);
                c.drawCircle(cx + (float) Math.cos(a) * r * 0.62f,
                             cy + (float) Math.sin(a) * r * 0.62f, r * 0.20f, p);
            }
            p.setColor(accent());
            c.drawCircle(cx, cy, r * 0.26f, p);
        }
    }
    void animateCassette() {
        handler.postDelayed(() -> {
            if (cassette != null && playerView.getVisibility() == View.VISIBLE
                    && player != null && player.isPlaying()) {
                cassette.angle += 4;
                cassette.invalidate();
            }
            animateCassette();
        }, 50);
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("app", MODE_PRIVATE);
        FrameLayout frame = new FrameLayout(this);
        mainView = buildMain();
        playerView = buildPlayer();
        settingsView = buildSettings();
        eqView = buildEq();
        themeView = buildThemes();
        playerView.setVisibility(View.GONE);
        settingsView.setVisibility(View.GONE);
        eqView.setVisibility(View.GONE);
        themeView.setVisibility(View.GONE);
        frame.addView(mainView); frame.addView(playerView);
        frame.addView(settingsView); frame.addView(eqView); frame.addView(themeView);
        setContentView(frame);
        animateCassette();
        String saved = prefs.getString("folder", null);
        if (saved != null) loadFolder(Uri.parse(saved));
    }
    void show(LinearLayout v) {
        mainView.setVisibility(v == mainView ? View.VISIBLE : View.GONE);
        playerView.setVisibility(v == playerView ? View.VISIBLE : View.GONE);
        settingsView.setVisibility(v == settingsView ? View.VISIBLE : View.GONE);
        eqView.setVisibility(v == eqView ? View.VISIBLE : View.GONE);
        themeView.setVisibility(v == themeView ? View.VISIBLE : View.GONE);
    }
    LinearLayout page() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(36, 36, 36, 36);
        root.setBackground(themeBackground());
        return root;
    }
    LinearLayout scrollPage(LinearLayout root) {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackground(themeBackground());
        root.setBackground(null);
        scroll.addView(root);
        LinearLayout wrap = new LinearLayout(this);
        wrap.addView(scroll);
        return wrap;
    }

    LinearLayout buildMain() {
        LinearLayout root = page();
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = label(themeIcon[theme()] + " صوتياتي", 26);
        title.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
        Button eqBtn = iconBtn("🎚");
        eqBtn.setLayoutParams(new LinearLayout.LayoutParams(130, 130));
        eqBtn.setOnClickListener(v -> { refreshEq(); show(eqView); });
        Button themeBtn = iconBtn("🎨");
        themeBtn.setLayoutParams(new LinearLayout.LayoutParams(130, 130));
        themeBtn.setOnClickListener(v -> show(themeView));
        Button setBtn = iconBtn("⚙");
        setBtn.setLayoutParams(new LinearLayout.LayoutParams(130, 130));
        setBtn.setOnClickListener(v -> show(settingsView));
        top.addView(title); top.addView(eqBtn); top.addView(themeBtn); top.addView(setBtn);
        root.addView(top);

        Button folderBtn = pillBtn("📁  اختيار مجلد الصوتيات");
        folderBtn.setOnClickListener(v ->
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), 10));
        root.addView(folderBtn);

        folderText = label("لم يتم اختيار مجلد بعد", 13);
        folderText.setAlpha(0.75f);
        marquee(folderText);
        root.addView(folderText);

        EditText search = new EditText(this);
        search.setHint("🔍  ابحث داخل المجلد...");
        search.setTextColor(fg()); search.setHintTextColor(Color.GRAY);
        search.setTextSize(textSize(16));
        search.setSingleLine(true);
        search.setBackground(rounded(card(), 50));
        search.setPadding(40, 30, 40, 30);
        root.addView(search);

        ListView list = new ListView(this);
        list.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1));
        list.setDivider(null);
        list.setDividerHeight(14);
        list.setPadding(0, 16, 0, 16);
        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, names) {
            @Override public View getView(int pos, View convert, ViewGroup parent) {
                TextView tv = (TextView) super.getView(pos, convert, parent);
                tv.setText("🎵  " + names.get(pos));
                tv.setTextColor(pos == current ? accent() : fg());
                tv.setTextSize(textSize(16));
                tv.setBackground(rounded(card(), 36));
                tv.setPadding(36, 34, 36, 34);
                marquee(tv);
                return tv;
            }
        };
        list.setAdapter(adapter);
        root.addView(list);

        nowText = label("اختر صوتية للتشغيل", 15);
        marquee(nowText);
        nowText.setOnClickListener(v -> { if (current >= 0) show(playerView); });
        root.addView(nowText);
        seekBar = new SeekBar(this);
        seekBar.setOnSeekBarChangeListener(seekListener());
        root.addView(seekBar);
        timeText = label("0:00 / 0:00", 13);
        root.addView(timeText);

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        Button prevBtn = iconBtn("⏮");
        playBtn = circleBtn("▶");
        Button nextBtn = iconBtn("⏭");
        row.addView(prevBtn); row.addView(playBtn); row.addView(nextBtn);
        root.addView(row);

        list.setOnItemClickListener((p, v, pos, id) -> { play(pos, 0); show(playerView); });
        playBtn.setOnClickListener(v -> toggle());
        nextBtn.setOnClickListener(v -> { if (current + 1 < uris.size()) play(current + 1, 0); });
        prevBtn.setOnClickListener(v -> { if (current > 0) play(current - 1, 0); });
        search.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) { filter(s.toString()); }
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int c, int d) {}
        });
        return root;
    }

    SeekBar.OnSeekBarChangeListener seekListener() {
        return new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar sb, int p, boolean u) {
                if (u && player != null) player.seekTo(p);
            }
            public void onStartTrackingTouch(SeekBar sb) { seeking = true; }
            public void onStopTrackingTouch(SeekBar sb) { seeking = false; }
        };
    }

    LinearLayout buildPlayer() {
        LinearLayout root = page();
        Button backBtn = iconBtn("⬅ القائمة");
        backBtn.setTextSize(16);
        backBtn.setLayoutParams(new LinearLayout.LayoutParams(280, 120));
        backBtn.setOnClickListener(v -> show(mainView));
        root.addView(backBtn);

        cassette = new CassetteView();
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, 620);
        clp.setMargins(0, 30, 0, 30);
        cassette.setLayoutParams(clp);
        root.addView(cassette);

        nowText2 = label("اختر صوتية", 20);
        marquee(nowText2);
        root.addView(nowText2);
        seekBar2 = new SeekBar(this);
        seekBar2.setOnSeekBarChangeListener(seekListener());
        root.addView(seekBar2);
        timeText2 = label("0:00 / 0:00", 14);
        root.addView(timeText2);

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        Button prevBtn = iconBtn("⏮");
        Button backSkip = iconBtn("⏪");
        playBtn2 = circleBtn("▶");
        Button fwdSkip = iconBtn("⏩");
        Button nextBtn = iconBtn("⏭");
        row.addView(prevBtn); row.addView(backSkip); row.addView(playBtn2);
        row.addView(fwdSkip); row.addView(nextBtn);
        root.addView(row);

        LinearLayout row2 = new LinearLayout(this);
        Button eqBtn = rowBtn("🎚 الصوت");
        eqBtn.setOnClickListener(v -> { refreshEq(); show(eqView); });
        Button speedBtn = rowBtn("السرعة " + prefs.getFloat("speed", 1f) + "x");
        speedBtn.setOnClickListener(v -> {
            float[] speeds = {0.75f, 1f, 1.25f, 1.5f, 2f};
            float cur = prefs.getFloat("speed", 1f); int i = 0;
            for (int j = 0; j < speeds.length; j++) if (speeds[j] == cur) i = j;
            float next = speeds[(i + 1) % speeds.length];
            prefs.edit().putFloat("speed", next).apply();
            applySpeed();
            speedBtn.setText("السرعة " + next + "x");
        });
        String[] repeats = {"تكرار: إيقاف", "تكرار: الكل 🔁", "تكرار: واحدة 🔂"};
        Button repeatBtn = rowBtn(repeats[prefs.getInt("repeat", 0)]);
        repeatBtn.setOnClickListener(v -> {
            int next = (prefs.getInt("repeat", 0) + 1) % 3;
            prefs.edit().putInt("repeat", next).apply();
            repeatBtn.setText(repeats[next]);
        });
        row2.addView(eqBtn); row2.addView(speedBtn); row2.addView(repeatBtn);
        root.addView(row2);

        playBtn2.setOnClickListener(v -> toggle());
        nextBtn.setOnClickListener(v -> { if (current + 1 < uris.size()) play(current + 1, 0); });
        prevBtn.setOnClickListener(v -> { if (current > 0) play(current - 1, 0); });
        backSkip.setOnClickListener(v -> skip(-1));
        fwdSkip.setOnClickListener(v -> skip(1));
        return root;
    }

    LinearLayout buildThemes() {
        LinearLayout root = page();
        root.addView(label("🎨 اختر الواجهة", 24));
        for (int i = 0; i < themeNames.length; i++) {
            final int t = i;
            Button b = new Button(this);
            b.setText(themeNames[i] + (theme() == i ? "  ✅ الحالية" : ""));
            b.setAllCaps(false);
            b.setTextSize(textSize(18));
            b.setTextColor(Color.parseColor(themeFg[i]));
            // معاينة الخامة نفسها على الزر
            LayerDrawable layer = new LayerDrawable(new Drawable[]{
                new TextureDrawable(themeTexture[i], Color.parseColor(themeBg[i])),
                rounded(Color.TRANSPARENT, 40)
            });
            b.setBackground(layer);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 170);
            lp.setMargins(0, 12, 0, 12);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                stopPlayer();
                prefs.edit().putInt("theme", t).apply();
                recreate();
            });
            root.addView(b);
        }
        Button back = pillBtn("⬅ رجوع");
        back.setOnClickListener(v -> show(mainView));
        root.addView(back);
        return scrollPage(root);
    }

    void initEq() {
        try {
            if (eq != null) { eq.release(); eq = null; }
            if (bass != null) { bass.release(); bass = null; }
            int session = player.getAudioSessionId();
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
        root.addView(label("🎚 الإيكولايزر", 24));
        boolean on = prefs.getBoolean("eqOn", true);
        Button onBtn = pillBtn("الإيكولايزر: " + (on ? "مفعّل ✅" : "معطّل ❌"));
        onBtn.setOnClickListener(v -> {
            boolean n = !prefs.getBoolean("eqOn", true);
            prefs.edit().putBoolean("eqOn", n).apply();
            if (eq != null) eq.setEnabled(n);
            if (bass != null) bass.setEnabled(n);
            refreshEq();
        });
        root.addView(onBtn);
        if (eq == null) {
            root.addView(label("شغّل صوتية أولًا لتفعيل الإيكولايزر", 16));
        } else {
            root.addView(label("إعدادات جاهزة", 18));
            for (short i = 0; i < eq.getNumberOfPresets(); i++) {
                final short p = i;
                Button pb = pillBtn(eq.getPresetName(p));
                pb.setOnClickListener(v -> { eq.usePreset(p); saveEqLevels(); refreshEq(); });
                root.addView(pb);
            }
            root.addView(label("ضبط يدوي", 18));
            short[] range = eq.getBandLevelRange();
            for (short i = 0; i < eq.getNumberOfBands(); i++) {
                final short band = i;
                int freq = eq.getCenterFreq(band) / 1000;
                String freqText = freq >= 1000 ? (freq / 1000) + "kHz" : freq + "Hz";
                final TextView tv = label(freqText + " : " + (eq.getBandLevel(band) / 100) + "dB", 14);
                root.addView(tv);
                SeekBar sb = new SeekBar(this);
                sb.setMax(range[1] - range[0]);
                sb.setProgress(eq.getBandLevel(band) - range[0]);
                sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                    public void onProgressChanged(SeekBar s, int p, boolean u) {
                        if (u) {
                            short level = (short) (p + range[0]);
                            eq.setBandLevel(band, level);
                            tv.setText(freqText + " : " + (level / 100) + "dB");
                            saveEqLevels();
                        }
                    }
                    public void onStartTrackingTouch(SeekBar s) {}
                    public void onStopTrackingTouch(SeekBar s) {}
                });
                root.addView(sb);
            }
            final TextView bassTv = label("تعزيز الباس 🔊 : " + prefs.getInt("bass", 0) / 10 + "%", 16);
            root.addView(bassTv);
            SeekBar bassSb = new SeekBar(this);
            bassSb.setMax(1000);
            bassSb.setProgress(prefs.getInt("bass", 0));
            bassSb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar s, int p, boolean u) {
                    if (u) {
                        prefs.edit().putInt("bass", p).apply();
                        if (bass != null) bass.setStrength((short) p);
                        bassTv.setText("تعزيز الباس 🔊 : " + p / 10 + "%");
                    }
                }
                public void onStartTrackingTouch(SeekBar s) {}
                public void onStopTrackingTouch(SeekBar s) {}
            });
            root.addView(bassSb);
            Button reset = pillBtn("إعادة تعيين (مسطّح)");
            reset.setOnClickListener(v -> {
                for (short i = 0; i < eq.getNumberOfBands(); i++) eq.setBandLevel(i, (short) 0);
                prefs.edit().putInt("bass", 0).apply();
                if (bass != null) bass.setStrength((short) 0);
                saveEqLevels(); refreshEq();
            });
            root.addView(reset);
        }
        Button back = pillBtn("⬅ رجوع");
        back.setOnClickListener(v -> show(current >= 0 ? playerView : mainView));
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
        root.addView(label("⚙ الإعدادات", 24));
        settingRow(root, "🎨 الواجهة", themeNames[theme()], v -> show(themeView));
        float[] speeds = {0.75f, 1f, 1.25f, 1.5f, 2f};
        settingRow(root, "سرعة التشغيل", prefs.getFloat("speed", 1f) + "x", v -> {
            float cur = prefs.getFloat("speed", 1f); int i = 0;
            for (int j = 0; j < speeds.length; j++) if (speeds[j] == cur) i = j;
            prefs.edit().putFloat("speed", speeds[(i + 1) % speeds.length]).apply();
            applySpeed(); refreshSettings();
        });
        String[] repeats = {"إيقاف", "تكرار الكل 🔁", "تكرار الواحدة 🔂"};
        settingRow(root, "التكرار", repeats[prefs.getInt("repeat", 0)], v -> {
            prefs.edit().putInt("repeat", (prefs.getInt("repeat", 0) + 1) % 3).apply();
            refreshSettings();
        });
        settingRow(root, "تشغيل التالية تلقائيًا",
            prefs.getBoolean("autoplay", true) ? "مفعّل ✅" : "معطّل ❌", v -> {
            prefs.edit().putBoolean("autoplay", !prefs.getBoolean("autoplay", true)).apply();
            refreshSettings();
        });
        int[] skips = {10, 15, 30, 60};
        settingRow(root, "مدة التقديم والترجيع", prefs.getInt("skip", 15) + " ثانية", v -> {
            int cur = prefs.getInt("skip", 15), i = 0;
            for (int j = 0; j < skips.length; j++) if (skips[j] == cur) i = j;
            prefs.edit().putInt("skip", skips[(i + 1) % skips.length]).apply();
            refreshSettings();
        });
        int[] sleeps = {0, 15, 30, 60};
        settingRow(root, "مؤقّت النوم",
            prefs.getInt("sleep", 0) == 0 ? "إيقاف" : prefs.getInt("sleep", 0) + " دقيقة", v -> {
            int cur = prefs.getInt("sleep", 0), i = 0;
            for (int j = 0; j < sleeps.length; j++) if (sleeps[j] == cur) i = j;
            int next = sleeps[(i + 1) % sleeps.length];
            prefs.edit().putInt("sleep", next).apply();
            setSleepTimer(next); refreshSettings();
        });
        settingRow(root, "ترتيب القائمة",
            prefs.getBoolean("sortAsc", true) ? "أ إلى ي" : "ي إلى أ", v -> {
            prefs.edit().putBoolean("sortAsc", !prefs.getBoolean("sortAsc", true)).apply();
            String saved = prefs.getString("folder", null);
            if (saved != null) loadFolder(Uri.parse(saved));
            refreshSettings();
        });
        settingRow(root, "استئناف آخر موضع",
            prefs.getBoolean("resume", true) ? "مفعّل ✅" : "معطّل ❌", v -> {
            prefs.edit().putBoolean("resume", !prefs.getBoolean("resume", true)).apply();
            refreshSettings();
        });
        Button back = pillBtn("⬅ رجوع");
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
                if (player != null && player.isPlaying()) {
                    player.pause(); setPlayText("▶");
                }
            };
            handler.postDelayed(sleepRunnable, minutes * 60_000L);
            Toast.makeText(this, "سيتوقف التشغيل بعد " + minutes + " دقيقة", Toast.LENGTH_SHORT).show();
        }
    }
    void applySpeed() {
        if (player != null && Build.VERSION.SDK_INT >= 23) {
            try {
                player.setPlaybackParams(new PlaybackParams()
                    .setSpeed(prefs.getFloat("speed", 1f)));
            } catch (Exception ignored) {}
        }
    }
    void skip(int dir) {
        if (player == null) return;
        int target = player.getCurrentPosition() + dir * prefs.getInt("skip", 15) * 1000;
        player.seekTo(Math.max(0, Math.min(target, player.getDuration())));
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 10 && res == RESULT_OK && data != null) {
            Uri tree = data.getData();
            getContentResolver().takePersistableUriPermission(tree,
                Intent.FLAG_GRANT_READ_URI_PERMISSION);
            prefs.edit().putString("folder", tree.toString()).apply();
            loadFolder(tree);
        }
    }
    boolean isAudio(String name, String mime) {
        if (mime != null && mime.startsWith("audio/")) return true;
        String n = name.toLowerCase();
        return n.endsWith(".mp3") || n.endsWith(".m4a") || n.endsWith(".wav")
            || n.endsWith(".ogg") || n.endsWith(".opus") || n.endsWith(".flac")
            || n.endsWith(".aac");
    }
    void loadFolder(Uri tree) {
        allUris.clear(); allNames.clear();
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
            Toast.makeText(this, "تعذر قراءة المجلد", Toast.LENGTH_SHORT).show();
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
        folderText.setText("المجلد: " + fn + "  •  " + allNames.size() + " صوتية");
        filter("");
        if (prefs.getBoolean("resume", true)) {
            String lastName = prefs.getString("lastName", null);
            if (lastName != null && names.contains(lastName))
                nowText.setText("آخر استماع: " + lastName);
        }
    }
    void filter(String q) {
        uris.clear(); names.clear();
        for (int i = 0; i < allNames.size(); i++)
            if (allNames.get(i).toLowerCase().contains(q.toLowerCase())) {
                names.add(allNames.get(i));
                uris.add(allUris.get(i));
            }
        adapter.notifyDataSetChanged();
    }

    void stopPlayer() {
        playGen++;
        if (eq != null) { try { eq.release(); } catch (Exception ignored) {} eq = null; }
        if (bass != null) { try { bass.release(); } catch (Exception ignored) {} bass = null; }
        if (player != null) {
            try { if (player.isPlaying()) player.stop(); } catch (Exception ignored) {}
            try { player.reset(); } catch (Exception ignored) {}
            player.release();
            player = null;
        }
    }
    void play(int pos, int startAt) {
        stopPlayer();
        final int gen = playGen;
        try {
            current = pos;
            player = new MediaPlayer();
            player.setDataSource(this, uris.get(pos));
            player.prepare();
            initEq();
            if (startAt > 0) player.seekTo(startAt);
            player.setOnCompletionListener(mp -> { if (gen == playGen) onFinished(); });
            player.start();
            applySpeed();
            nowText.setText(names.get(pos));
            nowText2.setText(names.get(pos));
            setPlayText("⏸");
            seekBar.setMax(player.getDuration());
            seekBar2.setMax(player.getDuration());
            prefs.edit().putString("lastName", names.get(pos)).apply();
            adapter.notifyDataSetChanged();
            tick(gen);
        } catch (Exception e) {
            Toast.makeText(this, "تعذر التشغيل", Toast.LENGTH_SHORT).show();
        }
    }
    void onFinished() {
        int repeat = prefs.getInt("repeat", 0);
        if (repeat == 2) { play(current, 0); return; }
        if (!prefs.getBoolean("autoplay", true) && repeat == 0) {
            setPlayText("▶"); return;
        }
        if (current + 1 < uris.size()) play(current + 1, 0);
        else if (repeat == 1 && !uris.isEmpty()) play(0, 0);
        else setPlayText("▶");
    }
    void toggle() {
        if (player == null) {
            if (prefs.getBoolean("resume", true)) {
                String lastName = prefs.getString("lastName", null);
                int pos = lastName == null ? -1 : names.indexOf(lastName);
                if (pos >= 0) { play(pos, prefs.getInt("lastPos", 0)); return; }
            }
            if (!uris.isEmpty()) play(0, 0);
            return;
        }
        if (player.isPlaying()) {
            player.pause();
            setPlayText("▶");
            savePosition();
        } else {
            player.start();
            applySpeed();
            setPlayText("⏸");
            tick(playGen);
        }
    }
    void savePosition() {
        if (player != null && current >= 0) {
            try {
                prefs.edit().putInt("lastPos", player.getCurrentPosition()).apply();
            } catch (Exception ignored) {}
        }
    }
    void tick(final int gen) {
        handler.postDelayed(() -> {
            if (gen != playGen || player == null) return;
            try {
                if (!seeking) {
                    seekBar.setProgress(player.getCurrentPosition());
                    seekBar2.setProgress(player.getCurrentPosition());
                }
                String t = fmt(player.getCurrentPosition()) + " / " + fmt(player.getDuration());
                timeText.setText(t);
                timeText2.setText(t);
                savePosition();
                if (player.isPlaying()) tick(gen);
            } catch (Exception ignored) {}
        }, 500);
    }
    @Override protected void onPause() {
        super.onPause();
        savePosition();
    }
    @Override protected void onDestroy() {
        stopPlayer();
        super.onDestroy();
    }
    @Override public void onBackPressed() {
        if (playerView.getVisibility() == View.VISIBLE
                || settingsView.getVisibility() == View.VISIBLE
                || eqView.getVisibility() == View.VISIBLE
                || themeView.getVisibility() == View.VISIBLE) {
            show(mainView);
        } else {
            super.onBackPressed();
        }
    }
}
