package com.sawtiyati.app;
import android.app.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.os.*;
import java.util.*;

public class PlaybackService extends Service {
    public static MediaPlayer player;
    public static ArrayList<Uri> uris = new ArrayList<>();
    public static ArrayList<String> names = new ArrayList<>();
    public static int current = -1;
    static PlaybackService instance;

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        instance = this;
        createChannel();
        startForeground(1, buildNotification());
        if (intent != null && intent.getAction() != null) {
            switch (intent.getAction()) {
                case "TOGGLE": toggle(this); break;
                case "NEXT": next(this); break;
                case "PREV": prev(this); break;
                case "STOP":
                    stopPlayer();
                    stopForeground(true);
                    stopSelf();
                    break;
            }
        }
        return START_STICKY;
    }

    void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                "playback", "التشغيل", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
    }

    PendingIntent actionIntent(String action) {
        Intent i = new Intent(this, PlaybackService.class).setAction(action);
        return PendingIntent.getService(this, action.hashCode(), i,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    Notification buildNotification() {
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent openPi = PendingIntent.getActivity(this, 0, open,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String title = (current >= 0 && current < names.size())
            ? names.get(current) : "صوتياتي";
        boolean playing = player != null && player.isPlaying();
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, "playback")
            : new Notification.Builder(this);
        return b.setContentTitle(title)
            .setContentText(playing ? "يشتغل الآن" : "متوقف")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(openPi)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_previous, "السابق", actionIntent("PREV"))
            .addAction(playing ? android.R.drawable.ic_media_pause
                               : android.R.drawable.ic_media_play,
                       playing ? "إيقاف" : "تشغيل", actionIntent("TOGGLE"))
            .addAction(android.R.drawable.ic_media_next, "التالي", actionIntent("NEXT"))
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "إغلاق", actionIntent("STOP"))
            .build();
    }

    public static void refreshNotification() {
        if (instance != null) {
            NotificationManager nm = instance.getSystemService(NotificationManager.class);
            nm.notify(1, instance.buildNotification());
        }
    }

    public static void ensureStarted(Context ctx) {
        Intent i = new Intent(ctx, PlaybackService.class);
        if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i);
        else ctx.startService(i);
    }

    public static void stopPlayer() {
        if (player != null) {
            try { if (player.isPlaying()) player.stop(); } catch (Exception ignored) {}
            try { player.reset(); } catch (Exception ignored) {}
            player.release();
            player = null;
        }
    }

    public static void play(Context ctx, int pos, int startAt) {
        ensureStarted(ctx);
        stopPlayer();
        try {
            current = pos;
            player = new MediaPlayer();
            player.setDataSource(ctx, uris.get(pos));
            player.prepare();
            if (startAt > 0) player.seekTo(startAt);
            player.setOnCompletionListener(mp -> onFinished(ctx));
            player.start();
            applySpeed(ctx);
            ctx.getSharedPreferences("app", MODE_PRIVATE).edit()
                .putString("lastName", names.get(pos)).apply();
            refreshNotification();
        } catch (Exception ignored) {}
    }

    static void onFinished(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences("app", MODE_PRIVATE);
        int repeat = prefs.getInt("repeat", 0);
        if (repeat == 2) { play(ctx, current, 0); return; }
        if (!prefs.getBoolean("autoplay", true) && repeat == 0) {
            refreshNotification(); return;
        }
        if (current + 1 < uris.size()) play(ctx, current + 1, 0);
        else if (repeat == 1 && !uris.isEmpty()) play(ctx, 0, 0);
        else refreshNotification();
    }

    public static void toggle(Context ctx) {
        if (player == null) {
            if (current >= 0 && current < uris.size()) play(ctx, current, 0);
            return;
        }
        if (player.isPlaying()) player.pause();
        else { player.start(); applySpeed(ctx); }
        refreshNotification();
    }
    public static void next(Context ctx) {
        if (current + 1 < uris.size()) play(ctx, current + 1, 0);
    }
    public static void prev(Context ctx) {
        if (current > 0) play(ctx, current - 1, 0);
    }
    public static void applySpeed(Context ctx) {
        if (player != null && Build.VERSION.SDK_INT >= 23) {
            try {
                float speed = ctx.getSharedPreferences("app", MODE_PRIVATE)
                    .getFloat("speed", 1f);
                player.setPlaybackParams(new PlaybackParams().setSpeed(speed));
            } catch (Exception ignored) {}
        }
    }
}
