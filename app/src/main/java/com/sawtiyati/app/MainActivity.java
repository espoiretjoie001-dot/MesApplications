package com.sawtiyati.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import java.net.URL;
import java.util.ArrayList;

public class PlaybackService extends Service {
    public static PlaybackService instance;
    public static boolean playing = false, preparing = false, stopped = false;
    public static String currentTitle = "", currentLogo = "";
    public static int current = 0, pendingSeek = 0, fails = 0;
    public static Runnable onStateChanged;
    public static MediaPlayer player;
    public static ArrayList<Uri> uris = new ArrayList<>();
    public static ArrayList<String> names = new ArrayList<>(), logos = new ArrayList<>();
    Handler handler = new Handler(Looper.getMainLooper());
    Bitmap artwork;

    @Override public void onCreate() {
        super.onCreate();
        instance = this;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                "playback", "Playback", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getAction() != null) {
            if (intent.getAction().equals("TOGGLE")) toggle();
            else if (intent.getAction().equals("STOP")) closeAll();
        }
        return START_NOT_STICKY;
    }

    void closeAll() {
        stopped = true;
        handler.removeCallbacksAndMessages(null);
        stopPlayer();
        playing = false;
        preparing = false;
        stopForeground(true);
        getSystemService(NotificationManager.class).cancel(1);
        stopSelf();
        notifyState();
    }

    @Override public void onTaskRemoved(Intent rootIntent) {
        closeAll();
        super.onTaskRemoved(rootIntent);
    }

    public static void play(Context ctx, int pos, int seek) {
        if (pos < 0 || pos >= uris.size()) return;
        current = pos;
        pendingSeek = seek;
        String url = uris.get(pos).toString();
        String title = pos < names.size() ? names.get(pos) : "";
        String logo = pos < logos.size() ? logos.get(pos) : "";
        if (instance == null) {
            try { ctx.startService(new Intent(ctx, PlaybackService.class)); }
            catch (Exception ignored) {}
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (instance != null) instance.play(url, title, logo);
            }, 400);
        } else instance.play(url, title, logo);
    }

    public static void next(Context ctx) {
        if (!uris.isEmpty()) play(ctx, (current + 1) % uris.size(), 0);
    }

    public static void prev(Context ctx) {
        if (!uris.isEmpty()) play(ctx, (current - 1 + uris.size()) % uris.size(), 0);
    }

    public static void refreshNotification() {
        if (instance != null) instance.showNotification();
    }
        public void play(String url, String title, String logo) {
        stopped = false;
        currentTitle = title;
        currentLogo = logo == null ? "" : logo;
        artwork = null;
        stopPlayer();
        loadArtwork();
        try {
            player = new MediaPlayer();
            player.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build());
            player.setDataSource(this, Uri.parse(url));
            preparing = true;
            notifyState();
            player.setOnPreparedListener(mp -> {
                if (stopped) return;
                fails = 0;
                preparing = false;
                playing = true;
                if (pendingSeek > 0) {
                    try { mp.seekTo(pendingSeek); } catch (Exception ignored) {}
                    pendingSeek = 0;
                }
                try {
                    float sp = getSharedPreferences("sawtiyati", MODE_PRIVATE)
                        .getFloat("speed", 1f);
                    if (Build.VERSION.SDK_INT >= 23)
                        mp.setPlaybackParams(mp.getPlaybackParams().setSpeed(sp));
                } catch (Exception ignored) {}
                mp.start();
                refreshNotification();
                notifyState();
            });
            player.setOnErrorListener((mp, what, extra) -> {
                preparing = false;
                playing = false;
                if (!stopped) {
                    refreshNotification();
                    notifyState();
                    if (uris.size() > 1 && ++fails < uris.size())
                        handler.postDelayed(() -> { if (!stopped) next(this); }, 600);
                }
                return true;
            });
            player.setOnCompletionListener(mp -> {
                playing = false;
                if (stopped) return;
                refreshNotification();
                notifyState();
                SharedPreferences p = getSharedPreferences("sawtiyati", MODE_PRIVATE);
                int repeat = p.getInt("repeat", 1);
                if (repeat == 2) play(this, current, 0);
                else if (p.getBoolean("autoplay", true) && uris.size() > 1
                        && (current + 1 < uris.size() || repeat == 1)) next(this);
            });
            player.prepareAsync();
            refreshNotification();
            handler.postDelayed(() -> {
                if (preparing && !stopped) {
                    preparing = false;
                    stopPlayer();
                    refreshNotification();
                    notifyState();
                    if (uris.size() > 1 && ++fails < uris.size()) next(this);
                }
            }, 12000);
        } catch (Exception e) {
            preparing = false;
            if (!stopped && uris.size() > 1 && ++fails < uris.size()) next(this);
        }
    }

    public void toggle() {
        if (player == null || preparing || stopped) return;
        if (playing) {
            player.pause();
            playing = false;
        } else {
            player.start();
            playing = true;
        }
        refreshNotification();
        notifyState();
    }

    void stopPlayer() {
        if (player != null) {
            try { player.stop(); } catch (Exception ignored) {}
            player.release();
            player = null;
        }
        playing = false;
    }

    void loadArtwork() {
        if (currentLogo.isEmpty()) return;
        new Thread(() -> {
            try {
                Bitmap b = BitmapFactory.decodeStream(new URL(currentLogo).openStream());
                if (b != null && !stopped) {
                    artwork = b;
                    handler.post(PlaybackService::refreshNotification);
                }
            } catch (Exception ignored) {}
        }).start();
    }
        void showNotification() {
        if (stopped) return;
        PendingIntent openPi = PendingIntent.getActivity(this, 0,
            new Intent(this, MainActivity.class),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        PendingIntent togglePi = PendingIntent.getService(this, 1,
            new Intent(this, PlaybackService.class).setAction("TOGGLE"),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        PendingIntent stopPi = PendingIntent.getService(this, 2,
            new Intent(this, PlaybackService.class).setAction("STOP"),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder b = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, "playback")
            : new Notification.Builder(this);
        b.setContentTitle(currentTitle.isEmpty() ? "Sawtiyati" : currentTitle)
            .setContentText(preparing ? "جار التحميل"
                : playing ? "يشتغل الآن" : "متوقف")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(openPi)
            .setDeleteIntent(stopPi)
            .setOngoing(playing || preparing)
            .addAction(playing ? android.R.drawable.ic_media_pause
                    : android.R.drawable.ic_media_play,
                playing ? "إيقاف" : "تشغيل", togglePi)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel,
                "إغلاق", stopPi);
        if (artwork != null) b.setLargeIcon(artwork);
        startForeground(1, b.build());
    }

    void notifyState() {
        if (onStateChanged != null) handler.post(onStateChanged);
    }

    @Override public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        stopPlayer();
        instance = null;
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}

    
