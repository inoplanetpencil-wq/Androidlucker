package com.example.shoker;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import java.security.MessageDigest;

public class LockerActivity extends Activity {

    private static final String PASSWORD_HASH =
        "78c8822eccc9574e7390b56f3344b5be8f0de0dfb12bd2c9b6df36fb7375f12a";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        }

        if (!Settings.canDrawOverlays(this)) {
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                android.net.Uri.parse("package:" + getPackageName())));
            return;
        }

        requestDeviceAdmin();
        startService(new Intent(this, LockerService.class));

        setContentView(R.layout.activity_main);

        final EditText input = findViewById(R.id.passwordInput);
        Button button = findViewById(R.id.enterButton);
        final TextView error = findViewById(R.id.errorText);

        button.setOnClickListener(v -> {
            String entered = input.getText().toString();
            if (sha256(entered).equals(PASSWORD_HASH)) {
                stopService(new Intent(this, LockerService.class));
                finishAndRemoveTask();
            } else {
                error.setText("Неверный пароль");
                input.setText("");
            }
        });
    }

    private void requestDeviceAdmin() {
        DevicePolicyManager dpm = (DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE);
        ComponentName admin = new ComponentName(this, LockerAdminReceiver.class);
        if (dpm != null && !dpm.isAdminActive(admin)) {
            Intent i = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
            i.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin);
            i.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Активация защищает приложение от удаления без пароля.");
            startActivity(i);
        }
    }

    @Override
    public void onBackPressed() {
        // Блокируем "назад".
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (Settings.canDrawOverlays(this)) {
            startService(new Intent(this, LockerService.class));
        }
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
