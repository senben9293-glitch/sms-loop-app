package com.example.smsloop;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.PowerManager;
import android.telephony.SmsManager;

public class AlarmReceiver extends BroadcastReceiver {

    // ====== BURAYI DEĞİŞTİR ======
    private static final String TARGET_NUMBER = "+905XXXXXXXXX";
    private static final String MESSAGE_TEXT = "Merhaba, bu otomatik bir mesajdır.";
    // ===============================

    @Override
    public void onReceive(Context context, Intent intent) {
        // Cihazı uyandır (Doze modunda bile işlemin tamamlanması için)
        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        PowerManager.WakeLock wl = pm.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK, "SmsLoop::AlarmReceiver");
        wl.acquire(10000);
        try {
            // SMS gönder
            SmsManager sms = SmsManager.getDefault();
            sms.sendTextMessage(TARGET_NUMBER, null, MESSAGE_TEXT, null, null);

            // Servisi de ayakta tut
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
