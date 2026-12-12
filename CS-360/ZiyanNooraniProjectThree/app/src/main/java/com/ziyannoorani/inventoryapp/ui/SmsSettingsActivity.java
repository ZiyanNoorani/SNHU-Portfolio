package com.ziyannoorani.inventoryapp.ui;

import android.Manifest;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.ziyannoorani.inventoryapp.R;
import com.ziyannoorani.inventoryapp.auth.SessionManager;
import com.ziyannoorani.inventoryapp.data.UserRepository;
import com.ziyannoorani.inventoryapp.notify.SmsAlertManager;
import com.ziyannoorani.inventoryapp.util.InsetsHelper;

/**
 * Lets the user turn low-stock text alerts on or off. Turning them on asks
 * Android for the SEND_SMS permission. If the user says no, alerts stay off
 * and every other feature keeps working.
 */
public class SmsSettingsActivity extends AppCompatActivity {

    private static final String STATE_PERMANENTLY_DENIED = "permanently_denied";

    private SmsAlertManager smsAlertManager;
    private UserRepository userRepository;
    private long userId;

    private TextInputLayout phoneLayout;
    private TextInputEditText phoneInput;
    private TextView statusText;
    private Button toggleButton;
    private Button testButton;
    private Button openSettingsButton;

    /** True once the user has denied the permission and ticked "don't ask again". */
    private boolean permanentlyDenied;

    // Must be registered before the activity starts, so it is a field, not a local.
    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    this::onPermissionResult);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sms_settings);
        InsetsHelper.padForSystemBars(findViewById(R.id.sms_root));
        setUpToolbar();

        smsAlertManager = new SmsAlertManager(this);
        userRepository = new UserRepository(this);
        userId = new SessionManager(this).getUserId();

        phoneLayout = findViewById(R.id.phone_layout);
        phoneInput = findViewById(R.id.phone_input);
        statusText = findViewById(R.id.sms_status_text);
        toggleButton = findViewById(R.id.toggle_alerts_button);
        testButton = findViewById(R.id.send_test_button);
        openSettingsButton = findViewById(R.id.open_settings_button);

        if (savedInstanceState == null) {
            phoneInput.setText(userRepository.getAlertPhone(userId));
        } else {
            permanentlyDenied = savedInstanceState.getBoolean(STATE_PERMANENTLY_DENIED);
        }

        toggleButton.setOnClickListener(v -> onToggleClicked());
        testButton.setOnClickListener(v -> sendTestText());
        openSettingsButton.setOnClickListener(v -> openAppSettings());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // The user may have changed the permission in system settings while away.
        if (smsAlertManager.hasSmsPermission()) {
            permanentlyDenied = false;
        }
        refreshUi();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_PERMANENTLY_DENIED, permanentlyDenied);
    }

    // ---------------------------------------------------------------- Actions

    private void onToggleClicked() {
        if (smsAlertManager.areAlertsActive(userId)) {
            smsAlertManager.setEnabledByUser(userId, false);
            refreshUi();
            return;
        }
        enableAlerts();
    }

    /** Saves the phone number, then asks for SEND_SMS if the app does not have it yet. */
    private void enableAlerts() {
        phoneLayout.setError(null);
        String phone = readPhone();
        if (!Patterns.PHONE.matcher(phone).matches()) {
            phoneLayout.setError(getString(R.string.error_phone_invalid));
            return;
        }
        userRepository.setAlertPhone(userId, phone);

        if (!smsAlertManager.deviceCanSendSms()) {
            smsAlertManager.setEnabledByUser(userId, false);
            refreshUi();
            return;
        }

        if (smsAlertManager.hasSmsPermission()) {
            smsAlertManager.setEnabledByUser(userId, true);
            Toast.makeText(this, R.string.sms_alerts_turned_on, Toast.LENGTH_SHORT).show();
            refreshUi();
        } else if (shouldShowRequestPermissionRationale(Manifest.permission.SEND_SMS)) {
            // The user said no once already; explain why before asking again.
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.sms_rationale_title)
                    .setMessage(R.string.sms_rationale_message)
                    .setNegativeButton(R.string.action_not_now, null)
                    .setPositiveButton(R.string.action_continue,
                            (dialog, which) -> permissionLauncher.launch(Manifest.permission.SEND_SMS))
                    .show();
        } else {
            permissionLauncher.launch(Manifest.permission.SEND_SMS);
        }
    }

    /** Called with the user's answer to the system permission dialog. */
    private void onPermissionResult(boolean granted) {
        smsAlertManager.setEnabledByUser(userId, granted);
        if (granted) {
            permanentlyDenied = false;
            Toast.makeText(this, R.string.sms_alerts_turned_on, Toast.LENGTH_SHORT).show();
        } else {
            // When Android stops showing the dialog, only system settings can grant it.
            permanentlyDenied = !shouldShowRequestPermissionRationale(Manifest.permission.SEND_SMS);
            Toast.makeText(this, R.string.sms_permission_denied, Toast.LENGTH_LONG).show();
        }
        refreshUi();
    }

    private void sendTestText() {
        boolean sent = smsAlertManager.sendTestText(userId);
        Toast.makeText(this, sent ? R.string.sms_test_sent : R.string.sms_test_failed,
                Toast.LENGTH_SHORT).show();
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", getPackageName(), null));
        startActivity(intent);
    }

    // --------------------------------------------------------------------- UI

    /** Updates the status line and buttons to match the current state. */
    private void refreshUi() {
        boolean active = smsAlertManager.areAlertsActive(userId);

        if (!smsAlertManager.deviceCanSendSms()) {
            statusText.setText(R.string.sms_status_no_telephony);
        } else if (active) {
            statusText.setText(getString(R.string.sms_status_on, userRepository.getAlertPhone(userId)));
        } else if (!smsAlertManager.hasSmsPermission() && permanentlyDenied) {
            statusText.setText(R.string.sms_status_blocked);
        } else {
            statusText.setText(R.string.sms_status_off);
        }

        toggleButton.setEnabled(smsAlertManager.deviceCanSendSms());
        toggleButton.setText(active ? R.string.action_turn_off_alerts : R.string.action_turn_on_alerts);
        testButton.setEnabled(active);
        openSettingsButton.setVisibility(
                permanentlyDenied && !smsAlertManager.hasSmsPermission() ? View.VISIBLE : View.GONE);
    }

    private String readPhone() {
        Editable text = phoneInput.getText();
        return text == null ? "" : text.toString().trim();
    }

    private void setUpToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
