package com.example.monthlybills;
import android.app.*;import android.content.*;import android.os.*;import org.json.*;import java.util.*;
public class ReminderReceiver extends BroadcastReceiver {
 static final String CHANNEL="unpaid_bills";static final int REQUEST=9001;
 static void schedule(Context c){
  android.content.SharedPreferences prefs=c.getSharedPreferences("data",0);
  int hour=prefs.getInt("reminder_hour",9);
  int minute=prefs.getInt("reminder_minute",0);
  AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
  Intent i=new Intent(c,ReminderReceiver.class);
  PendingIntent p=PendingIntent.getBroadcast(c,REQUEST,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Calendar cal=Calendar.getInstance();
  cal.set(Calendar.HOUR_OF_DAY,hour);cal.set(Calendar.MINUTE,minute);
  cal.set(Calendar.SECOND,0);cal.set(Calendar.MILLISECOND,0);
  if(cal.getTimeInMillis()<=System.currentTimeMillis())cal.add(Calendar.DATE,1);
  a.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,cal.getTimeInMillis(),p);
 }

 @Override public void onReceive(Context c,Intent intent){schedule(c);android.content.SharedPreferences prefs=c.getSharedPreferences("data",0);if(!prefs.getBoolean("enabled",false))return;if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)return;
 try{JSONArray bills=new JSONArray(prefs.getString("bills","[]"));JSONObject paid=new JSONObject(prefs.getString("paid","{}"));Calendar cal=Calendar.getInstance();String key=String.format(Locale.US,"%04d-%02d",cal.get(Calendar.YEAR),cal.get(Calendar.MONTH)+1);JSONArray done=paid.optJSONArray(key);ArrayList<String> names=new ArrayList<>();for(int n=0;n<bills.length();n++){JSONObject b=bills.getJSONObject(n);String id=b.optString("id");boolean isPaid=false;if(done!=null)for(int j=0;j<done.length();j++)if(id.equals(done.optString(j))){isPaid=true;break;}if(!isPaid)names.add(b.optString("name","Bill"));}
 if(names.isEmpty())return;NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);nm.createNotificationChannel(new NotificationChannel(CHANNEL,"BillMate daily reminders",NotificationManager.IMPORTANCE_DEFAULT));Intent open=new Intent(c,MainActivity.class);open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);PendingIntent pi=PendingIntent.getActivity(c,0,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
 String body=android.text.TextUtils.join(", ",names);Notification.Builder nb=new Notification.Builder(c,CHANNEL).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("BillMate: "+names.size()+" unpaid monthly bill"+(names.size()==1?"":"s")).setContentText(body).setStyle(new Notification.BigTextStyle().bigText(body)).setContentIntent(pi).setAutoCancel(true);nm.notify(100,nb.build());
 }catch(Exception ignored){} }
}
