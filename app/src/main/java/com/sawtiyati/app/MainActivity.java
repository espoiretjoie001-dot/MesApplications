package com.sawtiyati.app;

import android.Manifest;
import android.app.Activity;
import android.content.ContentUris;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {
    static class Track {
        long id; String title; String artist; Uri uri;
    }

    ArrayList<Track> all = new ArrayList<>();
    ArrayList<Track> shown = new ArrayList<>();
    ArrayAdapter<String> adapter;
    ArrayList<String> names = new ArrayList<>();
    MediaPlayer player;
    Handler handler = new Handler();
    TextView nowText;
    TextView timeText;
    SeekBar seekBar;
    Button playBtn;
    Button repeatBtn;
    Button favBtn;
    Button speedBtn;
    Button onlyFavBtn;
    int current = -1;
    boolean repeat = false;
    boolean onlyFav = false;
    boolean seeking = false;
    float speed = 1.0f;
    SharedPreferences prefs;
    Set<String> favorites = new HashSet<>();

    Button makeBtn(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(16);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
        p.setMargins(4, 4, 4, 4);
        b.setLayoutParams(p);
        return b;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("sawtiyati", MODE_PRIVATE);
        favorites = new HashSet<>(prefs.getStringSet("fav", new HashSet<>()));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(Color.rgb(18, 18, 28));

        TextView title = new TextView(this);
        title.setText("صوتياتي");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
                ListView list = new ListView(this);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names);
        list.setAdapter(adapter);
        list.setBackgroundColor(Color.WHITE);
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));
        list.setOnItemClickListener((parent, view, pos, id) -> playTrack(pos));

        nowText = new TextView(this);
        nowText.setText("اختر صوتية");
        nowText.setTextColor(Color.WHITE);
        nowText.setTextSize(18);
        nowText.setGravity(Gravity.CENTER);
        nowText.setPadding(0, 16, 0, 4);
        root.addView(nowText);

        seekBar = new SeekBar(this);
        root.addView(seekBar);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                if (fromUser) timeText.setText(fmt(p) + " / " + fmt(s.getMax()));
            }
            public void onStartTrackingTouch(SeekBar s) { seeking = true; }
            public void onStopTrackingTouch(SeekBar s) {
                seeking = false;
                if (player != null) player.seekTo(s.getProgress());
            }
        });

        timeText = new TextView(this);
        timeText.setText("0:00 / 0:00");
        timeText.setTextColor(Color.LTGRAY);
        timeText.setGravity(Gravity.CENTER);
        root.addView(timeText);

        LinearLayout row1 = new LinearLayout(this);
                LinearLayout row1 = new LinearLayout(this);
        Button prevBtn = makeBtn("⏮ السابق");
        playBtn = makeBtn("▶ تشغيل");
        Button nextBtn = makeBtn("التالي ⏭");
        row1.addView(prevBtn);
        row1.addView(playBtn);
        row1.addView(nextBtn);
        root.addView(row1);

        LinearLayout row2 = new LinearLayout(this);
        repeatBtn = makeBtn("🔁 تكرار");
        favBtn = makeBtn("☆ مفضلة");
        speedBtn = makeBtn("1.0x");
        onlyFavBtn = makeBtn("المفضلة فقط");
        row2.addView(repeatBtn);
        row2.addView(favBtn);
        row2.addView(speedBtn);
        row2.addView(onlyFavBtn);
        root.addView(row2);

        setContentView(root);

        playBtn.setOnClickListener(v -> togglePlay());
        nextBtn.setOnClickListener(v -> nextTrack());
        prevBtn.setOnClickListener(v -> prevTrack());
        repeatBtn.setOnClickListener(v -> {
            repeat = !repeat;
            repeatBtn.setText(repeat ? "🔁 يعمل" : "🔁 تكرار");
        });
        favBtn.setOnClickListener(v -> toggleFav());
        speedBtn.setOnClickListener(v -> changeSpeed());
        onlyFavBtn.setOnClickListener(v -> {
            onlyFav = !onlyFav;
            onlyFavBtn.setText(onlyFav ? "الكل" : "المفضلة فقط");
            refreshList();
        });

        String perm = Build.VERSION.SDK_INT >= 33
                ? Manifest.permission.READ_MEDIA_AUDIO
                : Manifest.permission.READ_EXTERNAL_STORAGE;
        if (checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED) {
            loadTracks();
        } else {
            requestPermissions(new String[]{perm}, 1);
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
            loadTracks();
        } else {
            Toast.makeText(this, "نحتاج إذن الصوتيات", Toast.LENGTH_LONG).show();
        }
    }

                void loadTracks() {
        all.clear();
        Uri uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        String[] cols = {MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST};
        String sel = MediaStore.Audio.Media.IS_MUSIC + " != 0";
        try (Cursor c = getContentResolver().query(uri, cols, sel, null,
                MediaStore.Audio.Media.TITLE + " ASC")) {
            if (c != null) {
                while (c.moveToNext()) {
                    Track t = new Track();
                    t.id = c.getLong(0);
                    t.title = c.getString(1);
                    t.artist = c.getString(2);
                    t.uri = ContentUris.withAppendedId(uri, t.id);
                    all.add(t);
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "خطأ: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
        refreshList();
        if (all.isEmpty())
            Toast.makeText(this, "لا توجد صوتيات في الهاتف", Toast.LENGTH_LONG).show();
    }

    void refreshList() {
        shown.clear();
        names.clear();
        for (Track t : all) {
            if (onlyFav && !favorites.contains(String.valueOf(t.id))) continue;
            shown.add(t);
            String star = favorites.contains(String.valueOf(t.id)) ? "★ " : "";
            names.add(star + t.title + "\n" + (t.artist == null ? "" : t.artist));
        }
        adapter.notifyDataSetChanged();
    }

    void playTrack(int pos) {
        if (pos < 0 || pos >= shown.size()) return;
        current = pos;
        Track t = shown.get(pos);
        try {
            if (player != null) player.release();
            player = new MediaPlayer();
            player.setDataSource(this, t.uri);
            player.prepare();
            if (Build.VERSION.SDK_INT >= 23)
                player.setPlaybackParams(player.getPlaybackParams().setSpeed(speed));
            player.start();
            player.setOnCompletionListener(mp -> {
                if (repeat) playTrack(current);
                else nextTrack();
            });
            nowText.setText(t.title);
            playBtn.setText("⏸ إيقاف");
            seekBar.setMax(player.getDuration());
            favBtn.setText(favorites.contains(String.valueOf(t.id)) ? "★ مفضلة" : "☆ مفضلة");
            handler.removeCallbacks(updater);
            handler.post(updater);
        } catch (Exception e) {
            Toast.makeText(this, "تعذر التشغيل", Toast.LENGTH_SHORT).show();
        }
    }

    void togglePlay() {
        if (player == null) {
            if (!shown.isEmpty()) playTrack(0);
            return;
        }
        if (player.isPlaying()) {
            player.pause();
            playBtn.setText("▶ تشغيل");
        } else {
            player.start();
            playBtn.setText("⏸ إيقاف");
        }
    }

    void nextTrack() {
        if (!shown.isEmpty()) playTrack((current + 1) % shown.size());
    }

    void prevTrack() {
        if (!shown.isEmpty())
            playTrack((current - 1 + shown.size()) % shown.size());
    }
        void toggleFav() {
        if (current < 0 || current >= shown.size()) return;
        String id = String.valueOf(shown.get(current).id);
        if (favorites.contains(id)) favorites.remove(id);
        else favorites.add(id);
        prefs.edit().putStringSet("fav", favorites).apply();
        favBtn.setText(favorites.contains(id) ? "★ مفضلة" : "☆ مفضلة");
        refreshList();
    }

    void changeSpeed() {
                LinearLayout row1 = new LinearLayout(this);
        Button prevBtn = makeBtn("⏮ السابق");
        playBtn = makeBtn("▶ تشغيل");
        Button nextBtn = makeBtn("التالي ⏭");
        row1.addView(prevBtn);
        row1.addView(playBtn);
        row1.addView(nextBtn);
        root.addView(row1);

        LinearLayout row2 = new LinearLayout(this);
        repeatBtn = makeBtn("🔁 تكرار");
        favBtn = makeBtn("☆ مفضلة");
        speedBtn = makeBtn("1.0x");
        onlyFavBtn = makeBtn("المفضلة فقط");
        row2.addView(repeatBtn);
        row2.addView(favBtn);
        row2.addView(speedBtn);
        row2.addView(onlyFavBtn);
        root.addView(row2);

        setContentView(root);

        playBtn.setOnClickListener(v -> togglePlay());
        nextBtn.setOnClickListener(v -> nextTrack());
        prevBtn.setOnClickListener(v -> prevTrack());
        repeatBtn.setOnClickListener(v -> {
            repeat = !repeat;
            repeatBtn.setText(repeat ? "🔁 يعمل" : "🔁 تكرار");
        });
        favBtn.setOnClickListener(v -> toggleFav());
        speedBtn.setOnClickListener(v -> changeSpeed());
        onlyFavBtn.setOnClickListener(v -> {
            onlyFav = !onlyFav;
            onlyFavBtn.setText(onlyFav ? "الكل" : "المفضلة فقط");
            refreshList();
        });

        String perm = Build.VERSION.SDK_INT >= 33
                ? Manifest.permission.READ_MEDIA_AUDIO
                : Manifest.permission.READ_EXTERNAL_STORAGE;
        if (checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED) {
            loadTracks();
        } else {
            requestPermissions(new String[]{perm}, 1);
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
            loadTracks();
        } else {
            Toast.makeText(this, "نحتاج إذن الصوتيات", Toast.LENGTH_LONG).show();
        }
    }

        if (speed == 1.0f) speed = 1.25f;
        else if (speed == 1.25f) speed = 1.5f;
        else if (speed == 1.5f) speed = 2.0f;
        else if (speed == 2.0f) speed = 0.75f;
        else speed = 1.0f;
        speedBtn.setText(speed + "x");
        if (player != null && Build.VERSION.SDK_INT >= 23) {
            try {
                player.setPlaybackParams(
                        player.getPlaybackParams().setSpeed(speed));
            } catch (Exception ignored) {}
        }
    }

    String fmt(int ms) {
        int s = ms / 1000;
        return String.format(Locale.US, "%d:%02d", s / 60, s % 60);
    }

    Runnable updater = new Runnable() {
        public void run() {
            if (player != null && !seeking) {
                try {
                    seekBar.setProgress(player.getCurrentPosition());
                    timeText.setText(fmt(player.getCurrentPosition())
                            + " / " + fmt(player.getDuration()));
                } catch (Exception ignored) {}
            }
            handler.postDelayed(this, 500);
        }
    };

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(updater);
        if (player != null) player.release();
        super.onDestroy();
    }
}
