package com.burgaynet.imanmeter;

import android.content.Context;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class TasbeehActivity extends AppCompatActivity {

    private static final String[][] DHIKR = {
        {"subhanallah",   "سُبْحَانَ ٱللَّٰهِ",   "Glory be to Allah",      "33"},
        {"alhamdulillah", "ٱلْحَمْدُ لِلَّٰهِ",  "All praise to Allah",    "33"},
        {"allahuakbar",   "ٱللَّٰهُ أَكْبَرُ",    "Allah is the Greatest",  "34"},
        {"lailaha",       "لَآ إِلَٰهَ إِلَّا ٱللَّٰهُ", "There is no god but Allah", "100"},
        {"astaghfirullah","أَسْتَغْفِرُ ٱللَّٰهَ",  "I seek forgiveness",    "100"},
    };

    private int currentDhikr = 0;
    private PrefManager pref;
    private TextView tvCount, tvArabic, tvMeaning, tvTarget, tvTotal;
    private LinearLayout llDots, llSelector;
    private Vibrator vibrator;
    private int sessionTotal = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasbeeh);

        pref      = new PrefManager(this);
        vibrator  = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        tvCount   = findViewById(R.id.tvCount);
        tvArabic  = findViewById(R.id.tvArabicText);
        tvMeaning = findViewById(R.id.tvDhikrMeaning);
        tvTarget  = findViewById(R.id.tvTargetLabel);
        tvTotal   = findViewById(R.id.tvTotalSession);
        llDots    = findViewById(R.id.llDots);
        llSelector= findViewById(R.id.llDhikrSelector);

        buildSelector();
        loadDhikr(0);
        AnimUtils.scaleIn(tvCount);

        findViewById(R.id.btnTasbeeh).setOnClickListener(v -> onTap());
        findViewById(R.id.btnReset).setOnClickListener(v -> resetCurrent());
        findViewById(R.id.btnResetAll).setOnClickListener(v -> resetAll());
        findViewById(R.id.btnBack).setOnClickListener(v -> AnimUtils.navigateBack(this));
    }

    private void buildSelector() {
        llSelector.removeAllViews();
        String[] labels = {"SubhanAllah", "Alhamdulillah", "AllahuAkbar", "La Ilaha", "Astaghfirullah"};
        int dp8 = dp(8); int dp12 = dp(12); int dp6 = dp(6);
        for (int i = 0; i < DHIKR.length; i++) {
            final int idx = i;
            TextView chip = new TextView(this);
            chip.setText(labels[i]);
            chip.setTextSize(13f);
            chip.setPadding(dp12, dp6, dp12, dp6);
            chip.setBackground(getDrawable(i == currentDhikr
                    ? R.drawable.tasbeeh_selector_active : R.drawable.tasbeeh_selector_bg));
            chip.setTextColor(getResources().getColor(i == currentDhikr ? R.color.bg_main : R.color.white, null));
            chip.setTypeface(null, android.graphics.Typeface.BOLD);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(dp8);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> { currentDhikr = idx; buildSelector(); loadDhikr(idx); });
            llSelector.addView(chip);
        }
    }

    private void loadDhikr(int idx) {
        String key = DHIKR[idx][0];
        int count = pref.getTasbeehCount(key);
        tvArabic.setText(DHIKR[idx][1]);
        tvMeaning.setText(DHIKR[idx][2]);
        tvTarget.setText("Target: " + DHIKR[idx][3]);
        tvCount.setText(String.valueOf(count));
        AnimUtils.fadeIn(tvArabic);
        buildDots(count, Integer.parseInt(DHIKR[idx][3]));
    }

    private void onTap() {
        String key = DHIKR[currentDhikr][0];
        int count = pref.getTasbeehCount(key) + 1;
        pref.setTasbeehCount(key, count);
        sessionTotal++;
        tvCount.setText(String.valueOf(count));
        tvTotal.setText("Total: " + sessionTotal);

        // Haptic feedback
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(30);
        }

        // Bounce animation on count
        tvCount.animate().scaleX(1.15f).scaleY(1.15f).setDuration(80)
                .withEndAction(() -> tvCount.animate().scaleX(1f).scaleY(1f).setDuration(80).start()).start();

        int target = Integer.parseInt(DHIKR[currentDhikr][3]);
        buildDots(count, target);

        if (count == target) {
            tvCount.animate().alpha(0f).setDuration(150)
                    .withEndAction(() -> {
                        tvCount.setText("✓");
                        tvCount.animate().alpha(1f).scaleX(1.2f).scaleY(1.2f).setDuration(300)
                                .withEndAction(() -> tvCount.animate().scaleX(1f).scaleY(1f).setDuration(200).start()).start();
                    }).start();
            if (vibrator != null) vibrator.vibrate(new long[]{0, 80, 60, 80, 60, 150}, -1);
        }
    }

    private void resetCurrent() {
        pref.setTasbeehCount(DHIKR[currentDhikr][0], 0);
        tvCount.setText("0");
        tvCount.animate().scaleX(0.8f).scaleY(0.8f).setDuration(100)
                .withEndAction(() -> tvCount.animate().scaleX(1f).scaleY(1f).setDuration(200).start()).start();
        buildDots(0, Integer.parseInt(DHIKR[currentDhikr][3]));
        Toast.makeText(this, "Reset!", Toast.LENGTH_SHORT).show();
    }

    private void resetAll() {
        pref.resetAllTasbeeh();
        sessionTotal = 0;
        tvTotal.setText("Total: 0");
        loadDhikr(currentDhikr);
        Toast.makeText(this, "All counters reset.", Toast.LENGTH_SHORT).show();
    }

    private void buildDots(int count, int target) {
        llDots.removeAllViews();
        int slots = Math.min(target, 33);
        int filled = Math.min(count % (target == 0 ? 1 : target), slots);
        if (count >= target && target > 0) filled = slots;
        int dp8 = dp(8); int dp6 = dp(6);
        for (int i = 0; i < slots; i++) {
            View dot = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp8, dp8);
            lp.setMargins(3, 0, 3, 0);
            dot.setLayoutParams(lp);
            dot.setBackground(getDrawable(i < filled
                    ? R.drawable.calendar_event_dot : R.drawable.divider_dot));
            llDots.addView(dot);
        }
    }

    private void buildDividerDot() {}

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
}
