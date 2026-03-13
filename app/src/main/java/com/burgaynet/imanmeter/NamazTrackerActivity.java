package com.burgaynet.imanmeter;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class NamazTrackerActivity extends AppCompatActivity {

    private CheckBox cbFajr, cbDhuhr, cbAsr, cbMaghrib, cbIsha;
    private TextView tvProgress;
    private View progressBar;
    private PrefManager pref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_namaz_tracker);
        pref = new PrefManager(this);

        cbFajr    = findViewById(R.id.cbFajr);
        cbDhuhr   = findViewById(R.id.cbDhuhr);
        cbAsr     = findViewById(R.id.cbAsr);
        cbMaghrib = findViewById(R.id.cbMaghrib);
        cbIsha    = findViewById(R.id.cbIsha);
        tvProgress = findViewById(R.id.tvProgress);
        progressBar = findViewById(R.id.progressBar);
        Button btnSave = findViewById(R.id.btnSaveNamaz);
        TextView btnBack = findViewById(R.id.btnBack);
        TextView tvDate = findViewById(R.id.tvDate);

        tvDate.setText(PrefManager.displayDate());

        cbFajr.setChecked(pref.getNamazState("fajr"));
        cbDhuhr.setChecked(pref.getNamazState("dhuhr"));
        cbAsr.setChecked(pref.getNamazState("asr"));
        cbMaghrib.setChecked(pref.getNamazState("maghrib"));
        cbIsha.setChecked(pref.getNamazState("isha"));

        // Animate rows in
        LinearLayout rowFajr    = findViewById(R.id.rowFajr);
        LinearLayout rowDhuhr   = findViewById(R.id.rowDhuhr);
        LinearLayout rowAsr     = findViewById(R.id.rowAsr);
        LinearLayout rowMaghrib = findViewById(R.id.rowMaghrib);
        LinearLayout rowIsha    = findViewById(R.id.rowIsha);
        AnimUtils.animateCards(rowFajr, rowDhuhr, rowAsr, rowMaghrib, rowIsha);

        rowFajr.setOnClickListener(v    -> { cbFajr.setChecked(!cbFajr.isChecked());       updateProgress(); });
        rowDhuhr.setOnClickListener(v   -> { cbDhuhr.setChecked(!cbDhuhr.isChecked());     updateProgress(); });
        rowAsr.setOnClickListener(v     -> { cbAsr.setChecked(!cbAsr.isChecked());         updateProgress(); });
        rowMaghrib.setOnClickListener(v -> { cbMaghrib.setChecked(!cbMaghrib.isChecked()); updateProgress(); });
        rowIsha.setOnClickListener(v    -> { cbIsha.setChecked(!cbIsha.isChecked());       updateProgress(); });

        cbFajr.setOnCheckedChangeListener((b, c)    -> updateProgress());
        cbDhuhr.setOnCheckedChangeListener((b, c)   -> updateProgress());
        cbAsr.setOnCheckedChangeListener((b, c)     -> updateProgress());
        cbMaghrib.setOnCheckedChangeListener((b, c) -> updateProgress());
        cbIsha.setOnCheckedChangeListener((b, c)    -> updateProgress());

        updateProgress();

        btnSave.setOnClickListener(v -> {
            pref.saveNamaz(cbFajr.isChecked(), cbDhuhr.isChecked(),
                    cbAsr.isChecked(), cbMaghrib.isChecked(), cbIsha.isChecked());
            pref.updateStreak();
            Toast.makeText(this, "Namaz saved! BarakAllahu Feek 🕌", Toast.LENGTH_SHORT).show();
            AnimUtils.navigateBack(this);
        });
        btnBack.setOnClickListener(v -> AnimUtils.navigateBack(this));
    }

    private void updateProgress() {
        int count = 0;
        if (cbFajr.isChecked())    count++;
        if (cbDhuhr.isChecked())   count++;
        if (cbAsr.isChecked())     count++;
        if (cbMaghrib.isChecked()) count++;
        if (cbIsha.isChecked())    count++;
        tvProgress.setText(count + " / 5 Prayers Completed Today");
        // Animate progress bar
        progressBar.animate().scaleX(count / 5f).setDuration(400).start();
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) progressBar.getLayoutParams();
        lp.weight = count;
        progressBar.setLayoutParams(lp);
        View spacer = ((LinearLayout) progressBar.getParent()).getChildAt(1);
        LinearLayout.LayoutParams slp = (LinearLayout.LayoutParams) spacer.getLayoutParams();
        slp.weight = 5 - count;
        spacer.setLayoutParams(slp);
    }
}
