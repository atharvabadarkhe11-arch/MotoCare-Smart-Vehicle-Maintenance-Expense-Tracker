package com.example.motocare;

import android.app.Application;

public class MotoCareApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        com.example.motocare.notifications.NotificationHelper.createNotificationChannel(this);
    }
}
