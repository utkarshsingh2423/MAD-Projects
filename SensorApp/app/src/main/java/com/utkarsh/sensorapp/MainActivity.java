package com.utkarsh.sensorapp;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometerSensor;
    private Sensor lightSensor;
    private Sensor proximitySensor;

    private TextView accelerometerValueText;
    private TextView accelerometerStatusText;
    private TextView lightValueText;
    private TextView lightStatusText;
    private TextView proximityValueText;
    private TextView proximityStatusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeViews();
        initializeSensors();
    }

    private void initializeViews() {
        accelerometerValueText = findViewById(R.id.accelerometerValue);
        accelerometerStatusText = findViewById(R.id.accelerometerStatus);
        lightValueText = findViewById(R.id.lightValue);
        lightStatusText = findViewById(R.id.lightStatus);
        proximityValueText = findViewById(R.id.proximityValue);
        proximityStatusText = findViewById(R.id.proximityStatus);
    }

    private void initializeSensors() {
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);

        if (sensorManager != null) {
            accelerometerSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
            proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        }

        updateSensorAvailabilityStatus();
    }

    private void updateSensorAvailabilityStatus() {
        if (accelerometerSensor == null) {
            accelerometerStatusText.setText(R.string.sensor_not_available);
            accelerometerValueText.setText(R.string.no_data);
        } else {
            accelerometerStatusText.setText(R.string.sensor_active);
        }

        if (lightSensor == null) {
            lightStatusText.setText(R.string.sensor_not_available);
            lightValueText.setText(R.string.no_data);
        } else {
            lightStatusText.setText(R.string.sensor_active);
        }

        if (proximitySensor == null) {
            proximityStatusText.setText(R.string.sensor_not_available);
            proximityValueText.setText(R.string.no_data);
        } else {
            proximityStatusText.setText(R.string.sensor_active);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerSensors();
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterSensors();
    }

    private void registerSensors() {
        if (sensorManager == null) {
            return;
        }

        if (accelerometerSensor != null) {
            sensorManager.registerListener(this, accelerometerSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }

        if (lightSensor != null) {
            sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }

        if (proximitySensor != null) {
            sensorManager.registerListener(this, proximitySensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    private void unregisterSensors() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            String value = getString(R.string.accelerometer_format, x, y, z);
            accelerometerValueText.setText(value);
        } else if (event.sensor.getType() == Sensor.TYPE_LIGHT) {
            float light = event.values[0];
            String value = getString(R.string.light_format, light);
            lightValueText.setText(value);
        } else if (event.sensor.getType() == Sensor.TYPE_PROXIMITY) {
            float distance = event.values[0];
            String value = getString(R.string.proximity_format, distance);
            proximityValueText.setText(value);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Accuracy changes can be handled here if needed
    }
}
