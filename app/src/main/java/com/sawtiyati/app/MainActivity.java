package com.sawtiyati.app;

import android.Manifest;
import android.app.Activity;
import android.content.ContentUris;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public class MainActivity extends Activity {

    static class Track {
        long id; String title; String artist; long duration; Uri uri;
    }

    final ArrayList<Track> all = new ArrayList<>();
    final ArrayList<Track> shown = new ArrayList<>();
    final MediaPlayer player = new MediaPlayer();
    final Handler handler = new Handler();
    final Random random = new Random();

    TextView titleView, subView, timeView, countView;
    SeekBar seek;
    Button playBtn, shuffleBtn, repeatBtn, favBtn, speedBtn;
    ListView list;
    TrackAdapter adapter;
    SharedPreferences prefs;
    Set<String> favs = new HashSet<>();

    int current = -1;
    boolean shuffle = false, onlyFav = false, seeking = false;
    int repeat = 0;
    float speed = 1f;
    String query = "";

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius));
        return d;
    }

    TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    Button button(String s, int size) {
        Button b = new Button(this);
        b.setText(s); b.setTextSize(size); b.setTextColor(Color.WHITE);
        b.setBackground(bg(Color.parseColor("#262240"), 99));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(
