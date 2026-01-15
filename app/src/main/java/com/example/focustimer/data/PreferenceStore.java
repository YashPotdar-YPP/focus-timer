package com.example.focustimer.data;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class PreferenceStore {

    private static final String PREF_NAME = "focus_prefs";

    private static final String KEY_ACTIVE = "active";
    private static final String KEY_END_TS = "end_ts";
    private static final String KEY_BLOCKED_APPS = "blocked_apps";

    private final SharedPreferences prefs;

    public PreferenceStore(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // === Focus Mode State ===
    public void setActive(boolean active, long endTs) {
        prefs.edit()
                .putBoolean(KEY_ACTIVE, active)
                .putLong(KEY_END_TS, endTs)
                .apply();
    }

    public boolean isActive() {
        boolean active = prefs.getBoolean(KEY_ACTIVE, false);
        long endTs = getEndTs();

        // Auto-clear if expired
        if (active && endTs > 0 && System.currentTimeMillis() > endTs) {
            setActive(false, 0);
            return false;
        }
        return active;
    }

    public long getEndTs() {
        return prefs.getLong(KEY_END_TS, 0);
    }

    // === Blocked Apps ===
    public void setBlocked(Set<String> apps) {
        prefs.edit()
                .putStringSet(KEY_BLOCKED_APPS, new HashSet<>(apps))
                .apply();
    }

    public Set<String> getBlocked() {
        return new HashSet<>(prefs.getStringSet(KEY_BLOCKED_APPS, new HashSet<>()));
    }
    public List<String> getBlockedApps() {
        return new ArrayList<>(prefs.getStringSet(KEY_BLOCKED_APPS, new HashSet<>()));
    }

    public void clearBlocked() {
        prefs.edit()
                .remove(KEY_BLOCKED_APPS)
                .apply();
    }
}
