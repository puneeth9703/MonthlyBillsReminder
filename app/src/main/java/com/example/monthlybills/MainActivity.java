package com.example.monthlybills;
import android.app.*;import android.os.*;import android.Manifest;import android.content.*;import android.content.pm.PackageManager;import android.webkit.*;import android.widget.Toast;
public class MainActivity extends Activity {
 WebView web;
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xff17365d);web=new WebView(this);setContentView(web);web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);web.addJavascriptInterface(new Bridge(),"Android");web.loadUrl("file:///android_asset/index.html");ReminderReceiver.schedule(this);requestNotificationPermissionOnStart();}
 private void requestNotificationPermissionOnStart(){
  getSharedPreferences("data",0).edit().putBoolean("enabled",true).apply();
  if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){
   requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},10);
  }else{ReminderReceiver.schedule(this);}
 }
 class Bridge{
 @JavascriptInterface public String getSavedData(){
  android.content.SharedPreferences p=getSharedPreferences("data",0);
  if(!p.contains("bills"))return "";
  try {
   org.json.JSONObject o=new org.json.JSONObject();
   o.put("bills",new org.json.JSONArray(p.getString("bills","[]")));
   o.put("paid",new org.json.JSONObject(p.getString("paid","{}")));
   return o.toString();
  }catch(Exception e){return "";}
 }

 @JavascriptInterface public void setReminderTime(int hour,int minute){
  if(hour<0||hour>23||minute<0||minute>59)return;
  getSharedPreferences("data",0).edit().putInt("reminder_hour",hour).putInt("reminder_minute",minute).apply();
  ReminderReceiver.schedule(MainActivity.this);
 }
 @JavascriptInterface public String getReminderTime(){
  android.content.SharedPreferences p=getSharedPreferences("data",0);
  return String.format(java.util.Locale.US,"%02d:%02d",p.getInt("reminder_hour",9),p.getInt("reminder_minute",0));
 }

 @JavascriptInterface public void sync(String bills,String paid){getSharedPreferences("data",0).edit().putString("bills",bills).putString("paid",paid).apply();ReminderReceiver.schedule(MainActivity.this);}
 @JavascriptInterface public void enableReminders(){runOnUiThread(()->{getSharedPreferences("data",0).edit().putBoolean("enabled",true).apply();if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},10);}else{ReminderReceiver.schedule(MainActivity.this);Toast.makeText(MainActivity.this,"Daily reminders enabled at your selected time",Toast.LENGTH_LONG).show();}});}
 }
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);ReminderReceiver.schedule(this);Toast.makeText(this,g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED?"Reminders enabled":"Allow notifications in Android Settings",Toast.LENGTH_LONG).show();}
}
