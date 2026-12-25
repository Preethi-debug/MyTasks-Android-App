
package com.example.mytasks;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

public class ReminderHelper {

    private static PendingIntent getPendingIntent(
            Context context, Task task) {

        Intent intent = new Intent(context, NotificationReceiver.class);
        intent.putExtra("taskName", task.getTitle());
        intent.putExtra("taskId", task.getId());

        return PendingIntent.getBroadcast(
                context,
                task.getId(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE
        );
    }

    public static void scheduleReminder(Context context, Task task) {

        if (task.isCompleted()) return;

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE);

        alarmManager.set(
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                SystemClock.elapsedRealtime() + 60 * 1000,
                getPendingIntent(context, task)
        );
    }

    public static void cancelReminder(Context context, Task task) {

        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE);

        PendingIntent pendingIntent = getPendingIntent(context, task);

        alarmManager.cancel(pendingIntent);
        pendingIntent.cancel();
    }
}
