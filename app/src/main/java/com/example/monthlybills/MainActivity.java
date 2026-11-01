package com.example.monthlybills;
import android.app.*;import android.os.*;import android.Manifest;import android.content.*;import android.content.pm.PackageManager;import android.webkit.*;import android.widget.Toast;
public class MainActivity extends Activity {
 WebView web;
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xff17365d);web=new WebView(this);setContentView(web);web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);web.addJavascriptInterface(new Bridge(),"Android");web.loadUrl("file:///android_asset/index.html");ReminderReceiver.schedule(this);}
 class Bridge{
 @JavascriptInterface public void sync(String bills,String paid){getSharedPreferences("data",0).edit().putString("bills",bills).putString("paid",paid).apply();ReminderReceiver.schedule(MainActivity.this);}
 @JavascriptInterface public void enableReminders(){runOnUiThread(()->{getSharedPreferences("data",0).edit().putBoolean("enabled",true).apply();if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},10);}else{ReminderReceiver.schedule(MainActivity.this);Toast.makeText(MainActivity.this,"Daily reminders enabled (around 9 AM)",Toast.LENGTH_LONG).show();}});}
 }
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);ReminderReceiver.schedule(this);Toast.makeText(this,g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED?"Reminders enabled":"Allow notifications in Android Settings",Toast.LENGTH_LONG).show();}
}
