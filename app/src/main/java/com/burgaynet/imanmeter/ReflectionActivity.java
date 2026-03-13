package com.burgaynet.imanmeter;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Collections;
import java.util.List;
public class ReflectionActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reflection);
        PrefManager pref = new PrefManager(this);
        EditText et = findViewById(R.id.etReflection);
        TextView tvHistory = findViewById(R.id.tvHistory);
        ((TextView)findViewById(R.id.tvDate)).setText(PrefManager.displayDate());
        String existing = pref.getReflection();
        if(!existing.isEmpty()) et.setText(existing);
        loadHistory(tvHistory, pref);
        ((Button)findViewById(R.id.btnSaveReflection)).setOnClickListener(v -> {
            String t = et.getText().toString().trim();
            if(t.isEmpty()){Toast.makeText(this,"Write something first.",Toast.LENGTH_SHORT).show();return;}
            pref.saveReflection(t); pref.updateStreak(); loadHistory(tvHistory, pref);
            Toast.makeText(this,"Reflection saved! 📖",Toast.LENGTH_SHORT).show();
        });
        ((Button)findViewById(R.id.btnDeleteHistory)).setOnClickListener(v -> {
            pref.clearReflectionHistory(); loadHistory(tvHistory, pref);
            Toast.makeText(this,"History cleared.",Toast.LENGTH_SHORT).show();
        });
        ((TextView)findViewById(R.id.btnBack)).setOnClickListener(v->AnimUtils.navigateBack(this));
    }
    private void loadHistory(TextView tv, PrefManager pref) {
        List<String> h = pref.getReflectionHistory();
        if(h.isEmpty()){tv.setText("No reflections saved yet.");return;}
        Collections.reverse(h);
        StringBuilder sb = new StringBuilder();
        for(String e:h) sb.append("— ").append(e.replace("_","-").replace(": ","\n")).append("\n\n");
        tv.setText(sb.toString().trim());
    }
}
