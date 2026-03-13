package com.burgaynet.imanmeter;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Animate elements in sequence
        TextView emoji   = findViewById(R.id.tvSplashEmoji);
        TextView title   = findViewById(R.id.tvSplashTitle);
        TextView tagline = findViewById(R.id.tvSplashTagline);
        TextView version = findViewById(R.id.tvSplashVersion);

        emoji.setAlpha(0f);   title.setAlpha(0f);
        tagline.setAlpha(0f); version.setAlpha(0f);

        emoji.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(600).start();
        new Handler(Looper.getMainLooper()).postDelayed(() ->
            title.animate().alpha(1f).translationY(0).setDuration(500).start(), 300);
        new Handler(Looper.getMainLooper()).postDelayed(() ->
            tagline.animate().alpha(1f).translationY(0).setDuration(500).start(), 600);
        new Handler(Looper.getMainLooper()).postDelayed(() ->
            version.animate().alpha(1f).setDuration(400).start(), 900);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            PrefManager pref = new PrefManager(this);
            Class<?> dest = pref.isFirstLaunch() ? GetStartedActivity.class : MenuActivity.class;
            AnimUtils.navigateTo(this, dest);
            finish();
        }, 2200);
    }
}
