package com.example.smsloop;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.telephony.SmsManager;

public class AlarmReceiver extends BroadcastReceiver {

    // ====== BURAYI DEĞİŞTİR ======
    private static final String TARGET_NUMBER = "+905XXXXXXXXX";
    private static final String MESSAGE_TEXT = "Merhaba, bu otomatik bir mesajdır.";
    // ===============================

    @Override
    public void onReceive(Context context, Intent intent) {
        // SMS gönder
        try {
            SmsManager sms = SmsManager.getDefault();
            sms.sendTextMessage(TARGET_NUMBER, null, MESSAGE_TEXT, null, null);
        } catch (Exception e) {
            // Sessizce yut
        }

        // Servis çalışmıyorsa tekrar başlat
        Intent serviceIntent = new Intent(context, SmsService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent);
        } else {
            context.startService(serviceIntent);
        }

        // Bir sonraki alarmı kur (60 saniye sonra)
        MainActivity.scheduleAlarm(context);
    }
}
