package com.sawtiyati.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.widget.Toast;
import java.net.URL;

public class PlaybackService extends Service {
    public static PlaybackService instance;
    public static boolean playing = false;
    public static boolean preparing = false;
    public static String currentTitle = "";
    public static String currentLogo = "";
    public static int current = 0;
    public static Runnable onStateChanged;

    public static MediaPlayer player;
    Handler handler = new Handler(Looper.getMainLooper());
    Bitmap artwork;

    @Override public void onCreate() {
        super.onCreate();
        instance = this;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                "playback", "Playback", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class)
                .createNotificationChannel(ch);
        }
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getAction() != null) {
            if (intent.getAction().equals("TOGGLE")) toggle();
            else if (intent.getAction().equals("STOP")) {
                stopPlayer();
                stopForeground(true);
                stopSelf();
            }
        }
        return START_STICKY;
    }

    public void play(String url, String title, String logo) {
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
                preparing = false;
                playing = true;
                mp.start();
                refreshNotification();
                notifyState();
            });
            player.setOnErrorListener((mp, what, extra) -> {
                preparing = false;
                playing = false;
                Toast.makeText(this, "لا يعمل، جرّب آخر",
                    Toast.LENGTH_SHORT).show();
                refreshNotification();
                notifyState();
                return true;
            });
            player.setOnCompletionListener(mp -> {
                playing = false;
                refreshNotification();
                notifyState();
            });
            player.prepareAsync();
            refreshNotification();
            handler.postDelayed(() -> {
                if (preparing) {
                    preparing = false;
                    stopPlayer();
                    Toast.makeText(this, "لا يستجيب",
                        Toast.LENGTH_SHORT).show();
                    refreshNotification();
                    notifyState();
                }
            }, 12000);
        } catch (Exception e) {
            preparing = false;
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void toggle() {
        if (player == null || preparing) return;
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
                Bitmap b = BitmapFactory.decodeStream(
                    new URL(currentLogo).openStream());
                if (b != null) {
                    artwork = b;
                    handler.post(this::refreshNotification);
                }
            } catch (Exception ignored) {}
        }).start();
    }

    void refreshNotification() {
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
        stopPlayer();
        instance = null;
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
