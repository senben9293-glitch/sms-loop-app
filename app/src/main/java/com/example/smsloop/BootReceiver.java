package com.example.smsloop;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            // Servisi başlat (bildirim için)
            Intent i = new Intent(context, SmsService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(i);
            } else {
                context.startService(i);
            }

            // SMS zincirini yeniden başlat
            OneTimeWorkRequest firstSms = new OneTimeWorkRequest.Builder(SmsWorker.class).build();
            WorkManager.getInstance(context).enqueue(firstSms);
        }
    }
}
