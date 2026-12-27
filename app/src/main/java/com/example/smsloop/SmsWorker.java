package com.example.smsloop;

import android.content.Context;
import android.telephony.SmsManager;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class SmsWorker extends Worker {

    // ====== BURAYI DEĞİŞTİR ======
    private static final String TARGET_NUMBER = "+905XXXXXXXXX";
    private static final String MESSAGE_TEXT = "Merhaba, bu otomatik bir mesajdır.";
    // ===============================

    public SmsWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            SmsManager sms = SmsManager.getDefault();
            sms.sendTextMessage(TARGET_NUMBER, null, MESSAGE_TEXT, null, null);
        } catch (Exception e) {
            // Sessizce yut
        }
        return Result.success();
    }
}
