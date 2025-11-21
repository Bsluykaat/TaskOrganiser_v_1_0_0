package com.kerumitbsl.taskorganiser;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.kerumitbsl.taskorganiser.datacontainers.OrganiserApplicationData;
import com.kerumitbsl.taskorganiser.functionalclasses.DatabaseMigration;

import io.realm.Realm;
import io.realm.RealmConfiguration;
import io.realm.RealmMigration;

public class AppManager extends Application {
    public void onCreate() {
        Realm.init(getApplicationContext());
        Realm.setDefaultConfiguration(new RealmConfiguration.Builder().schemaVersion(0).allowWritesOnUiThread(true).migration(new DatabaseMigration()).build());
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel notificationChannel = new NotificationChannel(getString(R.string.SimpleTasksNotificationChannelIdentificator), getString(R.string.SimpleTasksNotificationChannelIdentificator), NotificationManager.IMPORTANCE_HIGH);
            notificationChannel.setDescription(getString(R.string.SimpleTasksNotificationChannelIdentificator));
            NotificationChannel notificationChannel2 = new NotificationChannel(getString(R.string.RepeatableTasksNotificationChannelIdentificator), getString(R.string.RepeatableTasksNotificationChannelIdentificator), NotificationManager.IMPORTANCE_HIGH);
            notificationChannel2.setDescription(getString(R.string.RepeatableTasksNotificationChannelIdentificator));
            NotificationChannel notificationChannel3 = new NotificationChannel("123", "testname", NotificationManager.IMPORTANCE_DEFAULT);
            notificationChannel3.setDescription("sample1");
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(notificationChannel);
            notificationManager.createNotificationChannel(notificationChannel2);
            notificationManager.createNotificationChannel(notificationChannel3);
        }
        if (Realm.getDefaultInstance().where(OrganiserApplicationData.class).findFirst() == null) {
            Realm.getDefaultInstance().executeTransaction(realm -> Realm.getDefaultInstance().createObject(OrganiserApplicationData.class));
        }
        MobileAds.initialize(this, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(@NonNull InitializationStatus initializationStatus) {

            }
        });
        super.onCreate();
    }
}
