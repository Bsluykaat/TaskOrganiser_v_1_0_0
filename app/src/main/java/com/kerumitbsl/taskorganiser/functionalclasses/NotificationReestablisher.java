package com.kerumitbsl.taskorganiser.functionalclasses;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.kerumitbsl.taskorganiser.MainActivity;
import com.kerumitbsl.taskorganiser.R;
import com.kerumitbsl.taskorganiser.datacontainers.OrganiserApplicationData;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

import io.realm.Realm;

public class NotificationReestablisher extends BroadcastReceiver {
    NotificationCompat.Builder notificationBuilder;
    NotificationManager notificationManager;

    @Override
    public void onReceive(Context context, Intent intent) {
        Realm.init(context);
        Realm realm = Realm.getDefaultInstance();
        WorkManager workManager = WorkManager.getInstance(context);
        workManager.cancelAllWork();
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 16, new Intent(context, MainActivity.class), PendingIntent.FLAG_CANCEL_CURRENT);
        if (!realm.isEmpty()) {
            realm.beginTransaction();
            OrganiserApplicationData appData = realm.where(OrganiserApplicationData.class).findFirst();
            for (int i = 0; i < appData.usableSimpleTasks.size(); i++) {
                for (int j = 0; j < appData.usableSimpleTasks.get(i).dates.size(); j++) {
                    Data data = new Data.Builder().putInt("id", appData.usableSimpleTasks.get(i).identificator)
                            .putString("title", appData.usableSimpleTasks.get(i).name)
                            .putString("text", String.valueOf(i + 1) + " " + context.getResources().getString(R.string.FROMstring) + " " + appData.usableSimpleTasks.get(i).countOfDates).build();
                    workManager.enqueue(new OneTimeWorkRequest.Builder(TimeHasExpiredNotification.class).setInputData(data)
                            .setInitialDelay(appData.usableSimpleTasks.get(i).dates.get(j).date - Calendar.getInstance().getTimeInMillis(), TimeUnit.MILLISECONDS)
                            .addTag(String.valueOf(appData.usableSimpleTasks.get(i).identificator)).build());
                }
            }
            realm.commitTransaction();
        }
        if (Build.VERSION.SDK_INT >= 26) {
            notificationBuilder = new NotificationCompat.Builder(context, context.getString(R.string.SimpleTasksNotificationChannelIdentificator))
                    .setSmallIcon(R.drawable.ic_action_done).setContentText(context.getString(R.string.NotificationReestablishedString))
                    .setVibrate(new long[]{1000, 1000, 1000, 1000, 1000})
                    .setLights(10, 1000, 1000)
                    .setColor(context.getResources().getColor(R.color.Accent, null))
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true);
            notificationManager = context.getSystemService(NotificationManager.class);
        } else {
            notificationBuilder = new NotificationCompat.Builder(context);
            notificationBuilder.setContentText(context.getString(R.string.NotificationReestablishedString))
                    .setSmallIcon(R.drawable.ic_action_done)
                    .setVibrate(new long[]{1000, 1000})
                    .setLights(10, 1000, 1000)
                    .setColor(context.getResources().getColor(R.color.Accent))
                    .setContentIntent(pendingIntent).setAutoCancel(true);
            notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        }
        Notification notification = notificationBuilder.build();
        notificationManager.notify(0, notification);
    }
}