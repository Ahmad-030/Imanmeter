package com.cisneros.imanmeter;

import android.Manifest;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class QiblaActivity extends AppCompatActivity implements SensorEventListener {

    private static final double KAABA_LAT = 21.4225;
    private static final double KAABA_LNG = 39.8262;
    private static final int LOCATION_PERMISSION_CODE = 1001;

    // Default fallback (Faisalabad)
    private double userLat = 31.4504;
    private double userLng = 73.1350;
    private boolean locationAcquired = false;

    private SensorManager sensorManager;
    private Sensor accelerometer, magnetometer;
    private float[] gravity, geomagnetic;
    private float currentDegree = 0f;
    private float qiblaAngle;

    private LinearLayout compassNeedle;
    private TextView tvDegree, tvStatus, tvDeg2;
    private LocationManager locationManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qibla);

        compassNeedle = findViewById(R.id.compassNeedle);
        tvDegree      = findViewById(R.id.tvCompassDegree);
        tvStatus      = findViewById(R.id.tvQiblaStatus);
        tvDeg2        = findViewById(R.id.tvQiblaDegrees);

        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

        // Compute with default first
        updateQiblaAngle();

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            magnetometer  = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        }

        AnimUtils.fadeIn(compassNeedle);
        findViewById(R.id.btnBack).setOnClickListener(v -> AnimUtils.navigateBack(this));

        requestLocationPermission();
    }

    private void requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            startLocationUpdates();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_CODE);
        }
    }

    private void startLocationUpdates() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;

        LocationListener listener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                userLat = location.getLatitude();
                userLng = location.getLongitude();
                locationAcquired = true;
                updateQiblaAngle();
                // Stop updates after first fix
                locationManager.removeUpdates(this);
                Toast.makeText(QiblaActivity.this,
                        "📍 Location found — Qibla updated!", Toast.LENGTH_SHORT).show();
            }
        };

        // Try GPS first, then network
        try {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER,
                    0, 0, listener);
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER,
                    0, 0, listener);

            // Use last known location immediately if available
            Location last = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (last == null)
                last = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (last != null) {
                userLat = last.getLatitude();
                userLng = last.getLongitude();
                locationAcquired = true;
                updateQiblaAngle();
            }
        } catch (Exception e) {
            // fallback silently
        }
    }

    private void updateQiblaAngle() {
        qiblaAngle = (float) calculateQiblaAngle(userLat, userLng, KAABA_LAT, KAABA_LNG);
        String locLabel = locationAcquired
                ? String.format("Qibla: %d° from North  •  GPS ✓", Math.round(qiblaAngle))
                : String.format("Qibla: %d° from North  •  Default location", Math.round(qiblaAngle));
        tvDeg2.setText(locLabel);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startLocationUpdates();
        } else {
            Toast.makeText(this,
                    "Location denied — using default location (Faisalabad)",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
            sensorManager.registerListener(this, magnetometer,  SensorManager.SENSOR_DELAY_GAME);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) gravity = event.values.clone();
        if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) geomagnetic = event.values.clone();

        if (gravity != null && geomagnetic != null) {
            float[] R = new float[9], I = new float[9];
            if (SensorManager.getRotationMatrix(R, I, gravity, geomagnetic)) {
                float[] orientation = new float[3];
                SensorManager.getOrientation(R, orientation);
                float azimuth = (float) Math.toDegrees(orientation[0]);
                azimuth = (azimuth + 360) % 360;

                float targetDeg = -(azimuth - qiblaAngle);
                RotateAnimation anim = new RotateAnimation(
                        currentDegree, targetDeg,
                        Animation.RELATIVE_TO_SELF, 0.5f,
                        Animation.RELATIVE_TO_SELF, 0.5f);
                anim.setDuration(250);
                anim.setFillAfter(true);
                compassNeedle.startAnimation(anim);
                currentDegree = targetDeg;

                tvDegree.setText(Math.round(azimuth) + "°");

                float diff = Math.abs((azimuth - qiblaAngle + 360) % 360);
                if (diff < 10 || diff > 350)
                    tvStatus.setText("🕌  Facing Qibla! Allahu Akbar");
                else if (diff < 30 || diff > 330)
                    tvStatus.setText("🧭  Almost there — adjust slightly");
                else
                    tvStatus.setText("🔄  Rotate to find the Qibla");
            }
        }
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    private double calculateQiblaAngle(double lat1, double lon1, double lat2, double lon2) {
        double lat1R = Math.toRadians(lat1), lat2R = Math.toRadians(lat2);
        double dLon  = Math.toRadians(lon2 - lon1);
        double y = Math.sin(dLon) * Math.cos(lat2R);
        double x = Math.cos(lat1R) * Math.sin(lat2R)
                - Math.sin(lat1R) * Math.cos(lat2R) * Math.cos(dLon);
        double angle = Math.toDegrees(Math.atan2(y, x));
        return (angle + 360) % 360;
    }
}