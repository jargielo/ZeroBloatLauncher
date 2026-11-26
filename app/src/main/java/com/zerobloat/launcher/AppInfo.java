package com.zerobloat.launcher;

import android.graphics.drawable.Drawable;

public class AppInfo {
    public String packageName;
    public String name;
    public Drawable icon;
    public boolean isTvApp;

    public AppInfo(String packageName, String name, Drawable icon, boolean isTvApp) {
        this.packageName = packageName;
        this.name = name;
        this.icon = icon;
        this.isTvApp = isTvApp;
    }
}
