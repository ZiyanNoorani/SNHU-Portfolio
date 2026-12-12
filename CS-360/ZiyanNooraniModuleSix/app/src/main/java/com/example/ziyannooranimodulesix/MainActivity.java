package com.example.ziyannooranimodulesix;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

/**
 * Module Six: reads the ambient light sensor through SensorManager and shows
 * each new value on screen and in Logcat (tag "LightSensorApp").
 *
 * <p>Testing in the emulator: Extended Controls > Virtual sensors >
 * Additional sensors > Light. Moving the slider changes the value the sensor
 * reports, which triggers onSensorChanged().</p>
 */
public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private static final String TAG = "LightSensorApp";

    private SensorManager sensorManager;
    private Sensor lightSensor;

    private TextView sensorInfoText;
    private TextView luxValueText;
    private TextView lightLevelText;
    private TextView updateCountText;

    /** Last value shown, so repeated identical events do not count as changes. */
    private float lastLux = Float.NaN;
    private int changeCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        applySystemBarPadding();

        sensorInfoText = findViewById(R.id.sensorInfoText);
        luxValueText = findViewById(R.id.luxValueText);
        lightLevelText = findViewById(R.id.lightLevelText);
        updateCountText = findViewById(R.id.updateCountText);

        // Step 1: get the system SensorManager service.
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        // Step 2: ask SensorManager for the default light sensor.
        // getDefaultSensor() returns null when the device has no such sensor.
        lightSensor = (sensorManager != null)
                ? sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
                : null;

        if (lightSensor == null) {
            Log.w(TAG, "No light sensor found on this device.");
            sensorInfoText.setText(R.string.no_sensor);
            luxValueText.setText(null);
            return;
        }

        sensorInfoText.setText(getString(R.string.sensor_info,
                lightSensor.getName(),
                lightSensor.getVendor(),
                lightSensor.getMaximumRange()));
        updateCountText.setText(getString(R.string.update_count, changeCount));
        Log.i(TAG, "Light sensor found: " + lightSensor.getName()
                + " (max range " + lightSensor.getMaximumRange() + " lx)");
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Step 3: register for updates only while the activity is visible.
        if (lightSensor != null) {
            sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
            Log.d(TAG, "Listener registered.");
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Step 4: unregister so the sensor does not keep draining the battery.
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
            Log.d(TAG, "Listener unregistered.");
        }
    }

    /**
     * Called by SensorManager each time the light sensor reports a value.
     * A good breakpoint spot is the line that reads event.values[0].
     */
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_LIGHT) {
            return;
        }

        // Read: the light sensor puts illuminance in lux at index 0.
        float lux = event.values[0];

        if (Float.compare(lux, lastLux) == 0) {
            return; // Same value as last time; nothing new to show.
        }
        lastLux = lux;
        changeCount++;

        LightLevel level = LightLevel.fromLux(lux);

        // Set: write the new value to the screen.
        luxValueText.setText(getString(R.string.lux_value, lux));
        lightLevelText.setText(level.getLabelRes());
        updateCountText.setText(getString(R.string.update_count, changeCount));

        // And to the console (Logcat).
        Log.d(TAG, String.format(Locale.US,
                "Light changed to %.1f lx (%s), change #%d, thread=%s",
                lux, level.name(), changeCount, Thread.currentThread().getName()));
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        Log.d(TAG, "Accuracy changed for " + sensor.getName() + ": " + accuracy);
    }

    /** Keeps content clear of the status and navigation bars (edge-to-edge). */
    private void applySystemBarPadding() {
        final int basePadding = getResources().getDimensionPixelSize(R.dimen.screen_padding);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left + basePadding, systemBars.top + basePadding,
                    systemBars.right + basePadding, systemBars.bottom + basePadding);
            return insets;
        });
    }
}
