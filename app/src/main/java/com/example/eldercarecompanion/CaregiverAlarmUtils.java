package com.example.eldercarecompanion;

import android.app.*;
import android.content.*;
import java.util.*;

public class CaregiverAlarmUtils {

    public static void setAlarm(Context context, CaregiverReminder reminder) {
        String[] parts = reminder.time.split(":");
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(parts[0]));
        cal.set(Calendar.MINUTE, Integer.parseInt(parts[1]));
        cal.set(Calendar.SECOND, 0);

        Intent i = new Intent(context, CaregiverAlarmReceiver.class);
        i.putExtra("task", reminder.task);
        PendingIntent pi = PendingIntent.getBroadcast(context, reminder.id.hashCode(), i, PendingIntent.FLAG_IMMUTABLE);

        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        am.setRepeating(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY, pi);
    }

    public static void cancelAlarm(Context context, CaregiverReminder reminder) {
        Intent i = new Intent(context, CaregiverAlarmReceiver.class);
        PendingIntent pi = PendingIntent.getBroadcast(context, reminder.id.hashCode(), i, PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        am.cancel(pi);
    }
}
