package com.burgaynet.imanmeter;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Collections;
import java.util.List;
public class ScoreActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_score);
        PrefManager pref = new PrefManager(this);
        TextView tvTotal    = findViewById(R.id.tvTotalScore);
        TextView tvStreak   = findViewById(R.id.tvStreak);
        TextView tvNamaz    = findViewById(R.id.tvNamazCount);
        TextView tvSunnah   = findViewById(R.id.tvSunnahCount);
        TextView tvRef      = findViewById(R.id.tvReflectionDone);
        TextView tvHistory  = findViewById(R.id.tvScoreHistory);
        ((TextView)findViewById(R.id.tvDate)).setText(PrefManager.displayDate());
        int n=pref.getNamazCount(), s=pref.getSunnahScore();
        boolean hasRef = !pref.getReflection().isEmpty();
        int total = n + s + (hasRef?1:0);
        tvTotal.setText(String.valueOf(total));
        tvStreak.setText(pref.getStreak()+" Days");
        tvNamaz.setText(n+" / 5"); tvSunnah.setText(s+" / 6");
        tvRef.setText(hasRef?"Yes ✓":"No");
        AnimUtils.scaleIn(tvTotal);
        String entry = PrefManager.today().replace("_","-")+" → Score:"+total+" | Namaz:"+n+" | Sunnah:"+s;
        pref.addScoreHistory(entry);
        loadHistory(tvHistory, pref);
        ((Button)findViewById(R.id.btnDeleteHistory)).setOnClickListener(v->{
            pref.clearScoreHistory(); loadHistory(tvHistory,pref);
            Toast.makeText(this,"History cleared.",Toast.LENGTH_SHORT).show();
        });
        ((TextView)findViewById(R.id.btnBack)).setOnClickListener(v->AnimUtils.navigateBack(this));
    }
    private void loadHistory(TextView tv, PrefManager pref) {
        List<String> h=pref.getScoreHistory();
        if(h.isEmpty()){tv.setText("No history yet.");return;}
        Collections.reverse(h);
        StringBuilder sb=new StringBuilder();
        for(String e:h) sb.append("• ").append(e).append("\n");
        tv.setText(sb.toString().trim());
    }
}
