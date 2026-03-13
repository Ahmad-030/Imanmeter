package com.burgaynet.imanmeter;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        TextView tvDate       = findViewById(R.id.tvDate);
        TextView tvHijri      = findViewById(R.id.tvHijriDate);
        TextView tvScore      = findViewById(R.id.tvDailyScore);
        TextView tvStreak     = findViewById(R.id.tvStreak);
        TextView tvNamazCount = findViewById(R.id.tvNamazCount);
        TextView tvSunnahCount= findViewById(R.id.tvSunnahCount);

        tvDate.setText(PrefManager.displayDate());
        int[] hijri = HijriCalendar.todayHijri();
        tvHijri.setText(HijriCalendar.shortHijri(hijri));

        LinearLayout cardNamaz     = findViewById(R.id.cardNamaz);
        LinearLayout cardSunnah    = findViewById(R.id.cardSunnah);
        LinearLayout cardTasbeeh   = findViewById(R.id.cardTasbeeh);
        LinearLayout cardQibla     = findViewById(R.id.cardQibla);
        LinearLayout cardCalendar  = findViewById(R.id.cardCalendar);
        LinearLayout cardScore     = findViewById(R.id.cardScore);
        LinearLayout cardAddSunnah = findViewById(R.id.cardAddSunnah);
        LinearLayout cardReflection= findViewById(R.id.cardReflection);
        LinearLayout cardTips      = findViewById(R.id.cardTips);
        LinearLayout cardAbout     = findViewById(R.id.cardAbout);

        // Staggered card animations
        AnimUtils.animateCards(cardNamaz, cardSunnah, cardTasbeeh,
                cardQibla, cardCalendar, cardScore,
                cardAddSunnah, cardReflection, cardTips, cardAbout);

        cardNamaz.setOnClickListener(v      -> AnimUtils.navigateTo(this, NamazTrackerActivity.class));
        cardSunnah.setOnClickListener(v     -> AnimUtils.navigateTo(this, ChecklistActivity.class));
        cardTasbeeh.setOnClickListener(v    -> AnimUtils.navigateTo(this, TasbeehActivity.class));
        cardQibla.setOnClickListener(v      -> AnimUtils.navigateTo(this, QiblaActivity.class));
        cardCalendar.setOnClickListener(v   -> AnimUtils.navigateTo(this, IslamicCalendarActivity.class));
        cardScore.setOnClickListener(v      -> AnimUtils.navigateTo(this, ScoreActivity.class));
        cardAddSunnah.setOnClickListener(v  -> AnimUtils.navigateTo(this, AddSunnahActivity.class));
        cardReflection.setOnClickListener(v -> AnimUtils.navigateTo(this, ReflectionActivity.class));
        cardTips.setOnClickListener(v       -> AnimUtils.navigateTo(this, TipsActivity.class));
        cardAbout.setOnClickListener(v      -> AnimUtils.navigateTo(this, AboutActivity.class));

        updateStats(tvScore, tvStreak, tvNamazCount, tvSunnahCount);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStats(
            findViewById(R.id.tvDailyScore), findViewById(R.id.tvStreak),
            findViewById(R.id.tvNamazCount), findViewById(R.id.tvSunnahCount));
    }

    private void updateStats(TextView tvScore, TextView tvStreak, TextView tvNamaz, TextView tvSunnah) {
        PrefManager p = new PrefManager(this);
        int namaz = p.getNamazCount(), sunnah = p.getSunnahScore();
        tvScore.setText("Score: " + (namaz + sunnah));
        tvStreak.setText("Streak: " + p.getStreak());
        tvNamaz.setText(namaz + " / 5");
        tvSunnah.setText(sunnah + " / 6");
    }

    @Override public void onBackPressed() { super.onBackPressed(); }
}
