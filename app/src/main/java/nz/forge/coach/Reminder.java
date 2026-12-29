package nz.forge.coach;
import android.app.*;
import android.content.*;
import java.util.Calendar;
public class Reminder extends BroadcastReceiver {
    static String time(Context c){return c.getSharedPreferences("daily",0).getString("time","");}
    static void arm(Context c){
        AlarmManager alarms=c.getSystemService(AlarmManager.class);
        PendingIntent pi=PendingIntent.getBroadcast(c,1,new Intent(c,Reminder.class).setAction("nz.forge.DAILY"),PendingIntent.FLAG_IMMUTABLE);
        alarms.cancel(pi);
        String t=time(c);
        if(t.isEmpty())return;
        Calendar cal=Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY,Integer.parseInt(t.substring(0,2)));
        cal.set(Calendar.MINUTE,Integer.parseInt(t.substring(3)));
        cal.set(Calendar.SECOND,0);cal.set(Calendar.MILLISECOND,0);
        if(cal.getTimeInMillis()<=System.currentTimeMillis())cal.add(Calendar.DATE,1);
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,cal.getTimeInMillis(),pi);
    }
    public void onReceive(Context c,Intent intent){
        arm(c);
        if(!"nz.forge.DAILY".equals(intent.getAction())||time(c).isEmpty())return;
        NotificationManager nm=c.getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("prompt","Daily coaching",NotificationManager.IMPORTANCE_DEFAULT));
        if(!nm.areNotificationsEnabled())return;
        PendingIntent open=PendingIntent.getActivity(c,2,new Intent(c,Main.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_IMMUTABLE);
        nm.notify(4,new Notification.Builder(c,"prompt").setSmallIcon(android.R.drawable.ic_popup_reminder)
          .setContentTitle("Forge").setContentText("Take a moment for today’s practice and reflection.")
          .setContentIntent(open).setAutoCancel(true).build());
    }
}
