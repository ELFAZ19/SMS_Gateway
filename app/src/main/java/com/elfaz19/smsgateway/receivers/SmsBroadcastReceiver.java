package com.elfaz19.smsgateway.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;

import com.elfaz19.smsgateway.sms.SmsProcessor;

public class SmsBroadcastReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !"android.provider.Telephony.SMS_RECEIVED".equals(intent.getAction())) {
            return;
        }

        Bundle bundle = intent.getExtras();
        if (bundle == null) return;

        try {
            Object[] pdus = (Object[]) bundle.get("pdus");
            if (pdus == null || pdus.length == 0) return;

            String format = bundle.getString("format");
            StringBuilder bodyBuilder = new StringBuilder();
            String sender = null;
            long timestamp = System.currentTimeMillis();

            for (Object pdu : pdus) {
                SmsMessage message;
                if (format != null) {
                    message = SmsMessage.createFromPdu((byte[]) pdu, format);
                } else {
                    message = SmsMessage.createFromPdu((byte[]) pdu);
                }

                if (message != null) {
                    if (sender == null) {
                        sender = message.getDisplayOriginatingAddress();
                        timestamp = message.getTimestampMillis();
                    }
                    bodyBuilder.append(message.getMessageBody());
                }
            }

            int simSlot = bundle.getInt("slot", bundle.getInt("simSlot", 0));

            if (sender != null && bodyBuilder.length() > 0) {
                SmsProcessor.processIncomingSms(context, sender, bodyBuilder.toString(), timestamp, simSlot);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
