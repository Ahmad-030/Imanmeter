package com.burgaynet.imanmeter;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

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

    public static void animateCards(View... views) {
        int delay = 80;
        for (int i = 0; i < views.length; i++) {
            slideUp(views[i], i * delay);
        }
    }
}
