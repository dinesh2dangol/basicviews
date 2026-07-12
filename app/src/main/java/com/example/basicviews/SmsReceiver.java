package com.example.basicviews;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.util.Log;
import android.widget.Toast;

public class SmsReceiver extends BroadcastReceiver {
    private static final String TAG = "SmsReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if ("android.provider.Telephony.SMS_RECEIVED".equals(intent.getAction())) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                Object[] pdus = (Object[]) bundle.get("pdus");
                String format = bundle.getString("format");
                if (pdus != null) {
                    for (Object pdu : pdus) {
                        SmsMessage smsMessage = SmsMessage.createFromPdu((byte[]) pdu, format);
                        
                        String sender = smsMessage.getDisplayOriginatingAddress();
                        String messageBody = smsMessage.getDisplayMessageBody();

                        Log.d(TAG, "SMS received from: " + sender + " Content: " + messageBody);
                        Toast.makeText(context, "Poll Vote from " + sender + ": " + messageBody, Toast.LENGTH_LONG).show();
                        
                        // Send broadcast to update UI live
                        Intent pollIntent = new Intent("com.example.basicviews.POLL_UPDATE");
                        pollIntent.putExtra("vote", messageBody.trim().toUpperCase());
                        context.sendBroadcast(pollIntent);
                    }
                }
            }
        }
    }
}
