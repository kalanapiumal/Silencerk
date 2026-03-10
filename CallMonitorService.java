package com.appsilencer.app.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.IBinder;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.appsilencer.app.R;
import com.appsilencer.app.ui.MainActivity;
import com.appsilencer.app.utils.PreferencesManager;

public class CallMonitorService extends Service {

    private static final String TAG = "CallMonitorService";
    private static final String CHANNEL_ID = "call_monitor_channel";
    private static final int NOTIFICATION_ID = 1001;

    private TelephonyManager telephonyManager;
    private PhoneStateListener phoneStateListener;
    private AudioManager audioManager;
    private int originalRingerMode = AudioManager.RINGER_MODE_NORMAL;
    private int originalVolume = -1;
    private boolean volumeChanged = false;

    @Override
    public void onCreate() {
        super.onCreate();
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        telephonyManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
        setupPhoneStateListener();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(NOTIFICATION_ID, buildNotification());
        return START_STICKY;
    }

    private void setupPhoneStateListener() {
        phoneStateListener = new PhoneStateListener() {
            @Override
            public void onCallStateChanged(int state, String incomingNumber) {
                super.onCallStateChanged(state, incomingNumber);
                handleCallState(state, incomingNumber);
            }
        };

        telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_CALL_STATE);
    }

    private void handleCallState(int state, String incomingNumber) {
        PreferencesManager prefs = PreferencesManager.getInstance(this);

        if (!prefs.isServiceEnabled()) return;

        switch (state) {
            case TelephonyManager.CALL_STATE_RINGING:
                Log.d(TAG, "Incoming call from: " + incomingNumber);
                if (shouldSilenceCall(incomingNumber, prefs)) {
                    silenceRinger();
                    Log.d(TAG, "Call silenced for: " + incomingNumber);
                } else {
                    Log.d(TAG, "Call allowed (normal ringer) for: " + incomingNumber);
                }
                break;

            case TelephonyManager.CALL_STATE_IDLE:
                if (volumeChanged) {
                    restoreRinger();
                    Log.d(TAG, "Ringer restored");
                }
                break;

            case TelephonyManager.CALL_STATE_OFFHOOK:
                // Call answered — restore volume if we silenced
                if (volumeChanged) {
                    restoreRinger();
                }
                break;
        }
    }

    /**
     * Determine if the incoming call should be silenced.
     * Logic: if the caller's number is associated with a silenced app's contacts, silence it.
     * Since we can't intercept which app is "calling" (all calls go through the dialer),
     * we check if the number belongs to contacts in the silenced apps.
     */
    private boolean shouldSilenceCall(String incomingNumber, PreferencesManager prefs) {
        if (incomingNumber == null || incomingNumber.isEmpty()) {
            return prefs.isSilentUnknown();
        }

        // Check if number is in the silenced numbers list derived from silenced apps
        SilencedNumbersManager snm = SilencedNumbersManager.getInstance(this);
        return snm.isSilenced(incomingNumber);
    }

    private void silenceRinger() {
        if (audioManager != null) {
            originalRingerMode = audioManager.getRingerMode();
            originalVolume = audioManager.getStreamVolume(AudioManager.STREAM_RING);
            audioManager.setRingerMode(AudioManager.RINGER_MODE_SILENT);
            volumeChanged = true;
        }
    }

    private void restoreRinger() {
        if (audioManager != null && volumeChanged) {
            audioManager.setRingerMode(originalRingerMode);
            if (originalVolume >= 0) {
                audioManager.setStreamVolume(AudioManager.STREAM_RING, originalVolume, 0);
            }
            volumeChanged = false;
        }
    }

    private Notification buildNotification() {
        createNotificationChannel();

        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(getString(R.string.app_name))
                .setContentText(getString(R.string.service_running))
                .setSmallIcon(R.drawable.ic_notification)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    private void createNotificationChannel() {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Call Monitor",
                NotificationManager.IMPORTANCE_LOW
        );
        channel.setDescription("Monitors calls to apply silencing rules");
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.createNotificationChannel(channel);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (telephonyManager != null && phoneStateListener != null) {
            telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE);
        }
        if (volumeChanged) {
            restoreRinger();
        }
    }

    public static void startService(Context context) {
        Intent intent = new Intent(context, CallMonitorService.class);
        context.startForegroundService(intent);
    }

    public static void stopService(Context context) {
        Intent intent = new Intent(context, CallMonitorService.class);
        context.stopService(intent);
    }
}
