package com.kerumitbsl.taskorganiser.functionalclasses;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.ListenableWorker;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.kerumitbsl.taskorganiser.MainActivity;
import com.kerumitbsl.taskorganiser.R;

import java.util.Random;

public class TimeHasExpiredNotification extends Worker {
    NotificationCompat.Builder notificationBuilder;
    NotificationManager notificationManager;

    public TimeHasExpiredNotification(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(getApplicationContext(), 16, intent, PendingIntent.FLAG_CANCEL_CURRENT);
        if (Build.VERSION.SDK_INT >= 26) {
            Bitmap bitmap = BitmapFactory.decodeResource(getApplicationContext().getResources(), R.drawable.ic_action_done);
            notificationBuilder = new NotificationCompat.Builder(getApplicationContext(), getApplicationContext().getString(R.string.SimpleTasksNotificationChannelIdentificator))
                    .setSmallIcon(R.drawable.ic_action_done)
                    .setContentText(getInputData().getString("text") + "\n" + getApplicationContext().getString(R.string.TimeIsAlmostOutString))
                    .setContentTitle(getInputData().getString("title"))
                    .setLargeIcon(bitmap)
                    .setVibrate(new long[]{1000, 1000, 1000, 1000, 1000})
                    .setLights(10, 1000, 1000)
                    .setAutoCancel(true)
                    .setColor(getApplicationContext().getResources().getColor(R.color.green, null))
                    .setContentIntent(pendingIntent);
            notificationManager = getApplicationContext().getSystemService(NotificationManager.class);
        } else {
            NotificationCompat.Builder builder;
            Bitmap bitmap = BitmapFactory.decodeResource(Resources.getSystem(), R.drawable.ic_action_done);
            notificationBuilder = builder = new NotificationCompat.Builder(getApplicationContext());
            builder.setLargeIcon(bitmap)
                    .setContentText(getInputData().getString("text") + "\n" + getApplicationContext().getString(R.string.TimeIsAlmostOutString))
                    .setContentTitle(getInputData().getString("title"))
                    .setSmallIcon(R.drawable.ic_action_done)
                    .setVibrate(new long[]{1000, 1000})
                    .setLights(10, 1000, 1000)
                    .setAutoCancel(true)
                    .setColor(getApplicationContext().getResources().getColor(R.color.green))
                    .setContentIntent(pendingIntent);
            notificationManager = (NotificationManager)getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE);
        }
        Notification notification = notificationBuilder.build();
        notificationManager.notify(new Random().nextInt(Integer.MAX_VALUE), notification);
        return Result.success();
    }
}
