package local.thor.dockaudio;

import android.app.*;
import android.content.*;
import android.media.*;
import android.os.*;
import android.util.Log;

public class Monitor extends Service {
    private static final String CHANNEL = "monitor";
    private static final String STOP = "disable";
    private static final String TAG = "ThorDockAudio";
    // Activity and service share a process and the main looper. Never persist a live route.
    static Status status = Status.STOPPED;
    static Runnable observer;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final short[] silence = new short[19200]; // 200 ms of 48 kHz stereo
    private AudioManager audio;
    private AudioTrack track;
    private StreamHealth health;
    private int port = -1;
    private int failures;
    private boolean running;

    static boolean enabled(Context context) {
        return context.getSharedPreferences(CHANNEL, 0).getBoolean("enabled", true);
    }

    static void setEnabled(Context context, boolean value) {
        context.getSharedPreferences(CHANNEL, 0).edit().putBoolean("enabled", value).apply();
    }

    private static void publish(Status next) {
        status = next;
        Log.i(TAG, next.name());
        if (observer != null) observer.run();
    }

    @Override public IBinder onBind(Intent intent) { return null; }

    private void show(Status next) {
        if (status == next) return;
        publish(next);
        PendingIntent open = PendingIntent.getActivity(this, 0,
                new Intent(this, Controls.class), PendingIntent.FLAG_IMMUTABLE);
        PendingIntent stop = PendingIntent.getService(this, 1,
                new Intent(this, Monitor.class).setAction(STOP), PendingIntent.FLAG_IMMUTABLE);
        Notification notification = new Notification.Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.notification)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(next == Status.ACTIVE ? "HDMI active · Silent stream running" : next.title)
                .setContentIntent(open).setOnlyAlertOnce(true).setOngoing(true)
                .addAction(new Notification.Action.Builder(null, "Disable", stop).build())
                .build();
        startForeground(1, notification);
    }

    @Override public void onCreate() {
        super.onCreate();
        getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel(CHANNEL, "Dock status", NotificationManager.IMPORTANCE_LOW));
        audio = getSystemService(AudioManager.class);
        show(Status.WAITING);
        audio.registerAudioDeviceCallback(callback, handler);
    }

    @Override public int onStartCommand(Intent intent, int flags, int id) {
        if (intent != null && STOP.equals(intent.getAction())) setEnabled(this, false);
        running = enabled(this);
        if (!running) {
            stopSelf();
            return START_NOT_STICKY;
        }
        reconcile();
        return START_STICKY;
    }

    private final AudioDeviceCallback callback = new AudioDeviceCallback() {
        @Override public void onAudioDevicesAdded(AudioDeviceInfo[] added) { reconcile(); }
        @Override public void onAudioDevicesRemoved(AudioDeviceInfo[] removed) { reconcile(); }
    };

    private void reconcile() {
        if (!running) return;
        handler.removeCallbacks(retry);
        int hdmi = -1;
        for (AudioDeviceInfo device : audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS)) {
            if (device.getType() == AudioDeviceInfo.TYPE_HDMI) {
                hdmi = device.getId();
                break;
            }
        }
        if (hdmi == port && track != null) return;
        release();
        if (hdmi < 0) {
            failures = 0;
            show(Status.WAITING);
            return;
        }
        try {
            port = hdmi;
            show(Status.STARTING);
            // Request the path verified on the Thor. Do not force routing or request focus.
            track = new AudioTrack.Builder()
                    .setAudioFormat(new AudioFormat.Builder().setSampleRate(48000)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT).build())
                    .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_POWER_SAVING)
                    .setBufferSizeInBytes(silence.length * 2).build();
            health = new StreamHealth(port, SystemClock.elapsedRealtime());
            track.play();
            pump.run();
        } catch (RuntimeException e) {
            failed(e);
        }
    }

    private final Runnable retry = this::reconcile;
    private final Runnable pump = new Runnable() {
        @Override public void run() {
            if (track == null || !running) return;
            try {
                int written = track.write(silence, 0, silence.length, AudioTrack.WRITE_NON_BLOCKING);
                AudioDeviceInfo route = track.getRoutedDevice();
                StreamHealth.Result result = health.sample(SystemClock.elapsedRealtime(), written,
                        route == null ? null : route.getId());
                switch (result) {
                    case OTHER_ROUTE:
                        restart(Status.OTHER);
                        return;
                    case RETRY:
                        restart(Status.RETRY);
                        return;
                    case ACTIVE:
                        failures = 0;
                        show(Status.ACTIVE);
                        break;
                    case STARTING:
                        show(Status.STARTING);
                        break;
                }
                handler.postDelayed(this, 65);
            } catch (RuntimeException e) {
                failed(e);
            }
        }
    };

    private void failed(RuntimeException error) {
        Log.w(TAG, "Audio stream unavailable", error);
        restart(Status.RETRY);
    }

    private void restart(Status reason) {
        release();
        show(reason);
        handler.postDelayed(retry, StreamHealth.delay(failures++));
    }

    private void release() {
        handler.removeCallbacks(pump);
        if (track != null) track.release();
        track = null;
        port = -1;
    }

    @Override public void onDestroy() {
        running = false;
        audio.unregisterAudioDeviceCallback(callback);
        handler.removeCallbacksAndMessages(null);
        release();
        publish(enabled(this) ? Status.STOPPED : Status.OFF);
        super.onDestroy();
    }
}
