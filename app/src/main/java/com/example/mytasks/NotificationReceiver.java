
package com.example.mytasks;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;

public class NotificationReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "task_reminders";

    @Override
    public void onReceive(Context context, Intent intent) {

        int taskId = intent.getIntExtra("taskId", -1);

        String taskName = intent.getStringExtra("taskName");

        // Ignore old or invalid reminders
        if (taskId == -1) return;

        // Check the latest saved task status
        String json = context.getSharedPreferences(
                "MyTasksData", Context.MODE_PRIVATE
        ).getString("savedTasks", "");

        if (json.isEmpty()) return;

        Type type = new TypeToken<ArrayList<Task>>() {
        }.getType();

        ArrayList<Task> savedTasks;

        try {
            savedTasks = new Gson().fromJson(json, type);
        } catch (Exception e) {
            return;
        }

        if (savedTasks == null) return;

        boolean taskFound = false;

        for (Task task : savedTasks) {

            if (task.getId() == taskId) {

                taskFound = true;

                if (task.isCompleted()) return;

                taskName = task.getTitle();
                break;
            }
        }

        // Don't notify for deleted tasks
        if (!taskFound) return;

        if (Build.VERSION.SDK_INT >= 33 &&
                context.checkSelfPermission(
                        Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        NotificationManager manager =
                (NotificationManager) context.getSystemService(
                        Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Task Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
            );

            manager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle("Task Reminder")
                        .setContentText("Don't forget: " + taskName)
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setAutoCancel(true);

        NotificationManagerCompat.from(context).notify(
                taskId,
                builder.build()
        );
    }
}
