package com.ziyannoorani.inventoryapp.notify;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.telephony.SmsManager;
import android.util.Log;

import androidx.core.content.ContextCompat;

import com.ziyannoorani.inventoryapp.R;
import com.ziyannoorani.inventoryapp.data.InventoryItem;
import com.ziyannoorani.inventoryapp.data.UserRepository;

import java.util.ArrayList;

/**
 * Decides whether a low-stock text can go out and sends it.
 *
 * A text is sent only when all four conditions hold:
 *   1. the user turned alerts on in SMS settings,
 *   2. the user granted the SEND_SMS permission,
 *   3. the device can send texts (tablets often cannot), and
 *   4. the user saved a phone number.
 * If any condition fails, the app keeps working and shows the warning in-app only.
 */
public final class SmsAlertManager {

    private static final String TAG = "SmsAlertManager";
    private static final String PREFS_NAME = "sms_alerts";
    private static final String KEY_ENABLED_PREFIX = "enabled_";
    private static final String KEY_PROMPTED_PREFIX = "prompted_";

    /** What happened after a stock change, so the screen can show the right message. */
    public enum LowStockOutcome {
        /** The item did not just become low on stock. */
        NOT_LOW,
        /** The item just became low and a text went out. */
        TEXT_SENT,
        /** The item just became low, but alerts are off, so only the app shows it. */
        IN_APP_ONLY
    }

    private final Context appContext;
    private final SharedPreferences prefs;
    private final UserRepository userRepository;

    public SmsAlertManager(Context context) {
        appContext = context.getApplicationContext();
        prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        userRepository = new UserRepository(appContext);
    }

    // ------------------------------------------------------- Capability checks

    /** False on Wi-Fi-only tablets and other devices with no SMS support. */
    public boolean deviceCanSendSms() {
        return appContext.getPackageManager()
                .hasSystemFeature(PackageManager.FEATURE_TELEPHONY_MESSAGING);
    }

    public boolean hasSmsPermission() {
        return ContextCompat.checkSelfPermission(appContext, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED;
    }

    /** True only when every condition for sending a text is met. */
    public boolean areAlertsActive(long userId) {
        return isEnabledByUser(userId)
                && hasSmsPermission()
                && deviceCanSendSms()
                && !userRepository.getAlertPhone(userId).isEmpty();
    }

    // --------------------------------------------------- Per-user preferences

    public boolean isEnabledByUser(long userId) {
        return prefs.getBoolean(KEY_ENABLED_PREFIX + userId, false);
    }

    public void setEnabledByUser(long userId, boolean enabled) {
        prefs.edit().putBoolean(KEY_ENABLED_PREFIX + userId, enabled).apply();
    }

    /** Whether this user has already seen the one-time "want text alerts?" prompt. */
    public boolean wasPrompted(long userId) {
        return prefs.getBoolean(KEY_PROMPTED_PREFIX + userId, false);
    }

    public void markPrompted(long userId) {
        prefs.edit().putBoolean(KEY_PROMPTED_PREFIX + userId, true).apply();
    }

    // ---------------------------------------------------------------- Sending

    /**
     * Call after any change to an item's quantity or threshold. Sends one text
     * when the item crosses into low stock, and stays quiet while it remains
     * low, so repeated taps on "-" do not spam the user.
     *
     * @param wasLowBefore whether the item was already low before this change
     */
    public LowStockOutcome handleStockChange(long userId, boolean wasLowBefore, InventoryItem item) {
        if (wasLowBefore || !item.isLowStock()) {
            return LowStockOutcome.NOT_LOW;
        }
        String message = appContext.getString(
                R.string.sms_low_stock_message, item.getName(), item.getQuantity());
        return sendText(userId, message) ? LowStockOutcome.TEXT_SENT : LowStockOutcome.IN_APP_ONLY;
    }

    /** Sends a sample alert so the user can confirm the number works. */
    public boolean sendTestText(long userId) {
        return sendText(userId, appContext.getString(R.string.sms_test_message));
    }

    private boolean sendText(long userId, String message) {
        if (!areAlertsActive(userId)) {
            return false;
        }
        String phone = userRepository.getAlertPhone(userId);
        try {
            SmsManager smsManager = appContext.getSystemService(SmsManager.class);
            if (smsManager == null) {
                Log.w(TAG, "No SmsManager on this device; text not sent");
                return false;
            }
            // Android fires this intent once the radio reports success or failure.
            PendingIntent sentIntent = SmsSentReceiver.createSentIntent(appContext);

            // Long item names can push a message past 160 characters; split if needed.
            ArrayList<String> parts = smsManager.divideMessage(message);
            Log.i(TAG, "Sending low-stock text in " + parts.size() + " part(s)");
            if (parts.size() == 1) {
                smsManager.sendTextMessage(phone, null, message, sentIntent, null);
            } else {
                ArrayList<PendingIntent> sentIntents = new ArrayList<>();
                for (int i = 0; i < parts.size(); i++) {
                    sentIntents.add(sentIntent);
                }
                smsManager.sendMultipartTextMessage(phone, null, parts, sentIntents, null);
            }
            return true;
        } catch (SecurityException | IllegalArgumentException e) {
            // Permission revoked mid-session or a malformed number. Fall back to in-app only.
            Log.w(TAG, "Low-stock text was not sent", e);
            return false;
        }
    }
}
