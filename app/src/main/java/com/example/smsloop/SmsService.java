package com.example.smsloop;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.telephony.SmsManager;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SmsService extends Service {

    // ====== BURAYI DEĞİŞTİR ======
    private static final String TARGET_NUMBER = "+905XXXXXXXXX";
    private static final String MESSAGE_TEXT = "Merhaba, bu otomatik bir mesajdır.";
    // ===============================

    private static final long INTERVAL_MINUTES = 1; // Test için 1, normalde 5 yap
    private static final String CHANNEL_ID = "sms_loop_channel";
    private ScheduledExecutorService executor;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Notification notification = buildNotification();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(1, notification);
        }

        if (executor == null || executor.isShutdown()) {
            executor = Executors.newSingleThreadScheduledExecutor();
            executor.scheduleAtFixedRate(new Runnable() {
                @Override
                public void run() {
                    sendSms();
                }
            }, 0, INTERVAL_MINUTES, TimeUnit.MINUTES);
        }
        return START_STICKY;
    }

    private void sendSms() {
        try {
            SmsManager sms = SmsManager.getDefault();
            sms.sendTextMessage(TARGET_NUMBER, null, MESSAGE_TEXT, null, null);
        } catch (Exception e) {
            // Sessizce yut
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, "SMS Loop", NotificationManager.IMPORTANCE_LOW);
            ch.setShowBadge(false);
            NotificationManager nm = getSystemService(NotificationManager.class);
            nm.createNotificationChannel(ch);
        }
    }

    private Notification buildNotification() {
        Intent openIntent = new Intent(this, MainActivity.class);
        PendingIntent openPending = PendingIntent.getActivity(this, 0, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent deleteIntent = new Intent(this, SmsService.class);
        deleteIntent.setAction("RESTORE_NOTIFICATION");
        PendingIntent deletePending = PendingIntent.getService(this, 1, deleteIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("SMS Loop çalışıyor")
                .setContentText("Her 1 dakikada bir SMS gönderiliyor")
                .setSmallIcon(android.R.drawable.ic_dialog_email)
                .setOngoing(true)
                .setContentIntent(openPending)
                .setDeleteIntent(deletePending)
                .build();
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        Intent restartIntent = new Intent(getApplicationContext(), SmsService.class);
        restartIntent.setPackage(getPackageName());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getApplicationContext().startForegroundService(restartIntent);
        } else {
            getApplicationContext().startService(restartIntent);
        }
        super.onTaskRemoved(rootIntent);
    }

    @Override
    public void onDestroy() {
        if (executor != null) executor.shutdownNow();
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
