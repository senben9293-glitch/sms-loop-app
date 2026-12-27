package com.example.smsloop;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.PowerManager;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        PowerManager.WakeLock wl = pm.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK, "SmsLoop::AlarmReceiver");
        wl.acquire(10000);
        try {
            // Sadece servisi ayağa kaldır. SMS'i servis atar.
            Intent serviceIntent = new Intent(context, SmsService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent);
            } else {
                context.startService(serviceIntent);
            }
        } catch (Exception e) {
            // Sessizce yut
        } finally {
            if (wl.isHeld()) wl.release();
        }

        // Bir sonraki alarmı kur
        MainActivity.scheduleAlarm(context);
    }
}
