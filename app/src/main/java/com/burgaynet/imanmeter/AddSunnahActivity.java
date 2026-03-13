package com.burgaynet.imanmeter;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;
public class AddSunnahActivity extends AppCompatActivity {
    private EditText etInput; private LinearLayout llList; private PrefManager pref;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_sunnah);
        pref = new PrefManager(this);
        etInput = findViewById(R.id.etSunnahInput);
        llList  = findViewById(R.id.llSunnahList);
        ((Button)findViewById(R.id.btnAddSunnah)).setOnClickListener(v -> {
            String t = etInput.getText().toString().trim();
            if(t.isEmpty()){Toast.makeText(this,"Enter a habit.",Toast.LENGTH_SHORT).show();return;}
            pref.addPersonalSunnah(t); etInput.setText(""); renderList();
            Toast.makeText(this,"Habit added!",Toast.LENGTH_SHORT).show();
        });
        ((Button)findViewById(R.id.btnDeleteAll)).setOnClickListener(v -> {
            pref.clearPersonalSunnahs(); renderList();
            Toast.makeText(this,"Cleared.",Toast.LENGTH_SHORT).show();
        });
        ((TextView)findViewById(R.id.btnBack)).setOnClickListener(v->AnimUtils.navigateBack(this));
        renderList();
    }
    private void renderList() {
        llList.removeAllViews();
        List<String> habits = pref.getPersonalSunnahs();
        if(habits.isEmpty()){
            TextView e=new TextView(this); e.setText("No habits yet. Add your first Sunnah habit!");
            e.setTextSize(14f); e.setTextColor(getResources().getColor(R.color.text_secondary,null));
            e.setGravity(Gravity.CENTER); llList.addView(e); return;
        }
        for(int i=0;i<habits.size();i++){
            final int idx=i;
            LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            row.setBackground(getDrawable(R.drawable.card_bg));
            row.setGravity(android.view.Gravity.CENTER_VERTICAL); row.setPadding(dp(16),dp(14),dp(12),dp(14));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0,0,0,dp(10)); row.setLayoutParams(lp);
            TextView num=new TextView(this); num.setText((i+1)+". "); num.setTextSize(14f);
            num.setTextColor(getResources().getColor(R.color.primary,null)); num.setTypeface(null,android.graphics.Typeface.BOLD);
            TextView label=new TextView(this); label.setText(habits.get(i)); label.setTextSize(15f);
            label.setTextColor(getResources().getColor(R.color.text_primary,null));
            LinearLayout.LayoutParams llp=new LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1f);
            llp.setMarginStart(dp(8)); label.setLayoutParams(llp);
            Button del=new Button(this); del.setText("✕"); del.setTextSize(14f);
            del.setBackground(getDrawable(R.drawable.btn_danger)); del.setTextColor(getResources().getColor(R.color.white,null));
            LinearLayout.LayoutParams dlp=new LinearLayout.LayoutParams(dp(36),dp(36)); del.setLayoutParams(dlp); del.setPadding(0,0,0,0);
            del.setOnClickListener(v -> {
                List<String> cur=pref.getPersonalSunnahs(); cur.remove(idx);
                pref.clearPersonalSunnahs(); for(String s:cur) pref.addPersonalSunnah(s); renderList();
            });
            row.addView(num); row.addView(label); row.addView(del);
            llList.addView(row); AnimUtils.slideUp(row, idx * 60L);
        }
    }
    private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
}
