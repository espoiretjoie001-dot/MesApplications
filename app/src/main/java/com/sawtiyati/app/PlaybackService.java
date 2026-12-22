package com.sawtiyati.app;
import android.app.*;
import android.bluetooth.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.graphics.*;
import android.media.*;
import android.media.audiofx.LoudnessEnhancer;
import android.media.session.*;
import android.net.Uri;
import android.os.*;
import java.util.*;

public class PlaybackService extends Service {
    public static MediaPlayer player;
    public static ArrayList<Uri> uris = new ArrayList<>();
    public static ArrayList<String> names = new ArrayList<>();
    public static int current = -1;
    static PlaybackService instance;
    static MediaSession session;
    static boolean preparing = false;
    static boolean userPaused = false;
    static boolean resumeAfterFocus = false;
    static long btIgnoreUntil = 0;
    static LoudnessEnhancer loud;
    AudioManager audioManager;
    AudioFocusRequest focusRequest;
    BroadcastReceiver btReceiver;

    String[][] L = {
        {"يشتغل الآن","متوقف","السابق","التالي","تشغيل","إيقاف","إغلاق","صوتياتي"},
        {"Lecture en cours","En pause","Précédent","Suivant","Lecture","Pause","Fermer","Mes Audios"},
        {"Now playing","Paused","Previous","Next","Play","Pause","Close","My Audios"},
        {"Reproduciendo","Pausado","Anterior","Siguiente","Reproducir","Pausar","Cerrar","Mis Audios"},
        {"La iselkem","Yeḥbes","Win yezrin","Win iddren","Selkem","Ḥbes","Mdel","Imsliwen-iw"}
    };
    String t(int i) {
        int lang = getSharedPreferences("app", MODE_PRIVATE).getInt("lang", 0);
        return L[lang][i];
    }

    @Override public IBinder onBind(Intent i) { return null; }

    AudioManager.OnAudioFocusChangeListener focusListener = change -> {
        if (player == null || preparing) return;
        try {
            if (change == AudioManager.AUDIOFOCUS_LOSS
                    || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
                if (player.isPlaying()) {
                    resumeAfterFocus =
                        change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT
                        && !userPaused;
                    player.pause();
                    refreshNotification();
                }
            } else if (change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK) {
                player.setVolume(0.2f, 0.2f);
            } else if (change == AudioManager.AUDIOFOCUS_GAIN) {
                player.setVolume(1f, 1f);
                if (resumeAfterFocus && !userPaused) {
                    player.start();
                    applySpeed(this);
                }
                resumeAfterFocus = false;
                refreshNotification();
            }
        } catch (Exception ignored) {}
    };

    void requestFocus() {
        if (audioManager == null)
            audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            if (focusRequest == null) {
                focusRequest = new AudioFocusRequest.Builder(
                        AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build())
                    .setOnAudioFocusChangeListener(focusListener)
                    .build();
            }
            audioManager.requestAudioFocus(focusRequest);
        } else {
            audioManager.requestAudioFocus(focusListener,
                AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
        }
    }

    @Override public void onCreate() {
        super.onCreate();
        instance = this;
        btReceiver = new BroadcastReceiver() {
            @Override public void onReceive(Context c, Intent i) {
                btIgnoreUntil = System.currentTimeMillis() + 2500;
            }
        };
        IntentFilter f = new IntentFilter();
        f.addAction(BluetoothDevice.ACTION_ACL_CONNECTED);
        f.addAction(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED);
        f.addAction(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
        registerReceiver(btReceiver, f);
    }

    @Override public void onTaskRemoved(Intent rootIntent) {
        stopPlayer();
        if (session != null) { session.setActive(false); session.release(); session = null; }
        stopForeground(true);
        stopSelf();
        super.onTaskRemoved(rootIntent);
    }

    @Override public void onDestroy() {
        if (btReceiver != null) {
            try { unregisterReceiver(btReceiver); } catch (Exception ignored) {}
            btReceiver = null;
        }
        super.onDestroy();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        instance = this;
        createChannel();
        initSession();
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(1, buildNotification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        } else {
            startForeground(1, buildNotification());
        }
        if (intent != null && intent.getAction() != null) {
            switch (intent.getAction()) {
                case "TOGGLE": toggle(this); break;
                case "NEXT": next(this); break;
                case "PREV": prev(this); break;
                case "STOP":
                    stopPlayer();
                    if (session != null) { session.release(); session = null; }
                    stopForeground(true);
                    stopSelf();
                    break;
            }
        }
        return START_NOT_STICKY;
    }

    void initSession() {
        if (session != null) return;
        session = new MediaSession(this, "SawtiyatiSession");
        session.setCallback(new MediaSession.Callback() {
            @Override public void onPlay() {
                if (System.currentTimeMillis() < btIgnoreUntil) return;
                resume(PlaybackService.this);
            }
            @Override public void onPause() { pause(PlaybackService.this); }
            @Override public void onSkipToNext() { next(PlaybackService.this); }
            @Override public void onSkipToPrevious() { prev(PlaybackService.this); }
            @Override public void onSeekTo(long pos) {
                if (player != null && !preparing) player.seekTo((int) pos);
                updateSession();
            }
            @Override public void onStop() {
                stopPlayer();
                stopForeground(true);
                stopSelf();
            }
        });
        session.setActive(true);
    }

    void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                "playback", "Playback", NotificationManager.IMPORTANCE_LOW);
            ch.setShowBadge(false);
            ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
    }

    Bitmap artwork() {
        Bitmap bmp = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.parseColor("#111111"));
        c.drawCircle(256, 256, 250, p);
        p.setStyle(Paint.Style.STROKE);
        for (float r = 120; r < 245; r += 14) {
            p.setColor(Color.parseColor("#2E2E2E"));
            p.setStrokeWidth(3);
            c.drawCircle(256, 256, r, p);
        }
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.parseColor("#3B82F6"));
        c.drawCircle(256, 256, 88, p);
        p.setColor(Color.WHITE);
        c.drawCircle(256, 256, 14, p);
        return bmp;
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
            ? names.get(current) : t(7);
        boolean playing = player != null && !preparing && player.isPlaying();
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, "playback")
            : new Notification.Builder(this);
        b.setContentTitle(title)
            .setContentText(playing ? t(0) : t(1))
            .setSubText(t(7))
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setLargeIcon(artwork())
            .setContentIntent(openPi)
            .setCategory(Notification.CATEGORY_TRANSPORT)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(android.R.drawable.ic_media_previous, t(2), actionIntent("PREV"))
            .addAction(playing ? android.R.drawable.ic_media_pause
                               : android.R.drawable.ic_media_play,
                       playing ? t(5) : t(4), actionIntent("TOGGLE"))
            .addAction(android.R.drawable.ic_media_next, t(3), actionIntent("NEXT"));
        if (session != null) {
            b.setStyle(new Notification.MediaStyle()
                .setMediaSession(session.getSessionToken())
                .setShowActionsInCompactView(0, 1, 2));
        }
        return b.build();
    }

    void updateSession() {
        if (session == null) return;
        String title = (current >= 0 && current < names.size())
            ? names.get(current) : t(7);
        long duration = 0, position = 0;
        boolean playing = false;
        try {
            if (player != null && !preparing) {
                duration = player.getDuration();
                position = player.getCurrentPosition();
                playing = player.isPlaying();
            }
        } catch (Exception ignored) {}
        session.setMetadata(new MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, t(7))
            .putLong(MediaMetadata.METADATA_KEY_DURATION, duration)
            .putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, artwork())
            .build());
        session.setPlaybackState(new PlaybackState.Builder()
            .setState(preparing ? PlaybackState.STATE_BUFFERING
                      : playing ? PlaybackState.STATE_PLAYING
                                : PlaybackState.STATE_PAUSED,
                      position, playing ? 1f : 0f)
            .setActions(PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE
                | PlaybackState.ACTION_PLAY_PAUSE
                | PlaybackState.ACTION_SKIP_TO_NEXT
                | PlaybackState.ACTION_SKIP_TO_PREVIOUS
                | PlaybackState.ACTION_SEEK_TO
                | PlaybackState.ACTION_STOP)
            .build());
    }

    public static void refreshNotification() {
        if (instance != null) {
            instance.updateSession();
            NotificationManager nm = instance.getSystemService(NotificationManager.class);
            nm.notify(1, instance.buildNotification());
        }
    }

    public static void ensureStarted(Context ctx) {
        Intent i = new Intent(ctx, PlaybackService.class);
        if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i);
        else ctx.startService(i);
    }

    static void attachLoudness() {
        try {
            if (loud != null) { loud.release(); loud = null; }
            if (player != null) {
                loud = new LoudnessEnhancer(player.getAudioSessionId());
                loud.setTargetGain(700);
                loud.setEnabled(true);
            }
        } catch (Exception ignored) {}
    }

    public static void stopPlayer() {
        preparing = false;
        if (loud != null) { try { loud.release(); } catch (Exception ignored) {} loud = null; }
        if (player != null) {
            try { if (player.isPlaying()) player.stop(); } catch (Exception ignored) {}
            try { player.reset(); } catch (Exception ignored) {}
            player.release();
            player = null;
        }
    }

    public static void play(Context ctx, int pos, int startAt) {
        ensureStarted(ctx);
        if (instance != null) instance.requestFocus();
        userPaused = false;
        stopPlayer();
        try {
            current = pos;
            Uri uri = uris.get(pos);
            boolean online = uri.getScheme() != null
                && uri.getScheme().startsWith("http");
            player = new MediaPlayer();
            player.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build());
            player.setWakeMode(ctx, PowerManager.PARTIAL_WAKE_LOCK);
            player.setDataSource(ctx, uri);
            player.setOnCompletionListener(mp -> onFinished(ctx));
            player.setOnErrorListener((mp, what, extra) -> {
                preparing = false;
                refreshNotification();
                return true;
            });
            ctx.getSharedPreferences("app", MODE_PRIVATE).edit()
                .putString("lastName", names.get(pos)).apply();
            if (online) {
                preparing = true;
                player.setOnPreparedListener(mp -> {
                    preparing = false;
                    if (startAt > 0) mp.seekTo(startAt);
                    mp.start();
                    attachLoudness();
                    applySpeed(ctx);
                    refreshNotification();
                });
                player.prepareAsync();
            } else {
                player.prepare();
                if (startAt > 0) player.seekTo(startAt);
                player.start();
                attachLoudness();
                applySpeed(ctx);
            }
            handlerRefresh();
        } catch (Exception ignored) {
            preparing = false;
        }
    }

    static void handlerRefresh() {
        new Handler(Looper.getMainLooper()).postDelayed(
            PlaybackService::refreshNotification, 400);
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

    public static void resume(Context ctx) {
        if (preparing) return;
        if (player == null) {
            if (current >= 0 && current < uris.size()) play(ctx, current, 0);
            return;
        }
        if (!player.isPlaying()) {
            if (instance != null) instance.requestFocus();
            userPaused = false;
            player.start();
            applySpeed(ctx);
        }
        refreshNotification();
    }

    public static void pause(Context ctx) {
        if (player != null && !preparing && player.isPlaying()) {
            userPaused = true;
            resumeAfterFocus = false;
            player.pause();
        }
        refreshNotification();
    }

    public static void toggle(Context ctx) {
        if (preparing) return;
        if (player != null && player.isPlaying()) pause(ctx);
        else resume(ctx);
    }
    public static void next(Context ctx) {
        if (current + 1 < uris.size()) play(ctx, current + 1, 0);
    }
    public static void prev(Context ctx) {
        if (current > 0) play(ctx, current - 1, 0);
    }
    public static void applySpeed(Context ctx) {
        if (player != null && !preparing && Build.VERSION.SDK_INT >= 23) {
            try {
                float speed = ctx.getSharedPreferences("app", MODE_PRIVATE)
                    .getFloat("speed", 1f);
                player.setPlaybackParams(new PlaybackParams().setSpeed(speed));
            } catch (Exception ignored) {}
        }
    }
}
