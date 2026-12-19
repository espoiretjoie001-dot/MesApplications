package com.sawtiyati.app;
import android.app.Activity;
import android.content.*;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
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
    TextView nowText, timeText, folderText;
    SeekBar seekBar;
    Button playBtn;
    LinearLayout mainView, settingsView, eqView, themeView;
    SharedPreferences prefs;
    int current = -1;
    boolean seeking = false;
    Runnable sleepRunnable;

    // الواجهات: الاسم، الخلفية، النص، اللون الرئيسي، رمز العنوان
    String[] themeNames = {"رجالي 🧔", "نسائي 🌸", "أطفال 🧸", "كلاسيكي 📻", "طبيعة 🌿", "ليلي 🌙"};
    String[] themeBg    = {"#0F172A", "#FFF0F5", "#FFF9DB", "#F5EFE0", "#E8F5E9", "#1A102E"};
    String[] themeFg    = {"#FFFFFF", "#7A1F3D", "#333333", "#3E2723", "#1B4332", "#EDE7FF"};
    String[] themeAccent= {"#2563EB", "#EC4899", "#FF922B", "#8D6E63", "#2E7D32", "#7C3AED"};
    String[] themeIcon  = {"🎧", "🌸", "🧸", "📻", "🌿", "🌙"};

    int theme() { return prefs.getInt("theme", 0); }
    int bg() { return Color.parseColor(themeBg[theme()]); }
    int fg() { return Color.parseColor(themeFg[theme()]); }
    int accent() { return Color.parseColor(themeAccent[theme()]); }
    boolean child() { return theme() == 2; }
    int textSize(int base) { return child() ? base + 4 : base; }

    Button styleBtn(Button b) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(accent());
        d.setCornerRadius(child() ? 60 : 30);
        b.setBackground(d);
        b.setTextColor(Color.WHITE);
        b.setTextSize(textSize(15));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(6, 6, 6, 6);
        b.setLayoutParams(lp);
        return b;
    }
    Button btn(String t) {
        Button b = styleBtn(new Button(this));
        b.setText(t);
        b.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
        return b;
    }
    Button fullBtn(String t) {
        Button b = styleBtn(new Button(this));
        b.setText(t);
        return b;
    }
    TextView label(String t, int size) {
        TextView v = new TextView(this);
        v.setText(t); v.setTextSize(textSize(size)); v.setTextColor(fg());
        v.setGravity(Gravity.CENTER);
        v.setPadding(0, 8, 0, 8);
        return v;
    }
    String fmt(int ms) {
        int s = ms / 1000;
        return String.format(Locale.US, "%d:%02d", s / 60, s % 60);
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("app", MODE_PRIVATE);
        FrameLayout frame = new FrameLayout(this);
        mainView = buildMain();
        settingsView = buildSettings();
        eqView = buildEq();
        themeView = buildThemes();
        settingsView.setVisibility(View.GONE);
        eqView.setVisibility(View.GONE);
        themeView.setVisibility(View.GONE);
        frame.addView(mainView); frame.addView(settingsView);
        frame.addView(eqView); frame.addView(themeView);
        setContentView(frame);
        String saved = prefs.getString("folder", null);
        if (saved != null) loadFolder(Uri.parse(saved));
    }

    void show(LinearLayout v) {
        mainView.setVisibility(v == mainView ? View.VISIBLE : View.GONE);
        settingsView.setVisibility(v == settingsView ? View.VISIBLE : View.GONE);
        eqView.setVisibility(v == eqView ? View.VISIBLE : View.GONE);
        themeView.setVisibility(v == themeView ? View.VISIBLE : View.GONE);
    }

    LinearLayout page() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(30, 30, 30, 30);
        root.setBackgroundColor(bg());
        return root;
    }
    LinearLayout scrollPage(LinearLayout root) {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(bg());
        scroll.addView(root);
        LinearLayout wrap = new LinearLayout(this);
        wrap.addView(scroll);
        return wrap;
    }

    LinearLayout buildMain() {
        LinearLayout root = page();

        LinearLayout top = new LinearLayout(this);
        TextView title = label(themeIcon[theme()] + " صوتياتي", 24);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
        Button eqBtn = btn("🎚️"); eqBtn.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
        eqBtn.setOnClickListener(v -> { refreshEq(); show(eqView); });
        Button themeBtn = btn("🎨"); themeBtn.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
        themeBtn.setOnClickListener(v -> show(themeView));
        Button setBtn = btn("⚙️"); setBtn.setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
        setBtn.setOnClickListener(v -> show(settingsView));
        top.addView(title); top.addView(eqBtn); top.addView(themeBtn); top.addView(setBtn);
        root.addView(top);

        Button folderBtn = fullBtn("📁 اختيار مجلد الصوتيات");
        folderBtn.setOnClickListener(v ->
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), 10));
        root.addView(folderBtn);

        folderText = label("لم يتم اختيار مجلد بعد", 14);
        root.addView(folderText);

        EditText search = new EditText(this);
        search.setHint("ابحث داخل المجلد...");
        search.setTextColor(fg()); search.setHintTextColor(Color.GRAY);
        search.setTextSize(textSize(16));
        root.addView(search);

        ListView list = new ListView(this);
        list.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1));
        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, names) {
            @Override public View getView(int pos, View convert, ViewGroup parent) {
                TextView tv = (TextView) super.getView(pos, convert, parent);
                tv.setTextColor(fg());
                tv.setTextSize(textSize(16));
                tv.setPadding(20, child() ? 30 : 20, 20, child() ? 30 : 20);
                return tv;
            }
        };
        list.setAdapter(adapter);
        root.addView(list);

        nowText = label("اختر صوتية للتشغيل", 16);
        root.addView(nowText);
        seekBar = new SeekBar(this);
        root.addView(seekBar);
        timeText = label("0:00 / 0:00", 14);
        root.addView(timeText);

        LinearLayout row = new LinearLayout(this);
        Button prevBtn = btn("⏮ السابق");
        playBtn = btn("▶ تشغيل");
        Button nextBtn = btn("التالي ⏭");
        row.addView(prevBtn); row.addView(playBtn); row.addView(nextBtn);
        root.addView(row);

        LinearLayout row2 = new LinearLayout(this);
        Button backBtn = btn("⏪ ترجيع");
        Button fwdBtn = btn("تقديم ⏩");
        row2.addView(backBtn); row2.addView(fwdBtn);
        root.addView(row2);

        list.setOnItemClickListener((p, v, pos, id) -> play(pos, 0));
        playBtn.setOnClickListener(v -> toggle());
        nextBtn.setOnClickListener(v -> { if (current + 1 < uris.size()) play(current + 1, 0); });
        prevBtn.setOnClickListener(v -> { if (current > 0) play(current - 1, 0); });
        backBtn.setOnClickListener(v -> skip(-1));
        fwdBtn.setOnClickListener(v -> skip(1));
        search.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) { filter(s.toString()); }
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int c, int d) {}
        });
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar sb, int p, boolean u) {
                if (u && player != null) player.seekTo(p);
            }
            public void onStartTrackingTouch(SeekBar sb) { seeking = true; }
            public void onStopTrackingTouch(SeekBar sb) { seeking = false; }
        });
        return root;
    }

    // ---------- الواجهات ----------
    LinearLayout buildThemes() {
        LinearLayout root = page();
        root.addView(label("🎨 اختر الواجهة", 24));
        for (int i = 0; i < themeNames.length; i++) {
            final int t = i;
            Button b = new Button(this);
            b.setText(themeNames[i] + (theme() == i ? "  ✅ الحالية" : ""));
            b.setTextSize(textSize(18));
            b.setTextColor(Color.parseColor(themeFg[i]));
            GradientDrawable d = new GradientDrawable();
            d.setColor(Color.parseColor(themeBg[i]));
            d.setCornerRadius(40);
            d.setStroke(6, Color.parseColor(themeAccent[i]));
            b.setBackground(d);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 160);
            lp.setMargins(0, 12, 0, 12);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                prefs.edit().putInt("theme", t).apply();
                recreate();
            });
            root.addView(b);
        }
        Button back = fullBtn("⬅ رجوع");
        back.setOnClickListener(v -> show(mainView));
        root.addView(back);
        return scrollPage(root);
    }

    // ---------- الإيكولايزر ----------
    void initEq() {
        try {
            if (eq != null) eq.release();
            if (bass != null) bass.release();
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
        root.addView(label("🎚️ الإيكولايزر", 24));
        boolean on = prefs.getBoolean("eqOn", true);
        Button onBtn = fullBtn("الإيكولايزر: " + (on ? "مفعّل ✅" : "معطّل ❌"));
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
                Button pb = fullBtn(eq.getPresetName(p));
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

            Button reset = fullBtn("إعادة تعيين (مسطّح)");
            reset.setOnClickListener(v -> {
                for (short i = 0; i < eq.getNumberOfBands(); i++) eq.setBandLevel(i, (short) 0);
                prefs.edit().putInt("bass", 0).apply();
                if (bass != null) bass.setStrength((short) 0);
                saveEqLevels(); refreshEq();
            });
            root.addView(reset);
        }
        Button back = fullBtn("⬅ رجوع");
        back.setOnClickListener(v -> show(mainView));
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

    // ---------- الإعدادات ----------
    void settingRow(LinearLayout parent, String title, String value, View.OnClickListener click) {
        Button b = fullBtn(title + ": " + value);
        b.setOnClickListener(click);
        parent.addView(b);
    }
    LinearLayout buildSettings() {
        LinearLayout root = page();
        root.addView(label("⚙️ الإعدادات", 24));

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

        Button back = fullBtn("⬅ رجوع");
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
                    player.pause(); playBtn.setText("▶ تشغيل");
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

    // ---------- المجلد والتشغيل ----------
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
                            allNames.add(name);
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
        folderText.setText("المجلد: " + Uri.decode(tree.getLastPathSegment())
            + "  •  " + allNames.size() + " صوتية");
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
    void play(int pos, int startAt) {
        try {
            if (player != null) player.release();
            current = pos;
            player = new MediaPlayer();
            player.setDataSource(this, uris.get(pos));
            player.prepare();
            initEq();
            if (startAt > 0) player.seekTo(startAt);
            player.setOnCompletionListener(mp -> onFinished());
            player.start();
            applySpeed();
            nowText.setText(names.get(pos));
            playBtn.setText("⏸ إيقاف");
            seekBar.setMax(player.getDuration());
            prefs.edit().putString("lastName", names.get(pos)).apply();
            tick();
        } catch (Exception e) {
            Toast.makeText(this, "تعذر التشغيل", Toast.LENGTH_SHORT).show();
        }
    }
    void onFinished() {
        int repeat = prefs.getInt("repeat", 0);
        if (repeat == 2) { play(current, 0); return; }
        if (!prefs.getBoolean("autoplay", true) && repeat == 0) {
            playBtn.setText("▶ تشغيل"); return;
        }
        if (current + 1 < uris.size()) play(current + 1, 0);
        else if (repeat == 1 && !uris.isEmpty()) play(0, 0);
        else playBtn.setText("▶ تشغيل");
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
            playBtn.setText("▶ تشغيل");
            savePosition();
        } else {
            player.start();
            applySpeed();
            playBtn.setText("⏸ إيقاف");
            tick();
        }
    }
    void savePosition() {
        if (player != null && current >= 0)
            prefs.edit().putInt("lastPos", player.getCurrentPosition()).apply();
    }
    void tick() {
        handler.postDelayed(() -> {
            if (player != null) {
                if (!seeking) seekBar.setProgress(player.getCurrentPosition());
                timeText.setText(fmt(player.getCurrentPosition()) + " / " + fmt(player.getDuration()));
                savePosition();
                if (player.isPlaying()) tick();
            }
        }, 500);
    }
    @Override protected void onPause() {
        super.onPause();
        savePosition();
    }
}
