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
import android.media.MediaMetadata;
import android.media.MediaPlayer;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;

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
    MediaSession session;

    @Override public void onCreate() {
        super.onCreate();
        instance = this;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                "playback", "Playback", NotificationManager.IMPORTANCE_LOW);
            ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
        session = new MediaSession(this, "Sawtiyati");
        session.setCallback(new MediaSession.Callback() {
            @Override public void onPlay() { if (!playing) toggle(); }
            @Override public void onPause() { if (playing) toggle(); }
            @Override public void onSkipToNext() { next(PlaybackService.this); }
            @Override public void onSkipToPrevious() { prev(PlaybackService.this); }
            @Override public void onStop() { closeAll(); }
            @Override public void onSeekTo(long pos) {
                try { if (player != null) player.seekTo((int) pos); }
                catch (Exception ignored) {}
            }
        });
        session.setActive(true);
    }

    void updateSession() {
        if (session == null) return;
        long dur = -1, pos = 0;
        try {
            if (player != null) {
                if (player.getDuration() > 0) dur = player.getDuration();
                pos = player.getCurrentPosition();
            }
        } catch (Exception ignored) {}
        MediaMetadata.Builder md = new MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE,
                currentTitle.isEmpty() ? "Sawtiyati" : currentTitle)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, "Sawtiyati")
            .putLong(MediaMetadata.METADATA_KEY_DURATION, dur);
        if (artwork != null)
            md.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, artwork);
        session.setMetadata(md.build());
        int state = preparing ? PlaybackState.STATE_BUFFERING
            : playing ? PlaybackState.STATE_PLAYING
            : PlaybackState.STATE_PAUSED;
        session.setPlaybackState(new PlaybackState.Builder()
            .setActions(PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE
                | PlaybackState.ACTION_PLAY_PAUSE
                | PlaybackState.ACTION_SKIP_TO_NEXT
                | PlaybackState.ACTION_SKIP_TO_PREVIOUS
                | PlaybackState.ACTION_SEEK_TO | PlaybackState.ACTION_STOP)
            .setState(state, pos, playing ? 1f : 0f)
            .build());
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getAction() != null) {
            String a = intent.getAction();
            if (a.equals("TOGGLE")) toggle();
            else if (a.equals("STOP")) closeAll();
            else if (a.equals("NEXT")) next(this);
            else if (a.equals("PREV")) prev(this);
        }
        return START_NOT_STICKY;
    }

    void closeAll() {
        stopped = true;
        handler.removeCallbacksAndMessages(null);
        stopPlayer();
        playing = false;
        preparing = false;
        if (session != null) session.setActive(false);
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
        if (session != null) session.setActive(true);
        currentTitle = title;
        currentLogo = logo == null ? "" : logo;
        artwork = null;
        stopPlayer();
        loadArtwork();
        try {
            player = new MediaPlayer();
            final MediaPlayer mp = player;
            player.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build());
            if (url.startsWith("http")) {
                HashMap<String, String> headers = new HashMap<>();
                headers.put("User-Agent",
                    "Mozilla/5.0 (Linux; Android) Sawtiyati/1.0");
                headers.put("Icy-MetaData", "1");
                player.setDataSource(this, Uri.parse(url), headers);
            } else player.setDataSource(this, Uri.parse(url));
            preparing = true;
            notifyState();
            player.setOnPreparedListener(p -> {
                if (p != player || stopped) return;
                fails = 0;
                preparing = false;
                playing = true;
                if (pendingSeek > 0) {
                    try { p.seekTo(pendingSeek); } catch (Exception ignored) {}
                    pendingSeek = 0;
                }
                try {
                    float sp = getSharedPreferences("sawtiyati", MODE_PRIVATE)
                        .getFloat("speed", 1f);
                    if (Build.VERSION.SDK_INT >= 23)
                        p.setPlaybackParams(p.getPlaybackParams().setSpeed(sp));
                } catch (Exception ignored) {}
                p.start();
                refreshNotification();
                notifyState();
            });
            player.setOnErrorListener((p, what, extra) -> {
                if (p != player) return true;
                preparing = false;
                playing = false;
                if (!stopped) {
                    refreshNotification();
                    notifyState();
                    if (uris.size() > 1 && ++fails < uris.size())
                        handler.postDelayed(() -> {
                            if (!stopped && p == player) next(this);
                        }, 600);
                }
                return true;
            });
            player.setOnCompletionListener(p -> {
                if (p != player) return;
                playing = false;
                if (stopped) return;
                refreshNotification();
                notifyState();
                SharedPreferences pref = getSharedPreferences("sawtiyati", MODE_PRIVATE);
                int repeat = pref.getInt("repeat", 1);
                if (repeat == 2) play(this, current, 0);
                else if (pref.getBoolean("autoplay", true) && uris.size() > 1
                        && (current + 1 < uris.size() || repeat == 1)) next(this);
            });
            player.prepareAsync();
            refreshNotification();
            handler.postDelayed(() -> {
                if (mp == player && preparing && !stopped) {
                    preparing = false;
                    stopPlayer();
                    refreshNotification();
                    notifyState();
                    if (uris.size() > 1 && ++fails < uris.size()) next(this);
                }
            }, 20000);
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
            MediaPlayer p = player;
            player = null;
            try {
                p.setOnCompletionListener(null);
                p.setOnErrorListener(null);
                p.setOnPreparedListener(null);
            } catch (Exception ignored) {}
            try { p.stop(); } catch (Exception ignored) {}
            try { p.release(); } catch (Exception ignored) {}
        }
        playing = false;
    }

    void loadArtwork() {
        if (currentLogo.isEmpty()) return;
        final String logo = currentLogo;
        new Thread(() -> {
            try {
                Bitmap b = BitmapFactory.decodeStream(new URL(logo).openStream());
                if (b != null && !stopped && logo.equals(currentLogo)) {
                    artwork = b;
                    handler.post(PlaybackService::refreshNotification);
                }
            } catch (Exception ignored) {}
        }).start();
    }

    PendingIntent actionPi(String action, int code) {
        return PendingIntent.getService(this, code,
            new Intent(this, PlaybackService.class).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    void showNotification() {
        if (stopped) return;
        updateSession();
        PendingIntent openPi = PendingIntent.getActivity(this, 0,
            new Intent(this, MainActivity.class),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, "playback")
            : new Notification.Builder(this);
        b.setContentTitle(currentTitle.isEmpty() ? "Sawtiyati" : currentTitle)
            .setContentText(preparing ? "جار التحميل"
                : playing ? "يشتغل الآن" : "متوقف")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(openPi)
            .setDeleteIntent(actionPi("STOP", 2))
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(playing || preparing)
            .addAction(android.R.drawable.ic_media_previous,
                "السابق", actionPi("PREV", 3))
            .addAction(playing ? android.R.drawable.ic_media_pause
                    : android.R.drawable.ic_media_play,
                playing ? "إيقاف" : "تشغيل", actionPi("TOGGLE", 1))
            .addAction(android.R.drawable.ic_media_next,
                "التالي", actionPi("NEXT", 4))
            .addAction(android.R.drawable.ic_menu_close_clear_cancel,
                "إغلاق", actionPi("STOP", 2));
        if (session != null)
            b.setStyle(new Notification.MediaStyle()
                .setMediaSession(session.getSessionToken())
                .setShowActionsInCompactView(0, 1, 2));
        if (artwork != null) b.setLargeIcon(artwork);
        startForeground(1, b.build());
    }

    void notifyState() {
        if (onStateChanged != null) handler.post(onStateChanged);
    }

    @Override public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        stopPlayer();
        if (session != null) session.release();
        instance = null;
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
