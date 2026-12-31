package com.khushoo.app;

import android.app.*;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import java.util.Calendar;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 120, 48, 48);

        TextView title = new TextView(this);
        title.setText("اختر وقت الصلاة ومدة الصمت بالدقائق");
        TimePicker picker = new TimePicker(this);
        picker.setIs24HourView(true);
        EditText minutes = new EditText(this);
        minutes.setInputType(2);
        minutes.setText("20");
        Button save = new Button(this);
        save.setText("تفعيل");

        layout.addView(title);
        layout.addView(picker);
        layout.addView(minutes);
        layout.addView(save);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);
        setContentView(scroll);

        save.setOnClickListener(v -> {
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (!nm.isNotificationPolicyAccessGranted()) {
                startActivity(new Intent(
                    Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
                return;
            }
            int duration;
            try {
                duration = Integer.parseInt(minutes.getText().toString());
            } catch (NumberFormatException e) {
                duration = 20;
            }
            Calendar c = Calendar.getInstance();
            c.set(Calendar.HOUR_OF_DAY, picker.getHour());
            c.set(Calendar.MINUTE, picker.getMinute());
            c.set(Calendar.SECOND, 0);
            if (c.getTimeInMillis() <= System.currentTimeMillis())
                c.add(Calendar.DAY_OF_MONTH, 1);

            schedule(c.getTimeInMillis(), true, 1);
            schedule(c.getTimeInMillis() + duration * 60000L, false, 2);
            Toast.makeText(this, "تم التفعيل", Toast.LENGTH_LONG).show();
        });
    }

    private void schedule(long time, boolean silence, int code) {
        Intent i = new Intent(this, SilenceReceiver.class);
        i.putExtra("silence", silence);
        PendingIntent p = PendingIntent.getBroadcast(this, code, i,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        getSystemService(AlarmManager.class)
            .setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, p);
    }
}
