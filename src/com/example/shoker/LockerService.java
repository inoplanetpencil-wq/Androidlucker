package com.example.shoker;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import java.security.MessageDigest;

public class LockerService extends Service {

    private static final String PASSWORD_HASH =
        "78c8822eccc9574e7390b56f3344b5be8f0de0dfb12bd2c9b6df36fb7375f12a";

    private WindowManager wm;
    private View overlay;

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        startForegroundNotification();
        showOverlay();
    }

    private void showOverlay() {
        if (overlay != null) return;

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);

        params.gravity = Gravity.CENTER;
        params.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;

        overlay = LayoutInflater.from(this).inflate(R.layout.activity_main, null);

        final EditText input = overlay.findViewById(R.id.passwordInput);
        Button button = overlay.findViewById(R.id.enterButton);
        final TextView error = overlay.findViewById(R.id.errorText);

        button.setOnClickListener(v -> {
            String entered = input.getText().toString();
            if (sha256(entered).equals(PASSWORD_HASH)) {
                hideOverlay();
                stopSelf();
            } else {
                error.setText("Неверный пароль");
                input.setText("");
            }
        });

        wm.addView(overlay, params);
    }

    private void hideOverlay() {
        if (overlay != null) {
            wm.removeView(overlay);
            overlay = null;
        }
    }

    private void startForegroundNotification() {
        String channelId = "locker";
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = getSystemService(NotificationManager.class);
            NotificationChannel ch = new NotificationChannel(
                channelId, "Locker", NotificationManager.IMPORTANCE_LOW);
            nm.createNotificationChannel(ch);
        }
        Notification n = (Build.VERSION.SDK_INT >= 26)
            ? new Notification.Builder(this, channelId)
                .setContentTitle("Locker")
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .build()
            : new Notification.Builder(this)
                .setContentTitle("Locker")
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .build();
        startForeground(1, n);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        hideOverlay();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
