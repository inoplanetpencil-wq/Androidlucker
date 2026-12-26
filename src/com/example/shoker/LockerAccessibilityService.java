package com.example.shoker;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

public class LockerAccessibilityService extends AccessibilityService {

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // При попытке выйти в настройки/домой возвращаем локер.
        String pkg = event.getPackageName() != null ? event.getPackageName().toString() : "";
        if (pkg.equals("com.android.settings") || pkg.equals("com.android.systemui")) {
            // Не даём уйти в настройки, пока локер активен.
            LockerService service = null;
            // Просто поднимаем локер обратно.
            Intent intent = new Intent(this, LockerActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        }
    }

    @Override
    public void onInterrupt() {
    }
}
