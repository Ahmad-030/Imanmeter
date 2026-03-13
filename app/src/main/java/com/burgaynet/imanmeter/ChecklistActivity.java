package com.burgaynet.imanmeter;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
public class ChecklistActivity extends AppCompatActivity {
    private CheckBox cbMorning, cbQuran, cbSunnah, cbSmile, cbCharity, cbEvening;
    private TextView tvProgress;
    private PrefManager pref;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checklist);
        pref = new PrefManager(this);
        cbMorning = findViewById(R.id.cbMorningDhikr); cbQuran = findViewById(R.id.cbQuran);
        cbSunnah  = findViewById(R.id.cbSunnahPrayer); cbSmile = findViewById(R.id.cbSmile);
        cbCharity = findViewById(R.id.cbCharity);      cbEvening = findViewById(R.id.cbEveningDhikr);
        tvProgress = findViewById(R.id.tvChecklistProgress);
        cbMorning.setChecked(pref.getSunnahCheck("cb_morning"));
        cbQuran.setChecked(pref.getSunnahCheck("cb_quran"));
        cbSunnah.setChecked(pref.getSunnahCheck("cb_sunnahprayer"));
        cbSmile.setChecked(pref.getSunnahCheck("cb_smile"));
        cbCharity.setChecked(pref.getSunnahCheck("cb_charity"));
        cbEvening.setChecked(pref.getSunnahCheck("cb_evening"));
        updateProgress();
        cbMorning.setOnCheckedChangeListener((b,c)->updateProgress());
        cbQuran.setOnCheckedChangeListener((b,c)->updateProgress());
        cbSunnah.setOnCheckedChangeListener((b,c)->updateProgress());
        cbSmile.setOnCheckedChangeListener((b,c)->updateProgress());
        cbCharity.setOnCheckedChangeListener((b,c)->updateProgress());
        cbEvening.setOnCheckedChangeListener((b,c)->updateProgress());
        ((Button)findViewById(R.id.btnSaveSunnah)).setOnClickListener(v -> {
            int score = count();
            pref.saveSunnahScore(score);
            pref.saveSunnahChecks(cbMorning.isChecked(),cbQuran.isChecked(),cbSunnah.isChecked(),
                    cbSmile.isChecked(),cbCharity.isChecked(),cbEvening.isChecked());
            pref.updateStreak();
            Toast.makeText(this,"Sunnah saved! MashaAllah 📿",Toast.LENGTH_SHORT).show();
            AnimUtils.navigateBack(this);
        });
        ((TextView)findViewById(R.id.btnBack)).setOnClickListener(v->AnimUtils.navigateBack(this));
    }
    private int count() {
        int c=0;
        if(cbMorning.isChecked())c++; if(cbQuran.isChecked())c++; if(cbSunnah.isChecked())c++;
        if(cbSmile.isChecked())c++; if(cbCharity.isChecked())c++; if(cbEvening.isChecked())c++;
        return c;
    }
    private void updateProgress() { tvProgress.setText(count() + " / 6"); }
}
