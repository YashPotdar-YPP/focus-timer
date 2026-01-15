package com.example.focustimer.service;
import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.accessibility.AccessibilityEvent;
import com.example.focustimer.OverlayActivity;
import com.example.focustimer.data.PreferenceStore;
import java.util.Set;

public class AppBlockerService extends AccessibilityService {
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        CharSequence pkgCs = event.getPackageName();
        if (pkgCs == null) return;
        String pkg = pkgCs.toString();
        PreferenceStore store = new PreferenceStore(this);
        if (!store.isActive()) return;
        Set<String> blocked = store.getBlocked();
        if (blocked.contains(pkg)) {
            Intent i = new Intent(this, OverlayActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(i);
        }
    }

    @Override public void onInterrupt() { }
}