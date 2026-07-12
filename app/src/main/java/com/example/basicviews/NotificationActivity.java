package com.example.basicviews;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class NotificationActivity extends AppCompatActivity {
    Button b1, bSms;
    TextView txtPollA, txtPollB;
    int countA = 0;
    int countB = 0;
    private static final String CHANNEL_ID = "default_channel";

    private BroadcastReceiver pollReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if ("com.example.basicviews.POLL_UPDATE".equals(intent.getAction())) {
                String vote = intent.getStringExtra("vote");
                if ("A".equals(vote)) {
                    countA++;
                    txtPollA.setText("Option A: " + countA);
                } else if ("B".equals(vote)) {
                    countB++;
                    txtPollB.setText("Option B: " + countB);
                }
            }
        }
    };

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter filter = new IntentFilter("com.example.basicviews.POLL_UPDATE");
        if (android.os.Build.VERSION.SDK_INT >= 33) { // 33 is TIRAMISU
            registerReceiver(pollReceiver, filter, Context.RECEIVER_EXPORTED);
        } else {
            registerReceiver(pollReceiver, filter);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterReceiver(pollReceiver);
    }

    private void addNotification() {

        // 1️⃣ Create Notification Channel (Android 8+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Default Channel",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Test notification channel");

            NotificationManager manager =
                    getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }

        // 2️⃣ Intent when notification is clicked
        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent contentIntent = PendingIntent.getActivity(
                this,
                0,
                notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // 3️⃣ Build notification
        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_launcher_background) // use proper icon
                        .setContentTitle("Notifications Example")
                        .setContentText("This is a test notification2")
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true)
                        .setContentIntent(contentIntent);

        // 4️⃣ Show notification
        NotificationManager manager =
                (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        manager.notify(1, builder.build());
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);
        b1 = (Button)findViewById(R.id.button_notify);
        bSms = (Button)findViewById(R.id.button_sms_permission);
        txtPollA = (TextView) findViewById(R.id.text_poll_a);
        txtPollB = (TextView) findViewById(R.id.text_poll_b);

        b1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (android.os.Build.VERSION.SDK_INT >= 33) {
                    if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                            != PackageManager.PERMISSION_GRANTED) {
                        requestPermissions(
                                new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                                100
                        );
                        return; // wait for user response
                    }
                }

                addNotification();
            }
        });

        bSms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkSelfPermission(android.Manifest.permission.RECEIVE_SMS)
                        != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(
                            new String[]{android.Manifest.permission.RECEIVE_SMS},
                            101
                    );
                } else {
                    Toast.makeText(NotificationActivity.this, "SMS Permission already granted", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

}
