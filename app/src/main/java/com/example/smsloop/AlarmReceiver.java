package com.example.smsloop;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.PowerManager;
import android.telephony.SmsManager;

import java.io.File;
import java.io.FileWriter;
import java.util.Date;

public class AlarmReceiver extends BroadcastReceiver {

    // ====== BURAYI DEĞİŞTİR ======
    private static final String TARGET_NUMBER = "+905XXXXXXXXX";
    private static final String MESSAGE_TEXT = "Merhaba, bu otomatik bir mesajdır.";
    // ===============================

    @Override
    public void onReceive(Context context, Intent intent) {
        // --- TEŞHİS: Alarm tetiklendi mi? ---
        File logFile = new File(context.getFilesDir(), "alarm_log.txt");
        try {
            FileWriter fw = new FileWriter(logFile, true);
            fw.write("Alarm tetiklendi: " + new Date() + "\n");
            fw.close();
        } catch (Exception e) {
            // yut
        }
        // -----------------------------------

        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        PowerManager.WakeLock wl = pm.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK, "SmsLoop::AlarmReceiver");
        wl.acquire(10000);
        try {
            // SMS gönder
            SmsManager sms = SmsManager.getDefault();
            sms.sendTextMessage(TARGET_NUMBER, null, MESSAGE_TEXT, null, null);
        } catch (Exception e) {
            // Teşhis: SMS hatasını da dosyaya yaz
            try {
                FileWriter fw = new FileWriter(logFile, true);
                fw.write("SMS hata: " + e.getClass().getSimpleName() + " - " + e.getMessage() + "\n");
                fw.close();
            } catch (Exception ignored) {}
        } finally {
            if (wl.isHeld()) wl.release();
        }

        // Servisi ayağa kaldır (bildirim için)
        try {
            Intent serviceIntent = new Intent(context, SmsService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent);
            } else {
                context.startService(serviceIntent);
            }
        } catch (Exception e) {
            try {
                FileWriter fw = new FileWriter(logFile, true);
                fw.write("Servis başlatma hata: " + e.getMessage() + "\n");
                fw.close();
            } catch (Exception ignored) {}
        }

        // Bir sonraki alarmı kur
        MainActivity.scheduleAlarm(context);
    }
}
