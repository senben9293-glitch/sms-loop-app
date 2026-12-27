package com.example.smsloop;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private static final int REQ_SMS = 100;
    private static final int REQ_NOTIF = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView tv = findViewById(R.id.tvStatus);
        tv.setText("İzinler isteniyor...");

        requestPermissionsIfNeeded();
    }

    private void requestPermissionsIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIF);
                return;
            }
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS}, REQ_SMS);
            return;
        }
        startEverything();
    }

    private void startEverything() {
        // 1. İlk SMS hemen gitsin
        OneTimeWorkRequest firstSms = new OneTimeWorkRequest.Builder(SmsWorker.class).build();
        WorkManager.getInstance(this).enqueue(firstSms);

        // 2. Periyodik SMS (minimum 15 dakika, WorkManager sınırı)
        PeriodicWorkRequest periodic = new PeriodicWorkRequest.Builder(
                SmsWorker.class, 15, TimeUnit.MINUTES).build();
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "sms_periodic", ExistingPeriodicWorkPolicy.KEEP, periodic);

        // 3. Servisi başlat (bildirim için)
        Intent i = new Intent(this, SmsService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(i);
        } else {
            startService(i);
        }

        TextView tv = findViewById(R.id.tvStatus);
        tv.setText("Çalışıyor: SMS gönderimi aktif.");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_NOTIF) {
            requestPermissionsIfNeeded();
        } else if (requestCode == REQ_SMS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startEverything();
            } else {
                TextView tv = findViewById(R.id.tvStatus);
                tv.setText("SMS izni verilmedi. Uygulama çalışamaz.");
            }
        }
    }
}
