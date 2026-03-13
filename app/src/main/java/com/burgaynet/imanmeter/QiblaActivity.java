package com.burgaynet.imanmeter;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class QiblaActivity extends AppCompatActivity implements SensorEventListener {

    // Kaaba coordinates
    private static final double KAABA_LAT = 21.4225;
    private static final double KAABA_LNG = 39.8262;

    // Faisalabad, Pakistan (user's location as default)
    private static final double USER_LAT = 31.4504;
    private static final double USER_LNG = 73.1350;

    private SensorManager sensorManager;
    private Sensor accelerometer, magnetometer;
    private float[] gravity, geomagnetic;
    private float currentDegree = 0f;
    private float qiblaAngle;

    private LinearLayout compassNeedle;
    private TextView tvDegree, tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qibla);

        compassNeedle = findViewById(R.id.compassNeedle);
        tvDegree      = findViewById(R.id.tvCompassDegree);
        tvStatus      = findViewById(R.id.tvQiblaStatus);
        TextView tvDeg2 = findViewById(R.id.tvQiblaDegrees);

        // Calculate Qibla direction
        qiblaAngle = (float) calculateQiblaAngle(USER_LAT, USER_LNG, KAABA_LAT, KAABA_LNG);
        tvDeg2.setText("Qibla angle: " + Math.round(qiblaAngle) + "° from North");

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            magnetometer  = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        }

        AnimUtils.fadeIn(compassNeedle);
        findViewById(R.id.btnBack).setOnClickListener(v -> AnimUtils.navigateBack(this));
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

                // Needle should point to Qibla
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

                // Direction feedback
                float diff = Math.abs((azimuth - qiblaAngle + 360) % 360);
                if (diff < 10 || diff > 350) {
                    tvStatus.setText("🕌  Facing Qibla! Allahu Akbar");
                } else if (diff < 30 || diff > 330) {
                    tvStatus.setText("🧭  Almost there — adjust slightly");
                } else {
                    tvStatus.setText("🔄  Rotate to find the Qibla");
                }
            }
        }
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    private double calculateQiblaAngle(double lat1, double lon1, double lat2, double lon2) {
        double lat1R = Math.toRadians(lat1), lat2R = Math.toRadians(lat2);
        double dLon  = Math.toRadians(lon2 - lon1);
        double y = Math.sin(dLon) * Math.cos(lat2R);
        double x = Math.cos(lat1R) * Math.sin(lat2R) - Math.sin(lat1R) * Math.cos(lat2R) * Math.cos(dLon);
        double angle = Math.toDegrees(Math.atan2(y, x));
        return (angle + 360) % 360;
    }
}
