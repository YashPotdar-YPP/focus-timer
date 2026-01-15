package com.example.focustimer;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.NumberPicker;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.focustimer.data.PreferenceStore;
import com.example.focustimer.service.FocusService;
import com.example.focustimer.util.TimeUtils;

import java.util.Timer;
import java.util.TimerTask;


public class MainActivity extends AppCompatActivity {
    private NumberPicker npH, npM;
    Button btnStart, btnStop, btnGrant, btnSelect;
    private TextView tvRemaining;
    private PreferenceStore store;
    private Timer uiTimer;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        store = new PreferenceStore(this);
        npH = findViewById(R.id.npHours);
        npM = findViewById(R.id.npMinutes);
        npH.setMinValue(0); npH.setMaxValue(12);
        npM.setMinValue(0); npM.setMaxValue(59);
        npM.setValue(25); btnStart = findViewById(R.id.btnStart);
        btnStop = findViewById(R.id.btnStop); btnGrant = findViewById(R.id.btnGrant);
        btnSelect = findViewById(R.id.btnSelectApps); tvRemaining = findViewById(R.id.tvRemaining);
        btnSelect.setOnClickListener(v -> startActivity(new Intent(this, AppSelectionActivity.class)));
        btnStart.setOnClickListener(v -> startFocus());
        btnStop.setOnClickListener(v -> stopFocus());
        btnGrant.setOnClickListener(v -> openAllPermissionScreens());
    }

    @Override protected void onResume() { super.onResume();
        syncUi();
        scheduleUiTicker();
    }

    @Override protected void onPause() { super.onPause();
        if (uiTimer != null) {
            uiTimer.cancel();
            uiTimer = null;
        }
    }

    private void startFocus() {
        int hours = npH.getValue();
        int minutes = npM.getValue();
        long duration = (hours * 60L + minutes) * 60_000L;
        if (duration <= 0) return;
        long endTs = System.currentTimeMillis() + duration;
        store.setActive(true, endTs);
            Intent i = new Intent(this, FocusService.class);
        i.setAction(FocusService.ACTION_START);
        i.putExtra(FocusService.EXTRA_END_TS, endTs);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i);
        else startService(i); syncUi();
    }

    private void stopFocus() {
        store.setActive(false, 0);
        Intent i = new Intent(this, FocusService.class);
        i.setAction(FocusService.ACTION_STOP);
        startService(i); syncUi();
    }

    private void syncUi() {
        boolean active = store.isActive();
        btnStart.setVisibility(active ? View.GONE : View.VISIBLE);
        btnStop.setVisibility(active ? View.VISIBLE : View.GONE);
    }

    private void scheduleUiTicker() {
        if (!store.isActive()) {
            tvRemaining.setText("Remaining: 00:00:00");
            return;
        }
        if (uiTimer != null) {
            uiTimer.cancel();
        }
        uiTimer = new Timer();
        uiTimer.scheduleAtFixedRate(new TimerTask() {
            @Override public void run() {
                runOnUiThread(() -> {
                long left = store.getEndTs() - System.currentTimeMillis();

            if (left < 0) left = 0;
            tvRemaining.setText("Remaining: " + TimeUtils.formatHMS(left));
        });
        }
        }, 0, 1000);
    }

    private void openAllPermissionScreens() {
        if (!Settings.canDrawOverlays(this)) {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
            startActivity(i);
        }
        startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 101);
        }
    }
}
