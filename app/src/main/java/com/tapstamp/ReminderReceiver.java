package com.tapstamp;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import java.util.List;

/** Fires the "time for a feed" notification, and re-arms the reminder after a reboot. */
public class ReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL = "feed_reminders";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            Reminder.reschedule(context);
            return;
        }
        if (!Reminder.enabled(context)) return;

        NotificationManager nm =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.createNotificationChannel(new NotificationChannel(
                CHANNEL, "Feed reminders", NotificationManager.IMPORTANCE_HIGH));

        List<Long> taps = Store.all(context);
        String text = taps.isEmpty()
                ? "Tap to open Feed Log"
                : "Last feed was at " + Store.time(taps.get(taps.size() - 1));

        PendingIntent open = PendingIntent.getActivity(context, 0,
                new Intent(context, MainActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification n = new Notification.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_notif)
                .setContentTitle("Time for a feed")
                .setContentText(text)
                .setContentIntent(open)
                .setAutoCancel(true)
                .build();
        nm.notify(1, n);
    }
}
