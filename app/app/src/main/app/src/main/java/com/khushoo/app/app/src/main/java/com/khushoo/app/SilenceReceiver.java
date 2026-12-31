package com.khushoo.app;

import android.app.NotificationManager;
import android.content.*;

public class SilenceReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        NotificationManager nm =
            context.getSystemService(NotificationManager.class);
        if (!nm.isNotificationPolicyAccessGranted()) return;

        SharedPreferences prefs =
            context.getSharedPreferences("khushoo", Context.MODE_PRIVATE);

        if (intent.getBooleanExtra("silence", false)) {
            prefs.edit()
                .putInt("old", nm.getCurrentInterruptionFilter())
                .apply();
            nm.setInterruptionFilter(
                NotificationManager.INTERRUPTION_FILTER_ALARMS);
        } else {
            nm.setInterruptionFilter(prefs.getInt("old",
                NotificationManager.INTERRUPTION_FILTER_ALL));
        }
    }
}
