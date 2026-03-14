package com.cisneros.imanmeter;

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

        TextView emoji   = findViewById(R.id.tvSplashEmoji);
        TextView title   = findViewById(R.id.tvSplashTitle);
        TextView tagline = findViewById(R.id.tvSplashTagline);
        View glowRing    = findViewById(R.id.tvSplashEmoji).getRootView()
                           .findViewWithTag("glow"); // safe null – graceful fallback

        // Emoji entrance with bounce scale
        emoji.setAlpha(0f);
        emoji.setScaleX(0f);
        emoji.setScaleY(0f);
        emoji.animate()
                .alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(700)
                .setInterpolator(new android.view.animation.OvershootInterpolator(1.2f))
                .start();

        // Pulsing glow on emoji (repeating breathe)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startBreathePulse(emoji);
        }, 800);

        // Title slide up
        title.setAlpha(0f);
        title.setTranslationY(40f);
        new Handler(Looper.getMainLooper()).postDelayed(() ->
            title.animate()
                    .alpha(1f).translationY(0f)
                    .setDuration(550)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator())
                    .start(), 350);

        // Tagline fade
        tagline.setAlpha(0f);
        tagline.setTranslationY(20f);
        new Handler(Looper.getMainLooper()).postDelayed(() ->
            tagline.animate()
                    .alpha(1f).translationY(0f)
                    .setDuration(500)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator())
                    .start(), 650);

        // Navigate after 2400ms
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            PrefManager pref = new PrefManager(this);
            Class<?> dest = pref.isFirstLaunch() ? GetStartedActivity.class : MenuActivity.class;
            AnimUtils.navigateTo(this, dest);
            finish();
        }, 2400);
    }

    private void startBreathePulse(View view) {
        view.animate()
                .scaleX(1.08f).scaleY(1.08f)
                .setDuration(900)
                .withEndAction(() -> view.animate()
                        .scaleX(1f).scaleY(1f)
                        .setDuration(900)
                        .withEndAction(() -> startBreathePulse(view))
                        .start())
                .start();
    }
}
