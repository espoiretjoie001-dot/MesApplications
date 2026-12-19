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
import android.text.*;
import android.view.Gravity;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    ArrayList<Uri> allUris = new ArrayList<>();
    ArrayList<String> allNames = new ArrayList<>();
    ArrayList<Uri> uris = new ArrayList<>();
    ArrayList<String> names = new ArrayList<>();
    ArrayAdapter<String> adapter;
    MediaPlayer player;
    Handler handler = new Handler();
    TextView nowText, timeText;
    SeekBar seekBar;
    Button playBtn;
    int current = -1;
    boolean seeking = false;

    Button btn(String t) {
        Button b = new Button(this);
        b.setText(t);
        b.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
        return b;
    }

    String fmt(int ms) {
        int s = ms / 1000;
        return String.format(Locale.US, "%d:%02d", s / 60, s % 60);
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(30, 30, 30, 30);
        root.setBackgroundColor(Color.parseColor("#121212"));

        TextView title = new TextView(this);
        title.setText("صوتياتي");
        title.setTextSize(26);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        EditText search = new EditText(this);
        search.setHint("ابحث عن صوتية...");
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(Color.GRAY);
        root.addView(search);

        ListView list = new ListView(this);
        list.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1));
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names);
        list.setAdapter(adapter);
        root.addView(list);

        nowText = new TextView(this);
        nowText.setText("اختر صوتية للتشغيل");
        nowText.setTextColor(Color.WHITE);
        nowText.setGravity(Gravity.CENTER);
        root.addView(nowText);

        seekBar = new SeekBar(this);
        root.addView(seekBar);

        timeText = new TextView(this);
        timeText.setText("0:00 / 0:00");
        timeText.setTextColor(Color.GRAY);
        timeText.setGravity(Gravity.CENTER);
        root.addView(timeText);

        LinearLayout row = new LinearLayout(this);
        Button prevBtn = btn("⏮ السابق");
        playBtn = btn("▶ تشغيل");
        Button nextBtn = btn("التالي ⏭");
        row.addView(prevBtn); row.addView(playBtn); row.addView(nextBtn);
        root.addView(row);

        setContentView(root);

        list.setOnItemClickListener((p, v, pos, id) -> play(pos));
        playBtn.setOnClickListener(v -> toggle());
        nextBtn.setOnClickListener(v -> { if (current + 1 < uris.size()) play(current + 1); });
        prevBtn.setOnClickListener(v -> { if (current > 0) play(current - 1); });

        search.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) { filter(s.toString()); }
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int c, int d) {}
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar sb, int p, boolean fromUser) {
                if (fromUser && player != null) player.seekTo(p);
            }
            public void onStartTrackingTouch(SeekBar sb) { seeking = true; }
            public void onStopTrackingTouch(SeekBar sb) { seeking = false; }
        });

        String perm = Build.VERSION.SDK_INT >= 33 ?
            Manifest.permission.READ_MEDIA_AUDIO :
            Manifest.permission.READ_EXTERNAL_STORAGE;
        if (checkSelfPermission(perm) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{perm}, 1);
        else load();
    }

    void filter(String q) {
        uris.clear(); names.clear();
        for (int i = 0; i < allNames.size(); i++) {
            if (allNames.get(i).toLowerCase().contains(q.toLowerCase())) {
                names.add(allNames.get(i));
                uris.add(allUris.get(i));
            }
        }
        adapter.notifyDataSetChanged();
    }

    void load() {
        allUris.clear(); allNames.clear();
        Cursor c = getContentResolver().query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            new String[]{MediaStore.Audio.Media._ID, MediaStore.Audio.Media.DISPLAY_NAME},
            null, null, MediaStore.Audio.Media.DISPLAY_NAME + " ASC");
        if (c != null) {
            while (c.moveToNext()) {
                long id = c.getLong(0);
                allUris.add(ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id));
                allNames.add(c.getString(1));
            }
            c.close();
        }
        filter("");
    }

    void play(int pos) {
        try {
            if (player != null) player.release();
            current = pos;
            player = MediaPlayer.create(this, uris.get(pos));
            player.setOnCompletionListener(mp -> {
                if (current + 1 < uris.size()) play(current + 1);
            });
            player.start();
            nowText.setText(names.get(pos));
            playBtn.setText("⏸ إيقاف");
            seekBar.setMax(player.getDuration());
            tick();
        } catch (Exception e) {
            Toast.makeText(this, "تعذر التشغيل", Toast.LENGTH_SHORT).show();
        }
    }

    void toggle() {
        if (player == null) {
            if (!uris.isEmpty()) play(0);
            return;
        }
        if (player.isPlaying()) {
            player.pause();
            playBtn.setText("▶ تشغيل");
        } else {
            player.start();
            playBtn.setText("⏸ إيقاف");
            tick();
        }
    }

    void tick() {
        handler.postDelayed(() -> {
            if (player != null) {
                if (!seeking) seekBar.setProgress(player.getCurrentPosition());
                timeText.setText(fmt(player.getCurrentPosition()) + " / " + fmt(player.getDuration()));
                if (player.isPlaying()) tick();
            }
        }, 500);
    }

    @Override public void onRequestPermissionsResult(int r, String[] p, int[] g) {
        if (g.length > 0 && g[0] == PackageManager.PERMISSION_GRANTED) load();
    }
}
