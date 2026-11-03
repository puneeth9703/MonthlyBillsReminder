package com.example.monthlybills;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.webkit.*;
import android.widget.Toast;
import android.graphics.Color;
import android.view.View;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private WebView web;
    private String pendingBackup;
    private ValueCallback<android.net.Uri[]> fileChooserCallback;
    private static final int FILE_CHOOSER_REQUEST = 202;
    private static final int BACKUP_REQUEST = 201;
    private static final int NOTIFICATION_REQUEST = 10;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        // Android 15+ forces edge-to-edge for targetSdk 35. Reserve real system-bar
        // insets in the native container so WebView never draws under the clock,
        // camera cutout, gesture bar, or side cutouts in landscape.
        if (Build.VERSION.SDK_INT < 35) {
            getWindow().setStatusBarColor(0xff17365d);
            getWindow().setNavigationBarColor(Color.BLACK);
        }
        getWindow().getDecorView().setSystemUiVisibility(0);
        ReminderReceiver.createChannel(this);
        getSharedPreferences("data", MODE_PRIVATE).edit().putBoolean("enabled", true).apply();
        FrameLayout content = new FrameLayout(this);
        content.setBackgroundColor(0xff17365d);
        web = new WebView(this);
        web.setBackgroundColor(0xfff4f6fa);
        content.addView(web, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(content);
        // Padding on the container, not the WebView, keeps the viewport and
        // fixed-position dialogs/drawers within the safe content rectangle.
        if (Build.VERSION.SDK_INT >= 30) {
            content.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets bars = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return insets;
            });
            content.requestApplyInsets();
        } else {
            content.setFitsSystemWindows(true);
        }
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        // Respect the viewport meta tag and use CSS pixels consistently across devices.
        web.getSettings().setUseWideViewPort(true);
        web.getSettings().setLoadWithOverviewMode(false);
        web.getSettings().setTextZoom(100);
        web.addJavascriptInterface(new Bridge(), "Android");
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView view, ValueCallback<android.net.Uri[]> callback, FileChooserParams params) {
                if (fileChooserCallback != null) fileChooserCallback.onReceiveValue(null);
                fileChooserCallback = callback;
                try { startActivityForResult(params.createIntent(), FILE_CHOOSER_REQUEST); }
                catch (Exception e) { fileChooserCallback = null; callback.onReceiveValue(null); return false; }
                return true;
            }
        });
        web.loadUrl("file:///android_asset/index.html");
        ReminderReceiver.schedule(this);
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_REQUEST);
        }
    }

    class Bridge {
        @JavascriptInterface public String getSavedData() {
            android.content.SharedPreferences p = getSharedPreferences("data", MODE_PRIVATE);
            if (!p.contains("bills")) return "";
            try {
                org.json.JSONObject data = new org.json.JSONObject();
                data.put("bills", new org.json.JSONArray(p.getString("bills", "[]")));
                data.put("paid", new org.json.JSONObject(p.getString("paid", "{}")));
                return data.toString();
            } catch (Exception e) { return ""; }
        }
        @JavascriptInterface public void sync(String bills, String paid) {
            getSharedPreferences("data", MODE_PRIVATE).edit().putString("bills", bills).putString("paid", paid).apply();
            ReminderReceiver.schedule(MainActivity.this);
        }
        @JavascriptInterface public void setReminderTime(int hour, int minute) {
            if (hour < 0 || hour > 23 || minute < 0 || minute > 59) return;
            getSharedPreferences("data", MODE_PRIVATE).edit().putInt("reminder_hour", hour).putInt("reminder_minute", minute).apply();
            ReminderReceiver.schedule(MainActivity.this);
        }
        @JavascriptInterface public String getReminderTime() {
            android.content.SharedPreferences p = getSharedPreferences("data", MODE_PRIVATE);
            return String.format(java.util.Locale.US, "%02d:%02d", p.getInt("reminder_hour", 9), p.getInt("reminder_minute", 0));
        }
        @JavascriptInterface public void exportBackup(String json) {
            runOnUiThread(() -> {
                pendingBackup = json;
                Intent save = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                save.addCategory(Intent.CATEGORY_OPENABLE);
                save.setType("application/json");
                save.putExtra(Intent.EXTRA_TITLE, "BillSwipe-backup.json");
                try { startActivityForResult(save, BACKUP_REQUEST); }
                catch (Exception e) { pendingBackup = null; Toast.makeText(MainActivity.this, "Could not open file picker", Toast.LENGTH_LONG).show(); }
            });
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_CHOOSER_REQUEST) {
            if (fileChooserCallback != null) {
                fileChooserCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, data));
                fileChooserCallback = null;
            }
            return;
        }
        if (requestCode != BACKUP_REQUEST) return;
        if (resultCode == RESULT_OK && data != null && data.getData() != null && pendingBackup != null) {
            try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                if (out == null) throw new IllegalStateException("Cannot open backup destination");
                out.write(pendingBackup.getBytes(StandardCharsets.UTF_8));
                out.flush();
                Toast.makeText(this, "✅ BillSwipe backup exported successfully", Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "Backup export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
        pendingBackup = null;
    }

    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        if (code == NOTIFICATION_REQUEST) {
            ReminderReceiver.schedule(this);
            Toast.makeText(this, results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED
                ? "BillSwipe notifications enabled" : "Enable BillSwipe notifications in Android Settings", Toast.LENGTH_LONG).show();
        }
    }
}
