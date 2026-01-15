package com.example.focustimer;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.focustimer.data.AppEntry;
import com.example.focustimer.data.PreferenceStore;
import com.example.focustimer.ui.AppListAdapter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppSelectionActivity extends AppCompatActivity {
    private PreferenceStore store;
    private final List<AppEntry> apps = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_app_selection);

        store = new PreferenceStore(this);
        RecyclerView rv = findViewById(R.id.rvApps);
        rv.setLayoutManager(new LinearLayoutManager(this));

        loadAllApps();

        // Sort apps alphabetically by name
        Collections.sort(apps, new Comparator<AppEntry>() {
            @Override
            public int compare(AppEntry a1, AppEntry a2) {
                return a1.name.compareToIgnoreCase(a2.name);
            }
        });

        rv.setAdapter(new AppListAdapter(this, apps));
    }

    private void loadAllApps() {
        PackageManager pm = getPackageManager();
        Set<String> blockedApps = store.getBlocked();

        // Get all launchable apps (this will work with the <queries> declaration)
        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> launchableApps = pm.queryIntentActivities(mainIntent, 0);

        for (ResolveInfo resolveInfo : launchableApps) {
            ApplicationInfo appInfo = resolveInfo.activityInfo.applicationInfo;
            String packageName = appInfo.packageName;

            // Skip only your own app
            if (packageName.equals(getPackageName())) {
                continue;
            }

            try {
                String appName = pm.getApplicationLabel(appInfo).toString();
                boolean isSelected = blockedApps.contains(packageName);

                apps.add(new AppEntry(
                        appName,
                        packageName,
                        pm.getApplicationIcon(appInfo),
                        isSelected
                ));

            } catch (Exception e) {
                // Skip apps that cause exceptions
                continue;
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        Set<String> selectedApps = new HashSet<>();
        for (AppEntry entry : apps) {
            if (entry.selected) {
                selectedApps.add(entry.packageName);
            }
        }
        store.setBlocked(selectedApps);
    }
}