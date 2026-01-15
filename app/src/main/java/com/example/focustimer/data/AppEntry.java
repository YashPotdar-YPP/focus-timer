package com.example.focustimer.data;

import android.graphics.drawable.Drawable;

public class AppEntry {
    public String name;
    public String packageName;
    public Drawable icon;
    public boolean selected;

    // Additional metadata (optional)
    public boolean isLaunchable;
    public boolean isSystemApp;

    public AppEntry(String name, String packageName, Drawable icon, boolean selected) {
        this.name = name;
        this.packageName = packageName;
        this.icon = icon;
        this.selected = selected;
    }
}