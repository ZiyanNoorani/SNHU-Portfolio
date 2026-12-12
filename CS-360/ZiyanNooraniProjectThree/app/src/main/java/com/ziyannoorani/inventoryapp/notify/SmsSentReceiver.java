package com.ziyannoorani.inventoryapp.notify;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telephony.SmsManager;
import android.util.Log;
import android.widget.Toast;

import com.ziyannoorani.inventoryapp.R;

/**
 * Receives the radio's answer after the app sends a text and tells the user
 * whether it actually went out. Without this, the app could only report that
 * Android accepted the message, not that the network did.
 *
 * Declared in the manifest with exported="false", so only this app can trigger it.
 */
public class SmsSentReceiver extends BroadcastReceiver {

    private static final String TAG = "SmsAlertManager";
    private static final String ACTION_SMS_SENT = "com.ziyannoorani.inventoryapp.action.SMS_SENT";
    private static final int REQUEST_CODE = 0;

    /** Builds the PendingIntent that Android fires when the send finishes. */
    static PendingIntent createSentIntent(Context context) {
        // Explicit intent: names this exact class so no other app can receive it.
        Intent intent = new Intent(context, SmsSentReceiver.class).setAction(ACTION_SMS_SENT);
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!ACTION_SMS_SENT.equals(intent.getAction())) {
            return;
        }
        int resultCode = getResultCode();
        String message;
        if (resultCode == Activity.RESULT_OK) {
            Log.i(TAG, "Text accepted by the network");
            message = context.getString(R.string.sms_result_ok);
        } else {
            String reason = context.getString(reasonFor(resultCode));
            Log.w(TAG, "Text failed: " + reason + " (code " + resultCode + ")");
            message = context.getString(R.string.sms_result_failed, reason, resultCode);
        }
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }

    /** Maps the most common SmsManager error codes to plain words. */
    private static int reasonFor(int resultCode) {
        switch (resultCode) {
            case SmsManager.RESULT_ERROR_RADIO_OFF:
                return R.string.sms_reason_radio_off;
            case SmsManager.RESULT_ERROR_NO_SERVICE:
                return R.string.sms_reason_no_service;
            case SmsManager.RESULT_ERROR_GENERIC_FAILURE:
                return R.string.sms_reason_generic;
            default:
                return R.string.sms_reason_other;
        }
    }
}
