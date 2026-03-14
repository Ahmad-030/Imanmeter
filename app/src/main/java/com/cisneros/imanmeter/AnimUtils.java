package com.cisneros.imanmeter;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

public class AnimUtils {

    public static void navigateTo(Activity from, Class<?> to) {
        from.startActivity(new Intent(from, to));
        from.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    public static void navigateBack(Activity activity) {
        activity.finish();
        activity.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    public static void fadeIn(View view) {
        Animation anim = AnimationUtils.loadAnimation(view.getContext(), R.anim.fade_in);
        view.startAnimation(anim);
    }

    public static void slideUp(View view, long delayMs) {
        Animation anim = AnimationUtils.loadAnimation(view.getContext(), R.anim.item_slide_up);
        anim.setStartOffset(delayMs);
        view.startAnimation(anim);
    }

    public static void scaleIn(View view) {
        Animation anim = AnimationUtils.loadAnimation(view.getContext(), R.anim.scale_in);
        view.startAnimation(anim);
    }

    /** Staggered entrance for multiple views */
    public static void animateCards(View... views) {
        for (int i = 0; i < views.length; i++) {
            slideUp(views[i], i * 70L);
        }
    }

    /** Bounce scale on tap feedback */
    public static void bounceTap(View view) {
        view.animate()
                .scaleX(0.92f).scaleY(0.92f)
                .setDuration(80)
                .withEndAction(() -> view.animate()
                        .scaleX(1f).scaleY(1f)
                        .setDuration(160)
                        .setInterpolator(new OvershootInterpolator(2f))
                        .start())
                .start();
    }

    /** Soft pop for checkmark confirms */
    public static void popIn(View view) {
        view.setScaleX(0f);
        view.setScaleY(0f);
        view.animate()
                .scaleX(1f).scaleY(1f)
                .setDuration(320)
                .setInterpolator(new OvershootInterpolator(1.8f))
                .start();
    }

    /** Shake for error feedback */
    public static void shake(View view) {
        view.animate().translationX(-18f).setDuration(60)
                .withEndAction(() -> view.animate().translationX(18f).setDuration(60)
                .withEndAction(() -> view.animate().translationX(-12f).setDuration(50)
                .withEndAction(() -> view.animate().translationX(12f).setDuration(50)
                .withEndAction(() -> view.animate().translationX(0f).setDuration(50).start())
                .start()).start()).start()).start();
    }

    /** Pulse glow effect for counters */
    public static void pulseGlow(View view) {
        view.animate()
                .scaleX(1.12f).scaleY(1.12f)
                .setDuration(100)
                .withEndAction(() -> view.animate()
                        .scaleX(1f).scaleY(1f)
                        .setDuration(180)
                        .setInterpolator(new DecelerateInterpolator())
                        .start())
                .start();
    }

    /** Slide down from top for toast-like elements */
    public static void slideDown(View view) {
        view.setTranslationY(-60f);
        view.setAlpha(0f);
        view.animate()
                .translationY(0f).alpha(1f)
                .setDuration(400)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }
}
