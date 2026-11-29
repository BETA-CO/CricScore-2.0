package com.example.cricscore;

import android.app.Application;

import com.example.cricscore.dataBase.ThemeHelper;

public class CricScoreApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ThemeHelper.applySavedTheme(this);
    }
}
