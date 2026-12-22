package com.sawtiyati.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.DocumentsContract;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    String lang = "ar";
    String page = "home";
    String fromPage = "folder";
    String country = "MA";
    String currentLogo = "";
    String currentTitle = "";

    ArrayList<String> names = new ArrayList<>();
    ArrayList<String> urls = new ArrayList<>();
    ArrayList<String> logos = new ArrayList<>();

    MediaPlayer player;
    boolean preparing = false;
    boolean playing = false;
    Handler handler = new Handler(Looper.getMainLooper());
    HashMap<String, Bitmap> logoCache = new HashMap<>();

    LinearLayout root;
    TextView titleView;
    ImageView disc;
    Button playBtn;
    float angle = 0;

    String t(String ar, String en, String fr) {
        if (lang.equals("en")) return en;
        if (lang.equals("fr")) return fr;
        return ar;
    }

    String countryName(String cc) {
        return new Locale("", cc).getDisplayCountry(new Locale(lang));
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        lang = getSharedPreferences("app", MODE_PRIVATE)
            .getString("lang", "ar");
        showHome();
        handler.postDelayed(this::spin, 50);
    }

    void spin() {
        if (playing && disc != null) {
            angle = (angle + 1.5f) % 360;
            disc.setRotation(angle);
        }
        handler.postDelayed(this::spin, 50);
    }

    LinearLayout base(String title) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#121212"));
        root.setPadding(40, 50, 40, 40);

        titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(Color.WHITE);
        titleView.setTextSize(24);
        titleView.setGravity(Gravity.CENTER);
        root.addView(titleView);

        ScrollView sv = new ScrollView(this);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        sv.addView(box);
        root.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        return box;
    }

    Button btn(LinearLayout box, String text, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setOnClickListener(click);
        box.addView(b);
        return b;
    }

    TextView label(LinearLayout box, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.LTGRAY);
        tv.setGravity(Gravity.CENTER);
        box.addView(tv);
        return tv;
    }

    void showHome() {
        page = "home";
        LinearLayout box = base(t("الموسيقى", "Music", "Musique"));
        btn(box, t("المجلد", "Folder", "Dossier"), v -> pickFolder());
        btn(box, t("الراديو", "Radio", "Radio"), v -> showRadio());
        btn(box, t("راديو FM", "FM Radio", "Radio FM"), v -> showFm());
        btn(box, t("المكتبة الحرة", "Free Library", "Bibliothèque libre"),
            v -> showFree());
        label(box, t("اللغة", "Language", "Langue"));
        btn(box, "العربية", v -> setLang("ar"));
        btn(box, "English", v -> setLang("en"));
        btn(box, "Français", v -> setLang("fr"));
    }

    void setLang(String l) {
        lang = l;
        getSharedPreferences("app", MODE_PRIVATE)
            .edit().putString("lang", l).apply();
        showHome();
    }

    // ---------- المجلد ----------
    void pickFolder() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
        startActivityForResult(i, 1);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 1 && res == RESULT_OK && data != null) {
            Uri tree = data.getData();
            getContentResolver().takePersistableUriPermission(tree,
                Intent.FLAG_GRANT_READ_URI_PERMISSION);
            names.clear(); urls.clear(); logos.clear();
            scanFolder(tree, DocumentsContract.getTreeDocumentId(tree), 0);
            fromPage = "folder";
            showList(t("المجلد", "Folder", "Dossier"));
        }
    }

    void scanFolder(Uri tree, String docId, int depth) {
        if (depth > 3 || names.size() >= 300) return;
        Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, docId);
        try (android.database.Cursor c = getContentResolver().query(children,
                new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_MIME_TYPE},
                null, null, null)) {
            if (c == null) return;
            while (c.moveToNext()) {
                String id = c.getString(0);
                String name = c.getString(1);
                String mime = c.getString(2);
                if (DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) {
                    scanFolder(tree, id, depth + 1);
                } else if (mime != null && mime.startsWith("audio")) {
                    names.add(name);
                    urls.add(DocumentsContract
                        .buildDocumentUriUsingTree(tree, id).toString());
                    logos.add("");
                }
            }
        } catch (Exception ignored) {}
    }

    // ---------- الراديو ----------
    void showRadio() {
        page = "radio";
        LinearLayout box = base(t("الراديو", "Radio", "Radio"));
        String[] codes = {"MA", "DZ", "TN", "EG", "LB", "SA", "AE",
            "FR", "ES", "GB", "US", "DE", "IT", "TR"};
        label(box, t("اختر البلد", "Choose country", "Choisir le pays"));
        for (String cc : codes) {
            btn(box, countryName(cc), v -> loadRadio(cc));
        }
        btn(box, t("رجوع", "Back", "Retour"), v -> showHome());
    }

    void loadRadio(String cc) {
        country = cc;
        LinearLayout box = base(countryName(cc));
        label(box, t("جار التحميل", "Loading", "Chargement"));
        new Thread(() -> {
            List<Sources.Item> items = Sources.radio(cc);
            runOnUiThread(() -> {
                names.clear(); urls.clear(); logos.clear();
                for (Sources.Item it : items) {
                    names.add(it.title);
                    urls.add(it.url);
                    logos.add(it.logo);
                }
                fromPage = "radio";
                showList(countryName(cc) + " • " + names.size() + " "
                    + t("محطة", "stations", "stations"));
            });
        }).start();
    }

    // ---------- FM ----------
    void showFm() {
        page = "fm";
        names.clear(); urls.clear(); logos.clear();
        String[][] fm = {
            {"إذاعة محمد السادس للقرآن الكريم", "98.3"},
            {"الإذاعة الوطنية", "97.6"},
            {"راديو دوزيم", "104.0"},
            {"هيت راديو", "100.3"},
            {"راديو مارس", "91.2"},
            {"أصوات", "95.1"},
            {"ميد راديو", "99.9"},
            {"راديو بلوس", "96.7"}
        };
        for (String[] s : fm) {
            names.add(s[0] + "  FM " + s[1]);
            urls.add("");
            logos.add("");
        }
        fromPage = "fm";
        showList(t("راديو FM", "FM Radio", "Radio FM") + " • "
            + t("طنجة", "Tangier", "Tanger"));
    }

    // ---------- المكتبة الحرة ----------
    void showFree() {
        page = "free";
        LinearLayout box = base(
            t("المكتبة الحرة", "Free Library", "Bibliothèque libre"));
        EditText input = new EditText(this);
        input.setHint(t("ابحث", "Search", "Rechercher"));
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        box.addView(input);
        btn(box, t("بحث", "Search", "Rechercher"), v -> {
            String q = input.getText().toString().trim();
            if (!q.isEmpty()) searchFree(q);
        });
        btn(box, t("رجوع", "Back", "Retour"), v -> showHome());
    }

    void searchFree(String q) {
        LinearLayout box = base(q);
        label(box, t("جار البحث", "Searching", "Recherche"));
        new Thread(() -> {
            List<Sources.Item> items = Sources.freeLibrary(q);
            runOnUiThread(() -> {
                names.clear(); urls.clear(); logos.clear();
                for (Sources.Item it : items) {
                    String line = it.title;
                    if (!it.sub.isEmpty()) line += "\n" + it.sub;
                    line += " • " + it.source;
                    names.add(line);
                    urls.add(it.url);
                    logos.add(it.logo);
                }
                fromPage = "free";
                showList(q + " • " + names.size());
            });
        }).start();
    }

    // ---------- القائمة ----------
    void showList(String title) {
        page = "list";
        LinearLayout box = base(title);
        if (names.isEmpty())
            label(box, t("لا توجد نتائج", "No results", "Aucun résultat"));
        for (int i = 0; i < names.size(); i++) {
            final int index = i;
            Button b = btn(box, names.get(i), v -> {
                if (urls.get(index).isEmpty()) {
                    Toast.makeText(this,
                        t("هذه محطة FM، شغلها من راديو الهاتف",
                          "FM station, use the phone radio",
                          "Station FM, utilisez la radio du téléphone"),
                        Toast.LENGTH_LONG).show();
                    return;
                }
                currentTitle = names.get(index);
                currentLogo = logos.get(index);
                play(urls.get(index));
                showPlayer();
            });
            b.setSingleLine(false);
            b.setEllipsize(TextUtils.TruncateAt.END);
            b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        }
        if (fromPage.equals("radio"))
            label(box, "Radio data by Online Radios");
        btn(box, t("رجوع", "Back", "Retour"), v -> backFromList());
    }

    void backFromList() {
        if (fromPage.equals("radio")) showRadio();
        else if (fromPage.equals("free")) showFree();
        else showHome();
    }

    // ---------- المشغل ----------
    void showPlayer() {
        page = "player";
        LinearLayout box = base(currentTitle);
        disc = new ImageView(this);
        int size = (int) (260 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        lp.topMargin = 60;
        lp.bottomMargin = 60;
        box.addView(disc, lp);
        if (fromPage.equals("radio") || fromPage.equals("free")) {
            loadDiscLogo(currentLogo);
        } else {
            disc.setImageResource(android.R.drawable.ic_media_play);
        }
        playBtn = btn(box, playing || preparing ? "⏸" : "▶", v -> toggle());
        btn(box, t("رجوع", "Back", "Retour"), v -> backFromPlayer());
    }

    void backFromPlayer() {
        disc = null;
        if (fromPage.equals("radio")) loadRadio(country);
        else if (fromPage.equals("fm")) showFm();
        else if (fromPage.equals("free")) showFree();
        else showList(t("المجلد", "Folder", "Dossier"));
    }

    void loadDiscLogo(String url) {
        if (url == null || url.isEmpty()) {
            disc.setImageResource(android.R.drawable.ic_dialog_dialer);
            return;
        }
        Bitmap cached = logoCache.get(url);
        if (cached != null) {
            disc.setImageBitmap(cached);
            return;
        }
        disc.setImageResource(android.R.drawable.ic_dialog_dialer);
        new Thread(() -> {
            try {
                Bitmap b = BitmapFactory.decodeStream(new URL(url).openStream());
                if (b != null) {
                    logoCache.put(url, b);
                    runOnUiThread(() -> { if (disc != null) disc.setImageBitmap(b); });
                }
            } catch (Exception ignored) {}
        }).start();
    }

    void play(String url) {
        stopPlayer();
        try {
            player = new MediaPlayer();
            player.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build());
            player.setDataSource(this, Uri.parse(url));
            preparing = true;
            player.setOnPreparedListener(mp -> {
                preparing = false;
                playing = true;
                mp.start();
                if (playBtn != null) playBtn.setText("⏸");
            });
            player.setOnErrorListener((mp, what, extra) -> {
                preparing = false;
                playing = false;
                Toast.makeText(this,
                    t("لا يعمل، جرّب آخر", "Not working, try another",
                      "Ne fonctionne pas, essayez un autre"),
                    Toast.LENGTH_SHORT).show();
                if (playBtn != null) playBtn.setText("▶");
                return true;
            });
            player.prepareAsync();
            handler.postDelayed(() -> {
                if (preparing) {
                    preparing = false;
                    stopPlayer();
                    Toast.makeText(this,
                        t("لا يستجيب", "Not responding", "Pas de réponse"),
                        Toast.LENGTH_SHORT).show();
                    if (playBtn != null) playBtn.setText("▶");
                }
            }, 12000);
        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    void toggle() {
        if (player == null) return;
        if (playing) {
            player.pause();
            playing = false;
            playBtn.setText("▶");
        } else if (!preparing) {
            player.start();
            playing = true;
            playBtn.setText("⏸");
        }
    }

    void stopPlayer() {
        if (player != null) {
            try { player.stop(); } catch (Exception ignored) {}
            player.release();
            player = null;
        }
        playing = false;
    }

    @Override
    public void onBackPressed() {
        if (page.equals("player")) backFromPlayer();
        else if (page.equals("list")) backFromList();
        else if (!page.equals("home")) showHome();
        else super.onBackPressed();
    }
}
