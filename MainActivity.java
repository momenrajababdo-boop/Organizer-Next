
package com.momen.organizer;

import android.app.*;
import android.os.*;
import android.webkit.*;
import android.content.*;
import android.graphics.Color;
import java.io.*;

public class MainActivity extends Activity {

    WebView web;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        getWindow().setStatusBarColor(Color.rgb(15, 23, 42));
        getWindow().setNavigationBarColor(Color.rgb(15, 23, 42));

        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(244, 247, 251));

        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);

        web.addJavascriptInterface(new Bridge(), "Native");

        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission("android.permission.POST_NOTIFICATIONS")
            != android.content.pm.PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                new String[]{"android.permission.POST_NOTIFICATIONS"},
                7
            );
        }
    }

    // حفظ النسخة الاحتياطية تلقائياً
    private void save(String data) {
        try (FileOutputStream f =
             openFileOutput("organizer-auto.json", MODE_PRIVATE)) {

            f.write(data.getBytes("UTF-8"));

        } catch (Exception ignored) {
        }
    }

    // استرجاع النسخة الاحتياطية
    private String read() {
        try (
            FileInputStream f = openFileInput("organizer-auto.json");
            ByteArrayOutputStream b = new ByteArrayOutputStream()
        ) {
            byte[] x = new byte[4096];
            int n;

            while ((n = f.read(x)) > 0) {
                b.write(x, 0, n);
            }

            return b.toString("UTF-8");

        } catch (Exception e) {
            return "";
        }
    }

    // واجهة الاتصال بين التطبيق و JavaScript
    public class Bridge {

        @JavascriptInterface
        public void autoBackup(String data) {
            save(data);
        }

        @JavascriptInterface
        public String startSection() {
            String x = getIntent().getStringExtra("startPage");
            return x == null ? "" : x;
        }

        @JavascriptInterface
        public String restoreBackup() {
            return read();
        }

        // عرض إشعار فوري
        @JavascriptInterface
        public void reminder(String title, String body) {
            MainActivity.show(
                MainActivity.this,
                title,
                body,
                (int)(System.currentTimeMillis() % 100000)
            );
        }

        // جدولة إشعار مستقبلي
        @JavascriptInterface
        public void schedule(long at, String title, String body) {

            Intent i = new Intent(
                MainActivity.this,
                ReminderReceiver.class
            );

            i.putExtra("title", title);
            i.putExtra("body", body);

            int id = (title + "|" + body + "|" + at).hashCode();

            PendingIntent pi = PendingIntent.getBroadcast(
                MainActivity.this,
                id,
                i,
                PendingIntent.FLAG_UPDATE_CURRENT |
                PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager am =
                (AlarmManager)getSystemService(ALARM_SERVICE);

            if (am != null) {
                am.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    at,
                    pi
                );
            }
        }
    }

    // إنشاء وعرض الإشعارات
    static void show(
        Context c,
        String title,
        String body,
        int id
    ) {

        NotificationManager nm =
            (NotificationManager)c.getSystemService(
                NOTIFICATION_SERVICE
            );

        String channelId = "organizer";

        if (Build.VERSION.SDK_INT >= 26) {

            NotificationChannel channel =
                new NotificationChannel(
                    channelId,
                    "Organizer reminders",
                    NotificationManager.IMPORTANCE_HIGH
                );

            nm.createNotificationChannel(channel);
        }

        Notification.Builder builder;

        if (Build.VERSION.SDK_INT >= 26) {
            builder = new Notification.Builder(c, channelId);
        } else {
            builder = new Notification.Builder(c);
        }

        Notification notification = builder
            .setContentTitle(title)
            .setContentText(body)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setAutoCancel(true)
            .build();

        nm.notify(id, notification);
    }

    @Override
    public void onBackPressed() {

        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
