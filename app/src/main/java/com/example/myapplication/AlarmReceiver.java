package com.example.myapplication;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;
/**
 * 定时提醒广播接收器
 * 四大组件之广播，接收闹钟定时广播，弹出系统通知
 * 适配Android8.0+必须创建通知渠道，否则通知不显示
 */
public class AlarmReceiver extends BroadcastReceiver {
    //通知渠道唯一标识
    private static final String CHANNEL_ID = "note_alarm_channel";

    /**
     * 收到广播自动执行
     * @param context 上下文
     * @param intent 携带笔记标题、提醒内容
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        //从意图取出笔记标题、内容
        String title = intent.getStringExtra("note_title");
        String content = intent.getStringExtra("note_content");
        //页面弹窗提示
        Toast.makeText(context, "笔记提醒：" + title, Toast.LENGTH_LONG).show();
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        //Android8.0及以上强制创建通知渠道
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "笔记提醒", NotificationManager.IMPORTANCE_HIGH);
            //开启震动、高优先级锁屏弹窗
            manager.createNotificationChannel(channel);
        }
        //构建通知消息，开启铃声震动
        Notification notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_agenda)
                .setContentTitle(title)
                .setContentText(content)
                .setDefaults(Notification.DEFAULT_SOUND | Notification.DEFAULT_VIBRATE)
                .build();
        //发送通知，时间戳作为唯一ID避免覆盖
        manager.notify((int) System.currentTimeMillis(), notification);
    }
}