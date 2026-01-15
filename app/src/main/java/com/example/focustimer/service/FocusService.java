package com.example.focustimer.service;


import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.example.focustimer.OverlayActivity;
import com.example.focustimer.R;
import com.example.focustimer.data.PreferenceStore;

import java.util.List;

public class FocusService extends Service {
    public static final String ACTION_START = "com.example.focustimer.START";
    public static final String ACTION_STOP = "com.example.focustimer.STOP";
    public static final String EXTRA_END_TS = "end_ts";
    private Handler handler; private Runnable checker;
    private PreferenceStore store;

    @Override public void onCreate() {
        super.onCreate();
        store = new PreferenceStore(this);
        handler = new Handler();

        checker = new Runnable() {

            @Override
            public void run() {
                checkForegroundApp();
                handler.postDelayed(this, 2000);
            }
        };
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            if (ACTION_START.equals(intent.getAction())) {
                long endTs = intent.getLongExtra(EXTRA_END_TS, 0);
                store.setActive(true, endTs);
                startForeground(1, buildNotification());
                handler.post(checker);
            } else if (ACTION_STOP.equals(intent.getAction())) {
                stopSelf();
            }
        }
        return START_STICKY;
    }
    @Override public void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(checker);
        store.setActive(false, 0);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
    private Notification buildNotification() {
        String channelId = "focus_channel";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel( channelId, "Focus Mode", NotificationManager.IMPORTANCE_LOW );
            NotificationManager nm = getSystemService(NotificationManager.class);
            nm.createNotificationChannel(ch);
        }
        return new NotificationCompat.Builder(this, channelId)
                .setContentTitle("Focus Mode Active")
                .setContentText("Blocked apps are disabled until timer ends")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setOngoing(true) .build();
    }
    private void checkForegroundApp() {
        UsageStatsManager usm = (UsageStatsManager) getSystemService(Context.USAGE_STATS_SERVICE);
        long end = System.currentTimeMillis();
        long begin = end - 5000;
        List<UsageStats> stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, begin, end);
        if (stats == null || stats.isEmpty()) return;

        UsageStats recent = null;
        for (UsageStats s : stats) {
            if (recent == null || s.getLastTimeUsed() > recent.getLastTimeUsed()) {
                recent = s;
            }
        }
        if (recent != null) {
            String topPackage = recent.getPackageName();
            List<String> blocked = store.getBlockedApps();
            if (store.isActive() && blocked.contains(topPackage)) {
                Intent i = new Intent(this, OverlayActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
            }
        }
    }
}

